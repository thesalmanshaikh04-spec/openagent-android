package com.tanvirts.turja.openagent.search.brave.api

import com.tanvirts.turja.openagent.search.brave.dto.BraveSearchResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface BraveApiService {

    @GET("web/search")
    suspend fun search(
        @Query("q") query: String,
        @Query("count") count: Int = 10,
        @Query("safesearch") safeSearch: String? = null
    ): BraveSearchResponse
}
