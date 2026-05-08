package com.ashley.receiptly.models

// Response for the Auth Token
data class AccessTokenResponse(
    val access_token: String,
    val expires_in: String
)

// The Body for the STK Push
data class STKPushRequest(
    val BusinessShortCode: String,
    val Password: String,
    val Timestamp: String,
    val TransactionType: String,
    val Amount: String,
    val PartyA: String,
    val PartyB: String,
    val PhoneNumber: String,
    val CallBackURL: String,
    val AccountReference: String,
    val TransactionDesc: String
)
