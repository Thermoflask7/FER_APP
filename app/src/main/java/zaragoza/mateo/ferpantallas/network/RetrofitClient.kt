package zaragoza.mateo.ferpantallas.network

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiConfig {
    const val HOST = "https://fer-api-l2en.onrender.com"
}

object RetrofitClient {

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .callTimeout(90, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl("${ApiConfig.HOST}/api/")
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val postsApi: PostsAPI by lazy { retrofit.create(PostsAPI::class.java) }
    val eventsApi: EventsAPI by lazy { retrofit.create(EventsAPI::class.java) }
}