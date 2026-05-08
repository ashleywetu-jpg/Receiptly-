package com.ashley.receiptly.ui.theme.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ashley.receiptly.data.BusinessDataStore
import com.ashley.receiptly.data.ReceiptViewModel
import com.ashley.receiptly.ui.theme.ReceiptlyGreen
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewReceiptScreen(navController: NavController) {
    val context = LocalContext.current
    val dataStore = remember { BusinessDataStore(context) }
    val receiptViewModel = remember { ReceiptViewModel(context) }

    val businessName by dataStore.businessNameFlow.collectAsState(initial = "")
    val businessLocation by dataStore.businessLocationFlow.collectAsState(initial = "")
    val businessContacts by dataStore.businessContactsFlow.collectAsState(initial = "")

    // Form States
    var itemName by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var paymentMode by remember { mutableStateOf("Cash") }
    var customerPhone by remember { mutableStateOf("") }

    // Dropdown state
    var expanded by remember { mutableStateOf(false) }
    val paymentOptions = listOf("Cash", "M-Pesa", "Credit Card", "Bank Transfer")

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header with Back Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ReceiptlyGreen)
                }
                Text(
                    text = "Create New Receipt",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Business Info Display
            if (businessName.isNotEmpty() || businessLocation.isNotEmpty() || businessContacts.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F8E9)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (businessName.isNotEmpty()) {
                            Text(
                                text = businessName.uppercase(),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = ReceiptlyGreen,
                                textAlign = TextAlign.Center
                            )
                        }
                        if (businessLocation.isNotEmpty()) {
                            Text(
                                text = businessLocation,
                                fontSize = 14.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center
                            )
                        }
                        if (businessContacts.isNotEmpty()) {
                            Text(
                                text = businessContacts,
                                fontSize = 14.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            // 1. Item Sold Field
            OutlinedTextField(
                value = itemName,
                onValueChange = { itemName = it },
                label = { Text("Item Sold") },
                placeholder = { Text("e.g. 5kg Sugar") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                leadingIcon = { Icon(Icons.Default.Inventory, contentDescription = null, tint = ReceiptlyGreen) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ReceiptlyGreen,
                    focusedLabelColor = ReceiptlyGreen
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 2. Amount Field
            OutlinedTextField(
                value = amount,
                onValueChange = { if (it.all { char -> char.isDigit() || char == '.' }) amount = it },
                label = { Text("Amount (KES)") },
                placeholder = { Text("0.00") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                leadingIcon = { Icon(Icons.Default.Payments, contentDescription = null, tint = ReceiptlyGreen) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ReceiptlyGreen,
                    focusedLabelColor = ReceiptlyGreen
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 3. Customer Phone Field
            OutlinedTextField(
                value = customerPhone,
                onValueChange = { customerPhone = it },
                label = { Text("Customer Phone") },
                placeholder = { Text("e.g. 0712345678") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = ReceiptlyGreen) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ReceiptlyGreen,
                    focusedLabelColor = ReceiptlyGreen
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 4. Mode of Payment (Dropdown)
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = paymentMode,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Mode of Payment") },
                    leadingIcon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = ReceiptlyGreen) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ReceiptlyGreen,
                        focusedLabelColor = ReceiptlyGreen
                    )
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.background(Color.White)
                ) {
                    paymentOptions.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                paymentMode = option
                                expanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Generate Receipt Button
            Button(
                onClick = {
                    if (itemName.isNotBlank() && amount.isNotBlank() && customerPhone.isNotBlank()) {
                        val date = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
                        
                        // Save to Firebase via ViewModel
                        receiptViewModel.addReceipt(
                            itemName = itemName,
                            amount = amount.toDoubleOrNull() ?: 0.0,
                            date = date,
                            paymentMode = paymentMode,
                            customerPhone = customerPhone
                        )

                        val receiptBody = """
                            --- RECEIPT ---
                            Date: $date
                            Business: $businessName
                            Location: $businessLocation
                            Contacts: $businessContacts
                            ----------------
                            Item: $itemName
                            Amount: KES $amount
                            Payment: $paymentMode
                            ----------------
                            Thank you for your business!
                            Generated by Receiptly
                        """.trimIndent()

                        val intent = Intent(Intent.ACTION_SENDTO).apply {
                            data = Uri.parse("smsto:$customerPhone")
                            putExtra("sms_body", receiptBody)
                        }
                        
                        try {
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            Toast.makeText(context, "No SMS app found", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ReceiptlyGreen)
            ) {
                Icon(Icons.Default.Sms, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Send Receipt via SMS",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
