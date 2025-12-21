package com.example.traveler.customer.presentation.auth
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.traveler.core.ui.theme.components.LoadingDialog
import com.example.traveler.core.ui.theme.components.PrimaryButton
import com.example.traveler.core.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OTPVerificationScreen(
    email: String,
    onNavigateBack: () -> Unit,
    onNavigateToHome: () -> Unit,
    viewModel: OTPViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.setEmail(email)
    }

    LaunchedEffect(state.isVerified) {
        if (state.isVerified) {
            onNavigateToHome()
        }
    }

    if (state.isLoading) {
        LoadingDialog(message = "Verifying...")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            // Email Icon
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(PrimaryBlue.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.MarkEmailRead,
                    contentDescription = "Email",
                    tint = PrimaryBlue,
                    modifier = Modifier.size(50.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Check your email",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Gray900
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "We've sent a verification code to",
                fontSize = 14.sp,
                color = Gray600,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = email,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Gray900,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(48.dp))

            Text(
                text = "Enter the 6-digit code",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Gray900,
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(modifier = Modifier.height(16.dp))

            OTPInputField(
                otp = state.otp,
                onOTPChange = viewModel::onOTPChange
            )

            Spacer(modifier = Modifier.height(32.dp))

            PrimaryButton(
                text = "Verify & Continue",
                onClick = viewModel::verifyOTP,
                enabled = state.otp.length == 6
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Resend Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Didn't receive the code? ",
                    fontSize = 14.sp,
                    color = Gray600
                )

                if (state.canResend) {
                    TextButton(onClick = viewModel::resendOTP) {
                        Text(
                            text = "Resend",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PrimaryBlue
                        )
                    }
                } else {
                    Text(
                        text = "Resend in ${state.resendCountdown}s",
                        fontSize = 14.sp,
                        color = Gray400
                    )
                }
            }

            if (state.error != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Red.copy(alpha = 0.1f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Email,
                            contentDescription = null,
                            tint = Red,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = state.error ?: "",
                            color = Red,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Help text
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Gray100
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "ðŸ’¡ Pro Tip",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Gray900
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Check your spam folder if you don't see the email in a few minutes.",
                        fontSize = 13.sp,
                        color = Gray600,
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}

@Composable
fun OTPInputField(
    otp: String,
    onOTPChange: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        repeat(6) { index ->
            OTPDigitBox(
                digit = otp.getOrNull(index)?.toString() ?: "",
                isFocused = otp.length == index
            )
        }
    }

    // Hidden text field for input
    BasicTextField(
        value = otp,
        onValueChange = { if (it.length <= 6) onOTPChange(it) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.size(0.dp)
    )
}

@Composable
fun OTPDigitBox(
    digit: String,
    isFocused: Boolean
) {
    Box(
        modifier = Modifier
            .size(52.dp)
            .background(
                if (digit.isNotEmpty()) PrimaryBlue.copy(alpha = 0.1f) else Gray100,
                RoundedCornerShape(12.dp)
            )
            .border(
                width = if (isFocused) 2.dp else 1.dp,
                color = if (isFocused) PrimaryBlue else if (digit.isNotEmpty()) PrimaryBlue.copy(alpha = 0.3f) else Gray200,
                shape = RoundedCornerShape(12.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = digit,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = if (digit.isNotEmpty()) PrimaryBlue else Gray400
        )
    }
}