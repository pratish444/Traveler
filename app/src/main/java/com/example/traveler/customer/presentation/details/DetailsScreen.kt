package com.example.traveler.customer.presentation.details

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.traveler.core.ui.theme.components.LoadingDialog
import com.example.traveler.core.ui.theme.components.PrimaryButton
import com.example.traveler.core.ui.theme.*
import com.example.traveler.customer.domain.model.Destination

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsScreen(
    destination: Destination,
    onNavigateBack: () -> Unit,
    onBookingComplete: (Boolean) -> Unit,
    viewModel: DetailsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(destination) {
        viewModel.setDestination(destination)
    }

    LaunchedEffect(state.bookingStatus) {
        if (state.bookingStatus != null) {
            onBookingComplete(state.bookingStatus == "accepted")
        }
    }

    if (state.isLoading) {
        LoadingDialog(message = state.loadingMessage)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Details",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent
                ),
                modifier = Modifier.background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF81D4FA),
                            Color.Transparent
                        )
                    )
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            // Hero Image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFFFB6C1),
                                Color(0xFF90EE90),
                                Color(0xFF87CEEB)
                            )
                        )
                    )
            )

            // Content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                // Location Name
                Text(
                    text = destination.name,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Gray900
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Location
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = Gray600,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = destination.location,
                        fontSize = 14.sp,
                        color = Gray600
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Rating & Price
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = Orange,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${destination.rating}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Gray900
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "(${destination.reviewCount})",
                            fontSize = 14.sp,
                            color = Gray600
                        )
                    }

                    Text(
                        text = "$${destination.pricePerPerson}/Person",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Amenities
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    AmenityIcon(Icons.Default.Wifi, "WiFi")
                    AmenityIcon(Icons.Default.Restaurant, "Food")
                    AmenityIcon(Icons.Default.Hotel, "Hotel")
                    AmenityIcon(Icons.Default.DirectionsCar, "Car")
                    AmenityIcon(Icons.Default.Flight, "Flight")
                }

                Spacer(modifier = Modifier.height(24.dp))

                // About Destination
                Text(
                    text = "About Destination",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Gray900
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = destination.description.ifEmpty {
                        "You will get a complete travel package on the beaches. Packages in the form of airline tickets, recommended hotels, transportation, have been supported by travelin."
                    },
                    fontSize = 14.sp,
                    color = Gray600,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Book Button
                PrimaryButton(
                    text = when {
                        state.isBookingRequested -> "Requesting..."
                        state.bookingStatus == "accepted" -> "Accepted!"
                        state.bookingStatus == "rejected" -> "Rejected"
                        else -> "Book Now"
                    },
                    onClick = viewModel::sendBookingRequest,
                    enabled = !state.isBookingRequested && state.bookingStatus == null,
                    containerColor = when (state.bookingStatus) {
                        "accepted" -> Green
                        "rejected" -> Red
                        else -> PrimaryBlue
                    }
                )
            }
        }
    }
}

@Composable
fun AmenityIcon(icon: ImageVector, label: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(Gray100)
                .border(1.dp, Gray200, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Gray600,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
