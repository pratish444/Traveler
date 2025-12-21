package com.example.traveler.owner.presentation.chats

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.traveler.core.ui.theme.*
import com.example.traveler.owner.domain.model.BookingRequestOwner
import com.example.traveler.owner.domain.model.Location

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatsScreen(
    location: Location,
    onNavigateBack: () -> Unit,
    viewModel: ChatsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(location) {
        viewModel.observeRequests()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = location.name,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Active Now",
                            fontSize = 12.sp,
                            color = Green
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (state.pendingRequest != null) {
                RequestCard(
                    request = state.pendingRequest!!,
                    onAccept = { viewModel.respondToRequest(true) },
                    onReject = { viewModel.respondToRequest(false) }
                )
            } else if (state.wasAccepted) {
                AcceptedMessage()
            } else {
                EmptyRequestsMessage()
            }
        }
    }
}

@Composable
fun RequestCard(
    request: BookingRequestOwner,
    onAccept: () -> Unit,
    onReject: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Gray50)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "New Request from User",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Gray900
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Customer: ${request.customerEmail}",
                    fontSize = 14.sp,
                    color = Gray600
                )

                Text(
                    text = "Destination: ${request.destinationName}",
                    fontSize = 14.sp,
                    color = Gray600
                )

                Spacer(modifier = Modifier.height(32.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    FloatingActionButton(
                        onClick = onAccept,
                        containerColor = PrimaryBlue,
                        contentColor = White,
                        modifier = Modifier.size(64.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Accept",
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    FloatingActionButton(
                        onClick = onReject,
                        containerColor = Red,
                        contentColor = White,
                        modifier = Modifier.size(64.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Reject",
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AcceptedMessage() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(Green.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Kabi",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Green
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Accepted Successfully",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = Gray900
            )
        }
    }
}

@Composable
fun EmptyRequestsMessage() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "No pending requests",
            fontSize = 16.sp,
            color = Gray600
        )
    }
}