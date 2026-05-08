package com.ashley.receiptly.ui.theme.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.ashley.receiptly.ui.theme.ReceiptlyGreen
import kotlinx.coroutines.delay

@Composable
fun ReceiptlySplashScreen(navController: NavController, onAnimationFinished: () -> Unit) {
    var startAnimation by remember { mutableStateOf(false) }
    var showFullWord by remember { mutableStateOf(false) }

    // 1. Zoom/Scale animation for the initial 'R'
    val scale by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0.3f,
        animationSpec = overshootInterpolator(1200),
        label = "LogoScale",
    )

    // 2. Alpha/Fade animation for the rest of the word "eceiptly"
    val wordAlpha by animateFloatAsState(
        targetValue = if (showFullWord) 1f else 0f,
        animationSpec = tween(800),
        label = "WordAlpha"
    )

    LaunchedEffect(Unit) {
        startAnimation = true
        delay(1000) // Wait for 'R' to zoom in
        showFullWord = true
        delay(1500) // Total splash duration
        onAnimationFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // The Large "R"
            Text(
                text = "R",
                color = ReceiptlyGreen,
                fontSize = if (showFullWord) 80.sp else 120.sp, // Shrink slightly when word appears
                fontWeight = FontWeight.Black,
                modifier = Modifier.scale(scale)
            )

            // The rest of "eceiptly"
            if (showFullWord) {
                AnimatedVisibility(
                    visible = showFullWord,
                    enter = fadeIn(animationSpec = tween(800)) + expandHorizontally()
                ) {
                    Text(
                        text = "eceiptly",
                        color = ReceiptlyGreen,
                        fontSize = 80.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 2.dp)
                    )
                }
            }
        }
    }
}

// Custom interpolator for that "interactive" bounce effect
fun overshootInterpolator(duration: Int) = tween<Float>(
    durationMillis = duration,
    easing = { OvershootInterpolator(2f).getInterpolation(it) },
)

// Helper class for the bounce effect (standard in Android)
class OvershootInterpolator(private val tension: Float) : android.view.animation.Interpolator {
    override fun getInterpolation(t: Float): Float {
        var it = t - 1.0f
        return it * it * ((tension + 1) * it + tension) + 1.0f
    }
}
@Preview(showBackground = true)
@Composable
fun SplashScreenPreview() {
    ReceiptlySplashScreen(navController = rememberNavController(), onAnimationFinished = {})
}
