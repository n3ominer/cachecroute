package com.cachecrout.app.features.house.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cachecrout.app.features.house.domain.House
import com.cachecrout.app.features.house.domain.HouseJoinResult
import com.cachecrout.app.features.house.domain.HouseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** État de l'écran « Rejoindre » : code en cours, erreur, et déclencheur de secousse. */
data class JoinHouseUiState(
    val code: String = "",
    val error: Boolean = false,
    val shakeTrigger: Int = 0,
) {
    val isComplete: Boolean get() = code.length == CODE_LENGTH

    companion object {
        const val CODE_LENGTH = 4
    }
}

/**
 * Logique du pavé « Rejoindre une maison ». Cible de `JoinHouseViewModelTest`.
 *
 * PÉDAGO : toute la logique du code (ajout, suppression, validation, erreur) est ici, pas dans
 * l'écran. On n'utilise jamais le clavier système : ce ViewModel pilote l'état, le `NumericKeypad`
 * envoie les chiffres.
 */
@HiltViewModel
class JoinHouseViewModel @Inject constructor(
    private val houseRepository: HouseRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(JoinHouseUiState())
    val state: StateFlow<JoinHouseUiState> = _state.asStateFlow()

    private val _joined = Channel<House>(Channel.BUFFERED)
    val joined: Flow<House> = _joined.receiveAsFlow()

    fun onDigit(digit: Char) {
        val current = _state.value
        // Le premier chiffre tapé après une erreur efface tout et repart de zéro.
        if (current.error) {
            _state.value = JoinHouseUiState(code = digit.toString())
            return
        }
        if (current.code.length < JoinHouseUiState.CODE_LENGTH) {
            _state.update { it.copy(code = it.code + digit) }
        }
    }

    fun onBackspace() {
        _state.update { it.copy(code = it.code.dropLast(1), error = false) }
    }

    fun validate() {
        val current = _state.value
        if (!current.isComplete) return
        viewModelScope.launch {
            when (val result = houseRepository.joinHouse(current.code)) {
                is HouseJoinResult.Success -> _joined.send(result.house)
                HouseJoinResult.NotFound -> _state.update {
                    it.copy(error = true, shakeTrigger = it.shakeTrigger + 1)
                }
            }
        }
    }
}
