package id.ac.binus.bloommts.data.client

import android.content.Context
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.toolbox.Volley
import id.ac.binus.bloommts.BuildConfig

class VolleyClient private constructor(context: Context) {

    val baseUrl = BuildConfig.BASE_URL

    val requestQueue: RequestQueue by lazy {
        Volley.newRequestQueue(context.applicationContext)
    }

    fun <T> addToRequestQueue(req: Request<T>) {
        requestQueue.add(req)
    }

    companion object {
        @Volatile
        private var INSTANCE: VolleyClient? = null

        fun getInstance(context: Context): VolleyClient =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: VolleyClient(context).also { INSTANCE = it }
            }
    }
}
