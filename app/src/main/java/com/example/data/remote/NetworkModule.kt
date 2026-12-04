package com.example.data.remote

import okhttp3.OkHttpClient
import java.net.InetAddress
import java.net.URI
import java.util.concurrent.TimeUnit

object NetworkModule {
    const val USER_AGENT = "LexiPulseAndroid/1.0 (English Learning Reader)"

    val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .followRedirects(true)
            .addInterceptor { chain ->
                val req = chain.request().newBuilder()
                    .header("User-Agent", USER_AGENT)
                    .build()
                chain.proceed(req)
            }
            .build()
    }

    val aiHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(50, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    /**
     * Validates that a user-supplied URL uses HTTP/HTTPS and does not target loopback,
     * link-local, or private network ranges.
     */
    fun isSafePublicHttpUrl(rawUrl: String): Boolean {
        return try {
            val uri = URI(rawUrl.trim())
            val scheme = uri.scheme?.lowercase() ?: return false
            if (scheme != "https" && scheme != "http") return false
            val host = uri.host?.lowercase()?.trim() ?: return false
            if (host.isBlank() || host == "localhost" || host.endsWith(".local")) return false

            val addresses = InetAddress.getAllByName(host)
            addresses.none { addr ->
                addr.isAnyLocalAddress ||
                    addr.isLoopbackAddress ||
                    addr.isLinkLocalAddress ||
                    addr.isSiteLocalAddress ||
                    addr.isMulticastAddress
            }
        } catch (_: Exception) {
            false
        }
    }
}
