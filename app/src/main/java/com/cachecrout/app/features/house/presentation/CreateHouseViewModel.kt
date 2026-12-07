package com.cachecrout.app.features.house.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cachecrout.app.features.house.domain.House
import com.cachecrout.app.features.house.domain.HouseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Écran « Créer une maison » : nom (max 30) puis création → émet le code à afficher. */
@HiltViewModel
class CreateHouseViewModel @Inject constructor(
    private val houseRepository: HouseRepository,
) : ViewModel() {

    private val _name = MutableStateFlow("")
    val name: StateFlow<String> = _name.asStateFlow()

    private val _created = Channel<House>(Channel.BUFFERED)
    /** Émet la maison créée (pour naviguer vers l'écran de succès avec son code et son nom). */
    val created: Flow<House> = _created.receiveAsFlow()

    /** Tronque à `MAX_NAME` plutôt que d'ignorer la saisie : un collage trop long reste utilisable. */
    fun onNameChange(value: String) {
        _name.value = value.take(MAX_NAME)
    }

    fun createHouse() {
        val name = _name.value.trim()
        if (name.isEmpty()) return
        viewModelScope.launch {
            val house = houseRepository.createHouse(name)
            _created.send(house)
        }
    }

    companion object {
        const val MAX_NAME = 30
    }
}
