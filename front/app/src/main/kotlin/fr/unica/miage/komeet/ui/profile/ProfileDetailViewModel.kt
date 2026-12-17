package fr.unica.miage.komeet.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.unica.miage.komeet.data.remote.dto.ProfileDto
import fr.unica.miage.komeet.data.repository.ProfileRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileDetailUiState(
    val profile: ProfileDto? = null,
    val message: String? = null
)

class ProfileDetailViewModel(private val repository: ProfileRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(ProfileDetailUiState())
    val uiState = _uiState.asStateFlow()
    private var loadJob: Job? = null

    fun load(id: String) {
        loadJob?.cancel()
        _uiState.value = ProfileDetailUiState()
        loadJob = viewModelScope.launch {
            repository.getProfile(id)
                .onSuccess { p -> _uiState.value = ProfileDetailUiState(profile = p) }
                .onFailure { _uiState.value = ProfileDetailUiState(message = "Impossible de charger le profil") }
        }
    }

    fun like(id: String) {
        viewModelScope.launch {
            val text = if (repository.likeProfile(id).isSuccess) "Ajouté aux favoris ❤️" else "Échec du like"
            _uiState.update { it.copy(message = text) }
        }
    }
}