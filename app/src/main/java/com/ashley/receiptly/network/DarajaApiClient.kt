package com.ashley.receiptly.network

import com.ashley.receiptly.models.AccessTokenResponse
import com.ashley.receiptly.models.STKPushRequest
import com.ashley.receiptly.models.STKPushResponse
import retrofit2.Response
import retrofit2.http.*

interface DarajaApi {
    @GET("oauth/v1/generate?grant_type=client_credentials")
    suspend fun getAccessToken(
        @Header("Authorization") auth: String
    ): Response<AccessTokenResponse>

    @POST("mpesa/stkpush/v1/processrequest")
    suspend fun sendStkPush(
        @Header("Authorization") bearerToken: String,
        @Body request: STKPushRequest
    ): Response<STKPushResponse>
}
