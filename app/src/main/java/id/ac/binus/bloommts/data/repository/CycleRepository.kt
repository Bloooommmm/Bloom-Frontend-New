package id.ac.binus.bloommts.data.repository

import id.ac.binus.bloommts.data.client.ApiError
import id.ac.binus.bloommts.data.client.BloomApi
import id.ac.binus.bloommts.data.model.*
import java.time.LocalDate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject

interface CycleRepository {
    val profile: StateFlow<UserProfile?>
    val periods: StateFlow<List<PeriodRecord>>
    val logs: StateFlow<Map<LocalDate, DailyLog>>
    fun saveProfile(profile: UserProfile)
    fun savePeriod(start: LocalDate, end: LocalDate?, id: String? = null)
    fun deletePeriod(id: String)
    fun deleteLog(date: LocalDate)
    fun saveLog(log: DailyLog)
}

class RemoteCycleRepository(
    private val api: BloomApi,
    private val scope: CoroutineScope
) : CycleRepository {
    private val current = MutableStateFlow<UserProfile?>(null)
    private val records = MutableStateFlow<List<PeriodRecord>>(emptyList())
    private val daily = MutableStateFlow<Map<LocalDate, DailyLog>>(emptyMap())
    override val profile = current.asStateFlow()
    override val periods = records.asStateFlow()
    override val logs = daily.asStateFlow()
    val lessons = MutableStateFlow<LearnRepository>(LocalLearnRepository())
    val saving = MutableStateFlow(false)
    val failure = MutableStateFlow<String?>(null)
    private var retry: (suspend () -> Unit)? = null

    suspend fun load() = coroutineScope {
        // GET me establishes the database identity before any tracking requests.
        val user = api.request("users/me").getJSONObject("data").profile()
        val history = async { api.request("tracking/periods").getJSONArray("data").objects().map { it.period() } }
        val logs = api.request("tracking/daily-logs").getJSONArray("data").objects().map { it.log() }
        records.value = history.await()
        daily.value = logs.associateBy { it.date }
        current.value = user
        scope.launch {
            try {
                val articles = api.request("lessons").getJSONArray("data").objects().map { it.lesson() }
                if (articles.isNotEmpty()) lessons.value = LocalLearnRepository(articles)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Keep the bundled lessons when the education service is unavailable.
            }
        }
        Unit
    }

    private fun save(action: suspend () -> Unit) {
        if (!saving.compareAndSet(false, true)) return
        failure.value = null
        retry = null
        scope.launch {
            try {
                action()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                retry = action
                failure.value = when ((e as? ApiError)?.status) {
                    409 -> "Those dates overlap another period. Check the dates and try again."
                    400 -> "Check your entries and try again."
                    401 -> "Please sign out and sign in again."
                    else -> "We couldn't save your changes. Check your connection and try again."
                }
            } finally {
                saving.value = false
            }
        }
    }

    fun retrySave() { retry?.let(::save) }
    fun dismissError() { failure.value = null; retry = null }

    override fun saveProfile(profile: UserProfile) = save {
        current.value = api.request("users/me", "PATCH", profile.payload()).getJSONObject("data").profile()
    }

    override fun savePeriod(start: LocalDate, end: LocalDate?, id: String?) = save {
        val path = "tracking/periods"
        val payload = JSONObject().put("startDate", start.toString()).put("endDate", end?.toString() ?: JSONObject.NULL)
        val result = if (id == null) api.request(path, "POST", payload)
            else api.request("$path/$id", "PATCH", payload)
        val record = result.getJSONObject("data").period()
        records.value = records.value.filterNot { it.id == record.id } + record
    }

    override fun deletePeriod(id: String) = save {
        api.request("tracking/periods/$id", "DELETE")
        records.value = records.value.filterNot { it.id == id }
    }

    override fun deleteLog(date: LocalDate) = save {
        api.request("tracking/daily-logs/$date", "DELETE")
        daily.value = daily.value - date
    }

    override fun saveLog(log: DailyLog) = save {
        val saved = api.request("tracking/daily-logs", "PUT", log.payload()).getJSONObject("data").log()
        daily.value = daily.value + (saved.date to saved)
    }
}
