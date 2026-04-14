package com.example.pocketpt.network

import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import com.example.pocketpt.BuildConfig
import okhttp3.Interceptor

data class ChatMessage(
    val role: String,
    val content: String
)

data class OpenAIRequest(
    val model: String,
    val messages: List<ChatMessage>,
    val max_tokens: Int = 300
)

data class ChoiceMessage(
    val role: String,
    val content: String
)

data class Choice(
    val message: ChoiceMessage
)

data class OpenAIResponse(
    val choices: List<Choice>
)

interface OpenAIService{
    //Ignore missing Authorization header here because I inject it dynamically
    @Headers("Content-Type: application/json")
    @POST("chat/completions")
    suspend fun generate(
        @Body request: OpenAIRequest
    ): OpenAIResponse
}

object OpenAIRetrofit{
    private val logging = HttpLoggingInterceptor().apply{
        setLevel(HttpLoggingInterceptor.Level.BODY)
    }

    // Inject API key dynamically via interceptor
    private val authInterceptor = Interceptor { chain ->
        val request = chain.request().newBuilder()
            .addHeader("Authorization", "Bearer ${BuildConfig.OPENAI_API_KEY}")
            .build()
        chain.proceed(request)
    }

    private val client = OkHttpClient
        .Builder()
        .addInterceptor(logging)
        .addInterceptor(authInterceptor)
        .build()

    val api: OpenAIService by lazy{
        Retrofit.Builder()
            .baseUrl("https://api.openai.com/v1/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OpenAIService::class.java)
    }
}
