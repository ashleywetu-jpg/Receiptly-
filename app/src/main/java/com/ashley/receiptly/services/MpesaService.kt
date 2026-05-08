package com.ashley.receiptly.services

import android.content.Context
import android.util.Base64
import android.widget.Toast
import com.ashley.receiptly.models.STKPushRequest
import com.ashley.receiptly.models.STKPushResponse
import com.ashley.receiptly.network.DarajaApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MpesaService(private val api: DarajaApi, private val context: Context) {

    private val consumerKey = "j2RWAJJJBL2MKgAKtxuVG4GwqxRIPNZgaEqE8GiOSugeBGUS"
    private val consumerSecret = "WNsnq6PSZFPTG1sT2Jnm9MBgtfinKGMqDZcKcndpTtlFtpgHGCu3oA3Gvd7WZWa6"
    private val passKey = "bfb279f9aa9bdbcf158e97dd71a467cd2e0c893059b10f78e6b72ada1ed2c919" // Standard Sandbox Passkey
    private val shortCode = "174379" // Default Sandbox Shortcode

    suspend fun initiateStkPush(phoneNumber: String, amount: String): STKPushResponse? {
        // Format phone number: Replace 07... or 01... with 254...
        val formattedPhone = when {
            phoneNumber.startsWith("0") -> "254" + phoneNumber.substring(1)
            phoneNumber.startsWith("+") -> phoneNumber.substring(1)
            else -> phoneNumber
        }

        val timestamp = SimpleDateFormat("yyyyMMddHHmmss", Locale.getDefault()).format(Date())
        val password = Base64.encodeToString(
            (shortCode + passKey + timestamp).toByteArray(),
            Base64.NO_WRAP
        )

        // 1. Get Token
        val auth = "Basic " + Base64.encodeToString(
            "$consumerKey:$consumerSecret".toByteArray(),
            Base64.NO_WRAP
        )
        val tokenResponse = api.getAccessToken(auth)

        // Ensure amount is an integer string (Safaricom basic STK push preference)
        val cleanAmount = amount.toDoubleOrNull()?.toInt()?.toString() ?: amount

        if (tokenResponse.isSuccessful) {
            val token = "Bearer ${tokenResponse.body()?.access_token}"

            // 2. Prepare Request
            val request = STKPushRequest(
                BusinessShortCode = shortCode,
                Password = password,
                Timestamp = timestamp,
                TransactionType = "CustomerPayBillOnline",
                Amount = cleanAmount,
                PartyA = formattedPhone, 
                PartyB = shortCode,
                PhoneNumber = formattedPhone,
                CallBackURL = "https://webhook.site/d9c75415-6423-40b8-abd7-65d839490ba3",
                AccountReference = "AppPayment",
                TransactionDesc = "Payment for goods"
            )

            // 3. Send Request
            val response = api.sendStkPush(token, request)
            if (response.isSuccessful) {
                return response.body()
            } else {
                val errorMsg = response.errorBody()?.string()
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Mpesa Error: $errorMsg", Toast.LENGTH_LONG).show()
                }
            }
        } else {
            val tokenError = tokenResponse.errorBody()?.string()
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Auth Error: $tokenError", Toast.LENGTH_LONG).show()
            }
        }
        return null
    }
}
