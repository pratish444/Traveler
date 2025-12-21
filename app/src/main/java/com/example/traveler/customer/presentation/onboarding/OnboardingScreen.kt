package com.example.traveler.customer.presentation.onboarding

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.traveler.core.ui.theme.components.PrimaryButton
import com.example.traveler.core.ui.theme.Gray600
import com.example.traveler.core.ui.theme.Gray900
import com.example.traveler.core.ui.theme.Orange
import com.example.traveler.core.ui.theme.White

@Composable
fun OnboardingScreen(
    onNavigateToSignIn: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFB3E5FC),
                        Color(0xFF81D4FA),
                        White
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(60.dp))

            // Illustration
            Box(
                modifier = Modifier
                    .size(300.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                // Add sailboat illustration here
                Text(
                    text = "⛵",
                    fontSize = 120.sp
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Title
            Text(
                text = buildAnnotatedString {
                    append("Life is short and the\nworld is ")
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append("wide")
                    }
                },
                fontSize = 28.sp,
                fontWeight = FontWeight.Normal,
                color = Gray900,
                textAlign = TextAlign.Center,
                lineHeight = 36.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Subtitle
            Text(
                text = "At Friends tours and travel, we customize\nreliable and trustworthy educational tours to\ndestinations all over the world",
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                color = Gray600,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.weight(1f))

            // Get Started Button
            PrimaryButton(
                text = "Get Started",
                onClick = onNavigateToSignIn,
                modifier = Modifier.padding(bottom = 32.dp)
            )
        }
    }
}
