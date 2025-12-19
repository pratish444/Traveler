package com.example.traveler.core.ui.theme.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.traveler.core.ui.theme.Gray900
import com.example.traveler.core.ui.theme.PrimaryBlue
import com.example.traveler.core.ui.theme.White

@Composable
fun LoadingDialog(
    message: String = "Loading..."
) {
    Dialog(onDismissRequest = {}) {
        Box(
            modifier = Modifier
                .size(150.dp)
                .background(White, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                CircularProgressIndicator(
                    color = PrimaryBlue,
                    modifier = Modifier.size(48.dp)
                )
                Text(
                    text = message,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Gray900
                )
            }
        }
    }
}