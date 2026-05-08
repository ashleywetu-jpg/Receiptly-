package com.ashley.receiptly.ui.theme.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// 1. Data Model
data class CardData(
    val id: Int,
    val name: String,
    val title: String,
    val phone: String,
    val email: String,
    val backgroundColor: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessCardScreen() {
    // Sample Data
    val cardList = listOf(
        CardData(1, "John Smith", "Business Consultant", "+1 356 3255 3654", "johnsmith@mail.com", Color(0xFF42A5F5)),
        CardData(2, "Amanda Black", "Dentist", "+1 356 3255 3654", "amandablack@mail.com", Color(0xFFEF5350)),
        CardData(3, "David Hill", "Designer", "+1 356 3255 3654", "davidhill@mail.com", Color(0xFFFFB74D))
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Business Cards", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { /* Handle Menu Click */ }) {
                        Icon(Icons.Default.Menu, contentDescription = "Menu")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { /* Add logic */ }) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            items(cardList) { card ->
                BusinessCardItem(card)
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun BusinessCardItem(card: CardData) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = card.backgroundColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Left Side: Text Info
            Column(modifier = Modifier.weight(1f)) {
                Text(text = card.name, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(text = card.title, color = Color.White, fontSize = 14.sp)

                Spacer(modifier = Modifier.height(12.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Call, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = card.phone, color = Color.White, fontSize = 14.sp)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Email, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = card.email, color = Color.White, fontSize = 14.sp)
                }
            }

            // Right Side: Icons
            Column {
                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color.White)
                Spacer(modifier = Modifier.height(8.dp))
                Icon(Icons.Default.Info, contentDescription = "Info", tint = Color.White)
            }
        }
    }
}

// --- Preview Functions ---

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun BusinessCardScreenPreview() {
    MaterialTheme {
        BusinessCardScreen()
    }
}

@Preview(showBackground = true)
@Composable
fun IndividualCardPreview() {
    MaterialTheme {
        BusinessCardItem(
            card = CardData(
                id = 0,
                name = "Amaley",
                title = "Software Developer",
                phone = "+254 700 000 000",
                email = "amaley@example.com",
                backgroundColor = Color(0xFF42A5F5)
            )
        )
    }
}
