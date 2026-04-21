package com.tanvirts.turja.openagent.search.api

import com.tanvirts.turja.openagent.search.api.model.FetchRequest
import com.tanvirts.turja.openagent.search.api.model.FetchResponse
import com.tanvirts.turja.openagent.search.api.model.SearchRequest
import com.tanvirts.turja.openagent.search.api.model.SearchResponse

interface SearchProvider {

    suspend fun search(request: SearchRequest): SearchResponse

    suspend fun fetch(request: FetchRequest): FetchResponse
}
