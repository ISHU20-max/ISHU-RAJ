package com.example.data.remote

import com.example.BuildConfig
import com.example.data.local.SessionPreferences
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.util.concurrent.TimeUnit
import okhttp3.ConnectionPool
import okhttp3.Dispatcher
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

class SupabaseClient(
  private val sessionPrefs: SessionPreferences,
  rawUrl: String = BuildConfig.SUPABASE_URL,
  rawAnonKey: String = BuildConfig.SUPABASE_ANON_KEY,
) {
  val supabaseUrl: String = normalizeSupabaseUrl(rawUrl)
  val supabaseAnonKey: String = rawAnonKey.trim()

  val isConfigured: Boolean =
    supabaseUrl.startsWith("https://") &&
      !supabaseUrl.contains("YOUR_PROJECT", ignoreCase = true) &&
      supabaseAnonKey.isNotBlank() &&
      !supabaseAnonKey.startsWith("MY_") &&
      !supabaseAnonKey.startsWith("sb_secret_")

  private fun normalizeSupabaseUrl(rawInput: String): String {
    val raw = rawInput.trim().trimEnd('/')
    return when {
      raw.startsWith("https://", ignoreCase = true) -> raw
      raw.matches(Regex("^[a-zA-Z0-9-]+\\.supabase\\.co$", RegexOption.IGNORE_CASE)) -> "https://${raw.lowercase()}"
      raw.matches(Regex("^[a-zA-Z0-9]{10,40}$")) -> "https://${raw.lowercase()}.supabase.co"
      else -> raw
    }
  }

  val api: SupabaseApi? by lazy {
    if (!isConfigured) return@lazy null
    val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    val dispatcher =
      Dispatcher().apply {
        maxRequests = 32
        maxRequestsPerHost = 16
      }
    val client =
      OkHttpClient.Builder()
        .dispatcher(dispatcher)
        .connectionPool(ConnectionPool(10, 5, TimeUnit.MINUTES))
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .addInterceptor { chain ->
          val req = chain.request()
          val path = req.url.encodedPath
          val isPublicAuth =
            path.endsWith("/auth/v1/token") ||
              path.endsWith("/auth/v1/signup") ||
              path.endsWith("/auth/v1/recover") ||
              path.endsWith("/auth/v1/verify")
          val userToken = if (isPublicAuth) null else sessionPrefs.accessToken
          val builder =
            req
              .newBuilder()
              .header("apikey", supabaseAnonKey)
              .header("Content-Type", "application/json")
          // Send Authorization only for signed-in user JWTs or legacy JWT anon keys.
          // Newer sb_publishable_ keys are not JWTs and must be sent via apikey only.
          if (!userToken.isNullOrBlank()) {
            builder.header("Authorization", "Bearer $userToken")
          } else if (supabaseAnonKey.startsWith("eyJ")) {
            builder.header("Authorization", "Bearer $supabaseAnonKey")
          }
          chain.proceed(builder.build())
        }
        .build()

    Retrofit.Builder()
      .baseUrl("$supabaseUrl/")
      .client(client)
      .addConverterFactory(MoshiConverterFactory.create(moshi))
      .build()
      .create(SupabaseApi::class.java)
  }
}
