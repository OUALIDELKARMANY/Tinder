package fr.unica.miage.komeet.ui.preferences

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.unica.miage.komeet.data.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PreferencesUiState(
    val minAge: Int = 18,
    val maxAge: Int = 99,
    val country: String = "France",
    val isLoading: Boolean = true,
    val message: String? = null
)

class PreferencesViewModel(private val repository: ProfileRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(PreferencesUiState())
    val uiState = _uiState.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _uiState.value = PreferencesUiState()
            repository.getPreferences()
                .onSuccess { p ->
                    _uiState.value = PreferencesUiState(
                        minAge = p.minAge ?: 18,
                        maxAge = p.maxAge ?: 99,
                        country = p.country ?: "France",
                        isLoading = false
                    )
                }
                .onFailure {
                    _uiState.value = PreferencesUiState(isLoading = false, message = "Chargement impossible")
                }
        }
    }

    fun setAges(min: Int, max: Int) = _uiState.update { it.copy(minAge = min, maxAge = max, message = null) }

    fun setCountry(value: String) = _uiState.update { it.copy(country = value, message = null) }

    fun save() {
        val s = _uiState.value
        viewModelScope.launch {
            val ok = repository.updatePreferences(s.minAge, s.maxAge, s.country.trim()).isSuccess
            _uiState.update { it.copy(message = if (ok) "Préférences enregistrées ✅" else "Échec de l'enregistrement") }
        }
    }
}