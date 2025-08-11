package com.conestoga.travelcompanion.network

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface CountryApiService {
    @GET("name/{country}")
    suspend fun getCountryInfo(
        @Path("country") country: String,
        @Query("fullText") fullText: Boolean = true
    ): Response<List<RcCountryInfo>>
}
