package com.example.traveler.owner.presentation.chats

import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.traveler.core.util.Constants
import com.example.traveler.owner.domain.model.BookingRequestOwner
import com.example.traveler.owner.domain.usecase.ObserveRequestsUseCase
import com.example.traveler.owner.domain.usecase.RespondToRequestUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChatsState(
    val pendingRequest: BookingRequestOwner? = null,
    val wasAccepted: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ChatsViewModel @Inject constructor(
    private val observeRequestsUseCase: ObserveRequestsUseCase,
    private val respondToRequestUseCase: RespondToRequestUseCase,
    private val sharedPreferences: SharedPreferences
) : ViewModel() {

    private val _state = MutableStateFlow(ChatsState())
    val state = _state.asStateFlow()

    fun observeRequests() {
        val ownerId = sharedPreferences.getString(Constants.KEY_USER_ID, "") ?: return

        viewModelScope.launch {
            observeRequestsUseCase(ownerId).collect { requests ->
                _state.update {
                    it.copy(
                        pendingRequest = requests.firstOrNull(),
                        wasAccepted = false
                    )
                }
            }
        }
    }

    fun respondToRequest(accept: Boolean) {
        val requestId = _state.value.pendingRequest?.id ?: return

        viewModelScope.launch {
            respondToRequestUseCase(requestId, accept)
            _state.update {
                it.copy(
                    wasAccepted = accept,
                    pendingRequest = null
                )
            }
        }
    }
}