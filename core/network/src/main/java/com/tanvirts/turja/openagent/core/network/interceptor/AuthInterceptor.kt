package com.tanvirts.turja.openagent.core.network.interceptor

import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val headerName: String = "Authorization",
    private val valuePrefix: String = "Bearer ",
    private val credentialProvider: () -> String?
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val credential = credentialProvider()
        val request = if (credential != null) {
            chain.request().newBuilder()
                .header(headerName, "$valuePrefix$credential")
                .build()
        } else {
            chain.request()
        }
        return chain.proceed(request)
    }
}
