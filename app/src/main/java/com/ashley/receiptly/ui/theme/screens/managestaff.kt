package com.ashley.receiptly.ui.theme.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.ashley.receiptly.data.StaffViewModel
import com.ashley.receiptly.models.Staff
import com.ashley.receiptly.ui.theme.ReceiptlyGreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageStaffScreen(navController: NavController) {
    val context = LocalContext.current
    val viewModel = remember { StaffViewModel(context) }
    
    // Form States
    var staffName by remember { mutableStateOf("") }
    var staffRole by remember { mutableStateOf("") }
    var staffPhone by remember { mutableStateOf("") }
    var staffEmail by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Staff Management",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ReceiptlyGreen)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = Color.White
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Add New Employee",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = ReceiptlyGreen
                )
                
                Text(
                    text = "Fill in the details below to add a member to your staff.",
                    fontSize = 14.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Form Fields
                StaffFormField(
                    value = staffName,
                    onValueChange = { staffName = it },
                    label = "Full Name",
                    placeholder = "e.g. John Doe",
                    icon = Icons.Default.Person
                )

                Spacer(modifier = Modifier.height(12.dp))

                StaffFormField(
                    value = staffRole,
                    onValueChange = { staffRole = it },
                    label = "Job Role",
                    placeholder = "e.g. Sales Associate",
                    icon = Icons.Default.Badge
                )

                Spacer(modifier = Modifier.height(12.dp))

                StaffFormField(
                    value = staffPhone,
                    onValueChange = { staffPhone = it },
                    label = "Phone Number",
                    placeholder = "e.g. 0712345678",
                    icon = Icons.Default.Phone,
                    keyboardType = KeyboardType.Phone
                )

                Spacer(modifier = Modifier.height(12.dp))

                StaffFormField(
                    value = staffEmail,
                    onValueChange = { staffEmail = it },
                    label = "Email Address",
                    placeholder = "e.g. john@example.com",
                    icon = Icons.Default.Email,
                    keyboardType = KeyboardType.Email
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Save Staff Button
                Button(
                    onClick = {
                        if (staffName.isNotBlank() && staffRole.isNotBlank()) {
                            viewModel.addStaff(staffName, staffRole, staffPhone, staffEmail)
                            // Reset form
                            staffName = ""
                            staffRole = ""
                            staffPhone = ""
                            staffEmail = ""
                        } else {
                            Toast.makeText(context, "Please fill in Name and Role", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ReceiptlyGreen)
                ) {
                    Icon(Icons.Default.GroupAdd, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add Staff Member", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    text = "Current Staff",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = ReceiptlyGreen
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (viewModel.staffList.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No staff members added yet", color = Color.Gray)
                    }
                }
            }

            items(viewModel.staffList) { staff ->
                StaffItem(staff = staff, onDelete = { viewModel.deleteStaff(staff.id) })
            }
            
            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun StaffFormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        leadingIcon = { Icon(icon, contentDescription = null, tint = ReceiptlyGreen) },
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ReceiptlyGreen,
            focusedLabelColor = ReceiptlyGreen
        )
    )
}

@Composable
fun StaffItem(staff: Staff, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(ReceiptlyGreen.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = staff.name.take(1).uppercase(),
                    color = ReceiptlyGreen,
                    fontWeight = FontWeight.Bold
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(text = staff.name, fontWeight = FontWeight.Bold, color = Color.Black)
                Text(text = staff.role, fontSize = 12.sp, color = Color.Gray)
            }
            
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red.copy(alpha = 0.6f))
            }
        }
    }
}
