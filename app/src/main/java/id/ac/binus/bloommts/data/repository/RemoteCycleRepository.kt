package id.ac.binus.bloommts.data.repository

import android.content.Context
import android.util.Log
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.google.firebase.auth.FirebaseAuth
import id.ac.binus.bloommts.data.client.VolleyClient
import id.ac.binus.bloommts.data.model.DailyLog
import id.ac.binus.bloommts.data.model.Flow
import id.ac.binus.bloommts.data.model.Mood
import id.ac.binus.bloommts.data.model.PeriodRecord
import id.ac.binus.bloommts.data.model.Symptom
import id.ac.binus.bloommts.data.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

class RemoteCycleRepository(
    context: Context
) : CycleRepository {

    private val appContext = context.applicationContext
    private val client = VolleyClient.getInstance(appContext)
    private val baseUrl = client.baseUrl

    private val _profile = MutableStateFlow<UserProfile?>(null)
    override val profile: StateFlow<UserProfile?> = _profile.asStateFlow()

    private val _periods = MutableStateFlow<List<PeriodRecord>>(emptyList())
    override val periods: StateFlow<List<PeriodRecord>> = _periods.asStateFlow()

    private val _logs = MutableStateFlow<Map<LocalDate, DailyLog>>(emptyMap())
    override val logs: StateFlow<Map<LocalDate, DailyLog>> = _logs.asStateFlow()

    fun syncAll(onComplete: (() -> Unit)? = null) {
        fetchPeriods {
            fetchDailyLogs {
                onComplete?.invoke()
            }
        }
    }

    private fun withToken(onReady: (String) -> Unit) {
        val user = FirebaseAuth.getInstance().currentUser ?: return
        user.getIdToken(false)
            .addOnSuccessListener { result ->
                result.token?.let(onReady)
            }
            .addOnFailureListener { e ->
                Log.e("RemoteCycleRepo", "Gagal ambil Firebase token", e)
            }
    }

    override fun saveProfile(profile: UserProfile) {
        _profile.value = profile
        // TODO: Kalau nanti sudah ada endpoint PATCH /users/me di Express, hit di sini
    }

    private fun fetchPeriods(onDone: (() -> Unit)? = null) {
        withToken { token ->
            val req = object : JsonObjectRequest(
                Request.Method.GET,
                "$baseUrl/periods",
                null,
                { response ->
                    val data = response.optJSONArray("data") ?: JSONArray()
                    val parsed = buildList {
                        for (i in 0 until data.length()) {
                            add(parsePeriod(data.getJSONObject(i)))
                        }
                    }
                    _periods.value = parsed
                    onDone?.invoke()
                },
                { error ->
                    Log.e("RemoteCycleRepo", "GET /periods gagal: ${error.message}")
                    onDone?.invoke()
                }
            ) {
                override fun getHeaders(): MutableMap<String, String> =
                    mutableMapOf("Authorization" to "Bearer $token")
            }
            client.addToRequestQueue(req)
        }
    }

    override fun startPeriod(date: LocalDate) {
        withToken { token ->
            val body = JSONObject().apply {
                put("startDate", date.toString())
            }
            val req = object : JsonObjectRequest(
                Request.Method.POST,
                "$baseUrl/periods/start",
                body,
                { response ->
                    val item = response.optJSONObject("data")
                    if (item != null) {
                        val newPeriod = parsePeriod(item)
                        _periods.update { list ->
                            if (list.any { it.id == newPeriod.id }) list else list + newPeriod
                        }
                    }
                },
                { error ->
                    Log.e("RemoteCycleRepo", "POST /periods/start gagal: ${error.message}")
                }
            ) {
                override fun getHeaders(): MutableMap<String, String> = mutableMapOf(
                    "Authorization" to "Bearer $token",
                    "Content-Type" to "application/json"
                )
            }
            client.addToRequestQueue(req)
        }
    }

    override fun endPeriod(date: LocalDate) {
        withToken { token ->
            val body = JSONObject().apply {
                put("endDate", date.toString())
            }
            val req = object : JsonObjectRequest(
                Request.Method.POST,
                "$baseUrl/periods/end",
                body,
                { response ->
                    val item = response.optJSONObject("data")
                    if (item != null) {
                        val updated = parsePeriod(item)
                        _periods.update { list ->
                            list.map { if (it.id == updated.id) updated else it }
                        }
                    }
                },
                { error ->
                    Log.e("RemoteCycleRepo", "POST /periods/end gagal: ${error.message}")
                }
            ) {
                override fun getHeaders(): MutableMap<String, String> = mutableMapOf(
                    "Authorization" to "Bearer $token",
                    "Content-Type" to "application/json"
                )
            }
            client.addToRequestQueue(req)
        }
    }


    private fun fetchDailyLogs(onDone: (() -> Unit)? = null) {
        withToken { token ->
            val req = object : JsonObjectRequest(
                Request.Method.GET,
                "$baseUrl/daily-logs",
                null,
                { response ->
                    val data = response.optJSONArray("data") ?: JSONArray()
                    val map = mutableMapOf<LocalDate, DailyLog>()
                    for (i in 0 until data.length()) {
                        val log = parseDailyLog(data.getJSONObject(i))
                        map[log.date] = log
                    }
                    _logs.value = map
                    onDone?.invoke()
                },
                { error ->
                    Log.e("RemoteCycleRepo", "GET /daily-logs gagal: ${error.message}")
                    onDone?.invoke()
                }
            ) {
                override fun getHeaders(): MutableMap<String, String> =
                    mutableMapOf("Authorization" to "Bearer $token")
            }
            client.addToRequestQueue(req)
        }
    }

    override fun saveLog(log: DailyLog) {

        _logs.update { it + (log.date to log) }

        withToken { token ->
            val body = JSONObject().apply {
                put("date", log.date.toString())
                put("flow", log.flow?.name ?: JSONObject.NULL)
                put("moods", JSONArray(log.moods.map { it.name }))
                put("symptoms", JSONArray(log.symptoms.map { it.name }))
                put("note", log.note)
            }
            val req = object : JsonObjectRequest(
                Request.Method.PUT,
                "$baseUrl/daily-logs",
                body,
                { response ->
                    val item = response.optJSONObject("data")
                    if (item != null) {
                        val saved = parseDailyLog(item)
                        _logs.update { it + (saved.date to saved) }
                    }
                },
                { error ->
                    Log.e("RemoteCycleRepo", "PUT /daily-logs gagal: ${error.message}")
                }
            ) {
                override fun getHeaders(): MutableMap<String, String> = mutableMapOf(
                    "Authorization" to "Bearer $token",
                    "Content-Type" to "application/json"
                )
            }
            client.addToRequestQueue(req)
        }
    }

    override fun clearAll() {
        _profile.value = null
        _periods.value = emptyList()
        _logs.value = emptyMap()
    }
    
    private fun parsePeriod(json: JSONObject): PeriodRecord {
        val endStr = if (json.isNull("endDate")) null else json.optString("endDate")
        return PeriodRecord(
            id = json.getString("id"),
            startDate = LocalDate.parse(json.getString("startDate").take(10)),
            endDate = endStr?.takeIf { it.isNotBlank() }?.let { LocalDate.parse(it.take(10)) }
        )
    }

    private fun parseDailyLog(json: JSONObject): DailyLog {
        val flowStr = if (json.isNull("flow")) null else json.optString("flow")
        val moodsArr = json.optJSONArray("moods") ?: JSONArray()
        val symptomsArr = json.optJSONArray("symptoms") ?: JSONArray()

        val moods = buildSet {
            for (i in 0 until moodsArr.length()) {
                runCatching { Mood.valueOf(moodsArr.getString(i)) }.getOrNull()?.let(::add)
            }
        }
        val symptoms = buildSet {
            for (i in 0 until symptomsArr.length()) {
                runCatching { Symptom.valueOf(symptomsArr.getString(i)) }.getOrNull()?.let(::add)
            }
        }

        return DailyLog(
            date = LocalDate.parse(json.getString("date").take(10)),
            flow = flowStr?.takeIf { it.isNotBlank() }?.let { runCatching { Flow.valueOf(it) }.getOrNull() },
            moods = moods,
            symptoms = symptoms,
            note = json.optString("note", "")
        )
    }
}
