package com.tanvirts.turja.openagent.search.serpapi.api

import com.tanvirts.turja.openagent.search.serpapi.dto.SerpApiSearchResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface SerpApiService {

    @GET("search.json")
    suspend fun search(
        @Query("q") query: String,
        @Query("num") num: Int = 10,
        @Query("api_key") apiKey: String = "",
        @Query("engine") engine: String = "google",
        @Query("safe") safe: String? = null
    ): SerpApiSearchResponse
}
