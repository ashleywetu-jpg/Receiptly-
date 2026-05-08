package com.ashley.receiptly.ui.theme.screens.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.ashley.receiptly.R
import com.ashley.receiptly.ui.theme.navigation.ROUTE_REGISTER
import com.ashley.receiptly.ui.theme.ReceiptlyGreen

@Composable
fun OnBoardingScreen1(navController: NavController) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(R.drawable.ic_launcher_foreground),
            contentDescription = "product",
            modifier = Modifier.size(300.dp),
        )

        Spacer(modifier = Modifier.height(10.dp))



        Text(
            text = "Welcome to Receiptly",
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = FontFamily.Monospace,
            color = ReceiptlyGreen,


        )

        Text(
            text = ""

        )

        Button(
            onClick = {navController.navigate(ROUTE_REGISTER)},
            colors = ButtonDefaults.buttonColors(containerColor = ReceiptlyGreen),
            shape = RoundedCornerShape(size = 10.dp)


        ) {
            Text("Get started")

        }

    }
}

@Preview(showBackground = true)
@Composable
fun OnBoardingScreen1Preview() {
    OnBoardingScreen1(rememberNavController())
}
