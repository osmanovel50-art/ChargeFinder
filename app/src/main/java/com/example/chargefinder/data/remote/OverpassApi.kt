package com.example.chargefinder.data.remote

import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST

interface OverpassApi {

    @FormUrlEncoded
    @POST("api/interpreter")
    suspend fun getChargingStations(
        @Field("data") query: String
    ): OverpassResponse
}