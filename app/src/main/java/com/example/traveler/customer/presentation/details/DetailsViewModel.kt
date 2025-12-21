package com.example.traveler.customer.presentation.details

import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.traveler.core.util.Constants
import com.example.traveler.core.util.Resource
import com.example.traveler.customer.domain.model.Destination
import com.example.traveler.customer.domain.usecase.ObserveBookingStatusUseCase
import com.example.traveler.customer.domain.usecase.SendBookingUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DetailsState(
    val destination: Destination? = null,
    val isLoading: Boolean = false,
    val loadingMessage: String = "Loading...",
    val isBookingRequested: Boolean = false,
    val bookingRequestId: String? = null,
    val bookingStatus: String? = null,
    val error: String? = null
)

@HiltViewModel
class DetailsViewModel @Inject constructor(
    private val sendBookingUseCase: SendBookingUseCase,
    private val observeBookingStatusUseCase: ObserveBookingStatusUseCase,
    private val sharedPreferences: SharedPreferences
) : ViewModel() {

    private val _state = MutableStateFlow(DetailsState())
    val state = _state.asStateFlow()

    fun setDestination(destination: Destination) {
        _state.update { it.copy(destination = destination) }
    }

    fun sendBookingRequest() {
        val destination = _state.value.destination ?: return
        val customerId = sharedPreferences.getString(Constants.KEY_USER_ID, "") ?: return
        val customerEmail = sharedPreferences.getString(Constants.KEY_USER_EMAIL, "") ?: return

        viewModelScope.launch {
            _state.update {
                it.copy(
                    isLoading = true,
                    loadingMessage = "Sending request...",
                    isBookingRequested = true
                )
            }

            when (val result = sendBookingUseCase(customerId, customerEmail, destination)) {
                is Resource.Success -> {
                    val requestId = result.data ?: ""
                    _state.update {
                        it.copy(
                            bookingRequestId = requestId,
                            loadingMessage = "Waiting for response..."
                        )
                    }

                    // Observe booking status
                    observeBookingStatusUseCase(requestId).collect { bookingRequest ->
                        if (bookingRequest != null && bookingRequest.status != Constants.STATUS_PENDING) {
                            _state.update {
                                it.copy(
                                    isLoading = false,
                                    bookingStatus = bookingRequest.status,
                                    isBookingRequested = false
                                )
                            }
                        }
                    }
                }
                is Resource.Error -> {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = result.message,
                            isBookingRequested = false
                        )
                    }
                }
                is Resource.Loading -> {}
            }
        }
    }
}