package com.soundbox.app.network

import com.google.gson.annotations.SerializedName

data class PaymentRequest(
    @SerializedName("amount") val amount: String,
    @SerializedName("sender_name") val senderName: String?,
    @SerializedName("message_text") val messageText: String,
)

data class PaymentResponse(
    @SerializedName("status") val status: String,
    @SerializedName("announcement") val announcement: String,
)
