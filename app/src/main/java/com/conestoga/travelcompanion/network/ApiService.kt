package com.conestoga.travelcompanion.network

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {
    @GET("fact")
    suspend fun getFact(@Query("lang") lang: String? = "en"): Response<FactResponse>
}
