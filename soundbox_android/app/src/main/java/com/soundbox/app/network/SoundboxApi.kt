package com.soundbox.app.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface SoundboxApi {
    @POST("api/payment/")
    suspend fun submitPayment(
        @Header("X-API-KEY") apiKey: String,
        @Body request: PaymentRequest,
    ): Response<PaymentResponse>
}
