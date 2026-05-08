package com.ashley.receiptly.ui.theme.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ashley.receiptly.data.BusinessDataStore
import com.ashley.receiptly.ui.theme.ReceiptlyGreen
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavController) {
    val context = LocalContext.current
    val dataStore = remember { BusinessDataStore(context) }
    val scope = rememberCoroutineScope()

    val savedName by dataStore.businessNameFlow.collectAsState(initial = "")
    val savedLocation by dataStore.businessLocationFlow.collectAsState(initial = "")
    val savedContacts by dataStore.businessContactsFlow.collectAsState(initial = "")

    var businessName by remember(savedName) { mutableStateOf(savedName) }
    var location by remember(savedLocation) { mutableStateOf(savedLocation) }
    var contacts by remember(savedContacts) { mutableStateOf(savedContacts) }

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
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ReceiptlyGreen)
                }
                Text(
                    text = "Business Profile",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "These details will appear at the top of every receipt you generate.",
                fontSize = 14.sp,
                color = Color.Gray,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Business Name
            OutlinedTextField(
                value = businessName,
                onValueChange = { businessName = it },
                label = { Text("Business Name") },
                placeholder = { Text("e.g. Ashley's Boutique") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                leadingIcon = { Icon(Icons.Default.Business, contentDescription = null, tint = ReceiptlyGreen) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ReceiptlyGreen,
                    focusedLabelColor = ReceiptlyGreen
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Location
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Location") },
                placeholder = { Text("e.g. Nairobi, CBD") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null, tint = ReceiptlyGreen) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ReceiptlyGreen,
                    focusedLabelColor = ReceiptlyGreen
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Contacts
            OutlinedTextField(
                value = contacts,
                onValueChange = { contacts = it },
                label = { Text("Contacts") },
                placeholder = { Text("e.g. +254 712 345 678") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                leadingIcon = { Icon(Icons.Default.ContactPhone, contentDescription = null, tint = ReceiptlyGreen) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ReceiptlyGreen,
                    focusedLabelColor = ReceiptlyGreen
                )
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Save Button
            Button(
                onClick = {
                    scope.launch {
                        dataStore.saveBusinessInfo(businessName, location, contacts)
                        Toast.makeText(context, "Profile updated!", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ReceiptlyGreen)
            ) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Save Profile",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
