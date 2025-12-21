package com.example.traveler.customer.presentation.auth

import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.traveler.core.util.Constants
import com.example.traveler.core.util.Resource
import com.example.traveler.customer.domain.repository.CustomerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OTPState(
    val email: String = "",
    val otp: String = "",
    val isLoading: Boolean = false,
    val isVerified: Boolean = false,
    val error: String? = null,
    val canResend: Boolean = false,
    val resendCountdown: Int = 60
)

@HiltViewModel
class OTPViewModel @Inject constructor(
    private val repository: CustomerRepository,
    private val sharedPreferences: SharedPreferences
) : ViewModel() {

    private val _state = MutableStateFlow(OTPState())
    val state = _state.asStateFlow()

    private var countdownJob: Job? = null

    fun setEmail(email: String) {
        _state.update {
            it.copy(
                email = email,
                otp = "",
                error = null,
                canResend = false,
                resendCountdown = 60
            )
        }
        startResendCountdown()
    }

    fun onOTPChange(otp: String) {
        if (otp.length <= 6 && otp.all { it.isDigit() }) {
            _state.update { it.copy(otp = otp, error = null) }
        }
    }

    fun verifyOTP() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            val result = repository.verifyEmailOTP(
                _state.value.email,
                _state.value.otp
            )

            when (result) {
                is Resource.Success -> {
                    // verifyEmailOTP returns Pair<String, String> (userId, email)
                    val (userId, userEmail) = result.data ?: Pair("", "")

                    sharedPreferences.edit()
                        .putString(Constants.KEY_USER_ID, userId)
                        .putString(Constants.KEY_USER_EMAIL, userEmail)
                        .putBoolean(Constants.KEY_IS_OWNER, false)
                        .apply()

                    _state.update {
                        it.copy(
                            isLoading = false,
                            isVerified = true
                        )
                    }
                }

                is Resource.Error -> {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }

                is Resource.Loading -> {
                    // Already in loading state
                }
            }
        }
    }

    fun resendOTP() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            val result = repository.resendOTP(_state.value.email)

            when (result) {
                is Resource.Success -> {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            otp = "",
                            canResend = false,
                            resendCountdown = 60
                        )
                    }
                    startResendCountdown()
                }

                is Resource.Error -> {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }

                is Resource.Loading -> {
                    // No-op
                }
            }
        }
    }

    private fun startResendCountdown() {
        countdownJob?.cancel()

        countdownJob = viewModelScope.launch {
            for (i in 60 downTo 0) {
                _state.update { it.copy(resendCountdown = i) }
                delay(1000)
            }
            _state.update { it.copy(canResend = true) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        countdownJob?.cancel()
    }
}