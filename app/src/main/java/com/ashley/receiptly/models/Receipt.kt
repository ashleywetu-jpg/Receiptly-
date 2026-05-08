package com.ashley.receiptly.models

data class Receipt(
    val id: String = "",
    val itemName: String = "",
    val amount: Double = 0.0,
    val date: String = "",
    val paymentMode: String = "",
    val customerPhone: String = ""
)
