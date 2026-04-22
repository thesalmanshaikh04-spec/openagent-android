package com.tanvirts.turja.openagent.search.custom.api

import kotlinx.serialization.json.JsonObject
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.Url

interface CustomSearchApiService {

    @GET
    suspend fun searchGet(
        @Url url: String,
        @Query("q") query: String,
        @Query("count") count: Int = 10
    ): JsonObject

    @POST
    suspend fun searchPost(
        @Url url: String,
        @Body body: JsonObject
    ): JsonObject
}
