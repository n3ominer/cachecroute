package com.cachecrout.app.features.house.presentation

import androidx.lifecycle.ViewModel
import com.cachecrout.app.features.house.domain.HouseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * Écran « maison créée » : la seule action métier est d'ENTRER dans la maison qu'on vient de créer.
 *
 * PÉDAGO : `createHouse` a fabriqué la maison sans l'activer, pour que cet écran puisse afficher le
 * code. « Accéder au stock » appelle `enter(code)` : la maison courante devient non-nulle, et
 * `RootViewModel` considère désormais l'accueil comme destination de départ.
 */
@HiltViewModel
class HouseCreatedViewModel @Inject constructor(
    private val houseRepository: HouseRepository,
) : ViewModel() {

    fun enterHouse(code: String) = houseRepository.enter(code)
}
