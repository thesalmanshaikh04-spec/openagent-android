package com.tanvirts.turja.openagent.search.searxng.api

import com.tanvirts.turja.openagent.search.searxng.dto.SearXngSearchResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface SearXngApiService {

    @GET("search")
    suspend fun search(
        @Query("q") query: String,
        @Query("format") format: String = "json",
        @Query("pageno") page: Int = 1,
        @Query("safesearch") safeSearch: String? = null
    ): SearXngSearchResponse
}
