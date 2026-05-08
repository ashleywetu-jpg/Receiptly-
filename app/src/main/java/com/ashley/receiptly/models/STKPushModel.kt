package com.ashley.receiptly.models

data class STKPushResponse(
    val MerchantRequestID: String,
    val CheckoutRequestID: String,
    val ResponseCode: String,      // "0" means success
    val ResponseDescription: String,
    val CustomerMessage: String    // Usually "Success. Request accepted for processing"
)
