package com.ashley.receiptly.ui.theme.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ashley.receiptly.data.AuthViewModel
import com.ashley.receiptly.ui.theme.screens.ReceiptlySplashScreen
import com.ashley.receiptly.ui.theme.screens.auth.ReceiptlyLoginScreen
import com.ashley.receiptly.ui.theme.screens.auth.ReceiptlyRegisterScreen
import com.ashley.receiptly.ui.theme.screens.dashboard.ReceiptlyDashboard
import com.ashley.receiptly.ui.theme.screens.ManageStaffScreen
import com.ashley.receiptly.ui.theme.screens.NewReceiptScreen
import com.ashley.receiptly.ui.theme.screens.SettingsScreen
import com.ashley.receiptly.ui.theme.screens.SalesHistoryScreen

@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController(),
    startDestination: String = ROUTE_SPLASH
) {
    val context = LocalContext.current
    val authViewModel = remember { AuthViewModel(navController, context) }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(ROUTE_SPLASH) {
            ReceiptlySplashScreen(
                navController = navController,
                onAnimationFinished = {
                    if (authViewModel.isLoggedin()) {
                        navController.navigate(ROUTE_DASHBOARD) {
                            popUpTo(ROUTE_SPLASH) { inclusive = true }
                        }
                    } else {
                        navController.navigate(ROUTE_LOGIN) {
                            popUpTo(ROUTE_SPLASH) { inclusive = true }
                        }
                    }
                }
            )
        }
        composable(ROUTE_LOGIN) {
            ReceiptlyLoginScreen(
                navController = navController,
                onLoginClick = { email, pass ->
                    authViewModel.login(email, pass)
                }
            )
        }
        composable(ROUTE_REGISTER) {
            ReceiptlyRegisterScreen(
                navController = navController,
                onLoginClick = { navController.navigate(ROUTE_LOGIN) },
                onRegisterClick = { businessName, email, username, pass, confpass ->
                    authViewModel.signup(businessName, email, username, pass, confpass)
                },
                onGoogleSignInClick = {
                    // Logic for Google Sign In will be handled via launcher in the screen
                }
            )
        }
        composable(ROUTE_DASHBOARD) {
            ReceiptlyDashboard(navController = navController)
        }
        composable(ROUTE_STAFF) {
            ManageStaffScreen(navController = navController)
        }
        composable(ROUTE_NEW_RECEIPT) {
            NewReceiptScreen(navController = navController)
        }
        composable(ROUTE_SETTINGS) {
            SettingsScreen(navController = navController)
        }
        composable(ROUTE_SALES_HISTORY) {
            SalesHistoryScreen(navController = navController)
        }
    }
}
