package com.ashley.receiptly.ui.theme.screens.dashboard

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.ashley.receiptly.data.AuthViewModel
import com.ashley.receiptly.data.BusinessDataStore
import com.ashley.receiptly.data.ReceiptViewModel
import com.ashley.receiptly.network.RetrofitClient
import com.ashley.receiptly.services.MpesaService
import com.ashley.receiptly.ui.theme.ReceiptlyBlack
import com.ashley.receiptly.ui.theme.ReceiptlyGreen
import com.ashley.receiptly.ui.theme.navigation.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReceiptlyDashboard(navController: NavController) {
    val context = LocalContext.current
    val authViewModel = remember { AuthViewModel(navController, context) }
    val dataStore = remember { BusinessDataStore(context) }
    val receiptViewModel = remember { ReceiptViewModel(context) }
    
    val businessName by dataStore.businessNameFlow.collectAsState(initial = "Guest")
    val receipts = receiptViewModel.receiptsList
    
    // Statistics Calculations
    val totalRevenue = receipts.sumOf { it.amount }
    val totalReceiptsCount = receipts.size
    val averageOrderValue = if (totalReceiptsCount > 0) totalRevenue / totalReceiptsCount else 0.0

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val configuration = LocalConfiguration.current
    val isTablet = configuration.screenWidthDp >= 600

    // M-Pesa State
    var showPaymentDialog by remember { mutableStateOf(false) }
    val mpesaService = remember { MpesaService(RetrofitClient.darajaApi, context) }

    if (showPaymentDialog) {
        PromptPaymentDialog(
            onDismiss = { showPaymentDialog = false },
            onConfirm = { phone, amount ->
                scope.launch {
                    val response = mpesaService.initiateStkPush(phone, amount)
                    if (response != null) {
                        Toast.makeText(context, "STK Push Sent Successfully", Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(context, "STK Push Failed", Toast.LENGTH_LONG).show()
                    }
                }
                showPaymentDialog = false
            }
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = ReceiptlyBlack,
                modifier = Modifier.width(280.dp)
            ) {
                SidebarContent(navController, businessName, onSignOut = { authViewModel.logout() })
            }
        },
        gesturesEnabled = !isTablet
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            "RECEIPTLY",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.sp
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFFF8F9FA)
                    )
                )
            },
            containerColor = Color(0xFFF8F9FA)
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 24.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Spacer(modifier = Modifier.height(16.dp))
                
                HeaderSection(name = businessName.ifEmpty { "Guest" })

                ActionButtonsSection(
                    navController = navController,
                    onPromptPaymentClick = { showPaymentDialog = true }
                )

                // Statistics Cards - Responsive Layout
                if (isTablet) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        StatCard(
                            title = "Total Revenue",
                            value = "KES ${String.format("%.2f", totalRevenue)}",
                            subValue = "All Time",
                            icon = Icons.Default.MonetizationOn,
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            title = "Total Receipts",
                            value = "$totalReceiptsCount",
                            subValue = "All Time",
                            icon = Icons.AutoMirrored.Filled.ReceiptLong,
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            title = "Avg. Order Value",
                            value = "KES ${String.format("%.2f", averageOrderValue)}",
                            subValue = "All Time",
                            icon = Icons.Default.Analytics,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        StatCard(
                            title = "Total Revenue",
                            value = "KES ${String.format("%.2f", totalRevenue)}",
                            subValue = "All Time",
                            icon = Icons.Default.MonetizationOn,
                            modifier = Modifier.fillMaxWidth()
                        )
                        StatCard(
                            title = "Total Receipts",
                            value = "$totalReceiptsCount",
                            subValue = "All Time",
                            icon = Icons.AutoMirrored.Filled.ReceiptLong,
                            modifier = Modifier.fillMaxWidth()
                        )
                        StatCard(
                            title = "Avg. Order Value",
                            value = "KES ${String.format("%.2f", averageOrderValue)}",
                            subValue = "All Time",
                            icon = Icons.Default.Analytics,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun PromptPaymentDialog(onDismiss: () -> Unit, onConfirm: (String, String) -> Unit) {
    var phone by remember { mutableStateOf("254708374149") } // Pre-filled with common sandbox test number
    var amount by remember { mutableStateOf("1") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("M-Pesa STK Push") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Note: In Sandbox mode, only whitelisted test numbers work.",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number") },
                    placeholder = { Text("2547XXXXXXXX") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Phone)
                )
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount") },
                    placeholder = { Text("1") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(phone, amount) },
                colors = ButtonDefaults.buttonColors(containerColor = ReceiptlyGreen)
            ) {
                Text("Send Prompt")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun SidebarContent(navController: NavController, businessName: String, onSignOut: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .padding(24.dp)
    ) {
        Text(
            text = "RECEIPTLY",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 2.sp
        )

        Spacer(modifier = Modifier.height(40.dp))

        Text("MENU", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))

        NavigationItem("Dashboard", Icons.Default.Dashboard, isSelected = true) {
            navController.navigate(ROUTE_DASHBOARD)
        }
        NavigationItem("New Receipt", Icons.Default.AddBox) {
            navController.navigate(ROUTE_NEW_RECEIPT)
        }
        NavigationItem("Sales History", Icons.Default.History) {
            navController.navigate(ROUTE_SALES_HISTORY)
        }
        NavigationItem("Staff Management", Icons.Default.People) {
            navController.navigate(ROUTE_STAFF)
        }
        NavigationItem("Settings", Icons.Default.Settings) {
            navController.navigate(ROUTE_SETTINGS)
        }

        Spacer(modifier = Modifier.weight(1f))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(40.dp).clip(CircleShape).background(ReceiptlyGreen),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (businessName.isNotEmpty()) businessName.take(2).uppercase() else "G",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = businessName.ifEmpty { "Guest User" },
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "owner • Sign out",
                    color = Color.Gray,
                    fontSize = 12.sp,
                    modifier = Modifier.clickable { onSignOut() }
                )
            }
        }
    }
}

