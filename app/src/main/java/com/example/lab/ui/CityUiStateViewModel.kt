package com.example.lab.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class CityUiStateViewModel : ViewModel() {
    var isDrawerOpen by mutableStateOf(false)
        private set

    var selectedBottomRoute by mutableStateOf(BottomDestination.Home.route)
        private set

    fun updateDrawerState(isOpen: Boolean) {
        isDrawerOpen = isOpen
    }

    fun updateSelectedBottomRoute(route: String) {
        selectedBottomRoute = route
    }
}
