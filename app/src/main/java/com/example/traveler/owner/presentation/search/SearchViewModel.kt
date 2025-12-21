package com.example.traveler.owner.presentation.search

import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.traveler.core.util.Constants
import com.example.traveler.core.util.Resource
import com.example.traveler.owner.domain.model.Location
import com.example.traveler.owner.domain.repository.OwnerRepository
import com.example.traveler.owner.domain.usecase.SetActiveLocationUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SearchState(
    val searchQuery: String = "",
    val locations: List<Location> = emptyList(),
    val filteredLocations: List<Location> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repository: OwnerRepository,
    private val setActiveLocationUseCase: SetActiveLocationUseCase,
    private val sharedPreferences: SharedPreferences
) : ViewModel() {

    private val _state = MutableStateFlow(SearchState())
    val state = _state.asStateFlow()

    fun loadLocations() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            repository.getLocations().collect { result ->
                when (result) {
                    is Resource.Success -> {
                        val locations = result.data ?: emptyList()
                        _state.update {
                            it.copy(
                                locations = locations,
                                filteredLocations = locations,
                                isLoading = false
                            )
                        }
                    }
                    is Resource.Error -> {
                        _state.update {
                            it.copy(
                                error = result.message,
                                isLoading = false
                            )
                        }
                    }
                    is Resource.Loading -> {
                        _state.update { it.copy(isLoading = true) }
                    }
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _state.update {
            it.copy(
                searchQuery = query,
                filteredLocations = if (query.isBlank()) {
                    it.locations
                } else {
                    it.locations.filter { location ->
                        location.name.contains(query, ignoreCase = true) ||
                                location.city.contains(query, ignoreCase = true)
                    }
                }
            )
        }
    }

    fun selectLocation(location: Location) {
        val ownerId = sharedPreferences.getString(Constants.KEY_USER_ID, "") ?: return

        viewModelScope.launch {
            setActiveLocationUseCase(ownerId, location.id)
        }
    }
}