@Composable
fun HeaderSection(name: String) {
    val calendar = Calendar.getInstance()
    val hour = calendar.get(Calendar.HOUR_OF_DAY)
    
    val greeting = when (hour) {
        in 0..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        else -> "Good evening"
    }
    
    val sdf = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault())
    val currentDate = sdf.format(Date())

    Column {
        Text(
            text = "$greeting,",
            fontSize = 24.sp,
            fontWeight = FontWeight.Light,
            color = Color.DarkGray
        )
        Text(
            text = "$name 👋",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = ReceiptlyBlack
        )
        Text(
            text = currentDate,
            fontSize = 14.sp,
            color = Color.Gray,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
fun ActionButtonsSection(navController: NavController, onPromptPaymentClick: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Button(
            onClick = onPromptPaymentClick,
            colors = ButtonDefaults.buttonColors(containerColor = ReceiptlyBlack),
            shape = RoundedCornerShape(8.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Icon(Icons.Default.Payment, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Prompt Payment", fontSize = 14.sp)
        }

        Button(
            onClick = { navController.navigate(ROUTE_NEW_RECEIPT) },
            colors = ButtonDefaults.buttonColors(containerColor = ReceiptlyGreen),
            shape = RoundedCornerShape(8.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("New Receipt", fontSize = 14.sp)
        }
    }
}

@Composable
fun StatCard(title: String, value: String, subValue: String, icon: ImageVector, modifier: Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ReceiptlyBlack)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Icon(icon, contentDescription = null, tint = ReceiptlyGreen, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text(title, color = Color.Gray, fontSize = 12.sp)
            Text(
                value,
                color = ReceiptlyGreen,
                fontSize = 20.sp, // Reduced font size to avoid squeezing
                fontWeight = FontWeight.Black,
                modifier = Modifier.padding(vertical = 4.dp)
            )
            Text(subValue, color = Color.DarkGray, fontSize = 11.sp)
        }
    }
}

@Composable
fun NavigationItem(label: String, icon: ImageVector, isSelected: Boolean = false, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() },
        color = if (isSelected) ReceiptlyGreen.copy(alpha = 0.2f) else Color.Transparent,
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (isSelected) ReceiptlyGreen else Color.Gray,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = label,
                color = if (isSelected) Color.White else Color.Gray,
                fontSize = 14.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
fun DashboardMobilePreview() {
    ReceiptlyDashboard(navController = rememberNavController())
}

@Preview(showBackground = true, widthDp = 1280, heightDp = 800)
@Composable
fun DashboardTabletPreview() {
    ReceiptlyDashboard(navController = rememberNavController())
}
