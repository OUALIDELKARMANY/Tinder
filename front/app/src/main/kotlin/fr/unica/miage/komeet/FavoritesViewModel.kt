package fr.unica.miage.komeet.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.unica.miage.komeet.data.remote.dto.ProfileDto
import fr.unica.miage.komeet.data.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FavoritesUiState(
    val profiles: List<ProfileDto> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class FavoritesViewModel(
    private val profileRepository: ProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FavoritesUiState())
    val uiState: StateFlow<FavoritesUiState> = _uiState.asStateFlow()

    fun loadFavorites() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            profileRepository.getFavorites(page = 1, pageSize = 30).fold(
                onSuccess = { response ->
                    _uiState.update {
                        it.copy(profiles = response.items.map { fav -> fav.profile }, isLoading = false)
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = error.message ?: "Impossible de charger les favoris")
                    }
                }
            )
        }
    }

    fun removeFavorite(profileId: String) {
        viewModelScope.launch {
            profileRepository.removeFavorite(profileId).fold(
                onSuccess = {
                    _uiState.update { state ->
                        state.copy(profiles = state.profiles.filterNot { it.id == profileId })
                    }
                },
                onFailure = { error ->
                    _uiState.update { it.copy(errorMessage = error.message ?: "Suppression impossible") }
                }
            )
        }
    }
}