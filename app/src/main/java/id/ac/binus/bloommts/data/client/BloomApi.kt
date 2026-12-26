package id.ac.binus.bloommts.data.client

import id.ac.binus.bloommts.BuildConfig
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class ApiError(val status: Int) : IOException()

class BloomApi(private val token: suspend (Boolean) -> String) {
    private val http = OkHttpClient.Builder()
        .followRedirects(false)
        .callTimeout(20, TimeUnit.SECONDS)
        .build()

    suspend fun request(path: String, method: String = "GET", data: JSONObject? = null): JSONObject {
        val builder = Request.Builder().url(BuildConfig.BLOOM_API_BASE_URL + "/api/" + path)
            .method(method, data?.toString()?.toRequestBody("application/json; charset=utf-8".toMediaType()))
        for (refresh in listOf(false, true)) {
            if (path != "lessons") builder.header("Authorization", "Bearer " + token(refresh))
            try {
                return withContext(Dispatchers.IO) {
                    http.newCall(builder.build()).execute().use { response ->
                        if (!response.isSuccessful) throw ApiError(response.code)
                        JSONObject(requireNotNull(response.body).string()).also { check(it.getBoolean("success")) }
                    }
                }
            } catch (e: ApiError) {
                if (refresh || e.status != 401 || path == "lessons") throw e
            }
        }
        throw ApiError(401)
    }
}
