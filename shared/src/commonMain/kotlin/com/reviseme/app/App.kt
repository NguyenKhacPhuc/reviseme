package com.reviseme.app

import androidx.compose.runtime.Composable
import cafe.adriel.voyager.navigator.Navigator
import cafe.adriel.voyager.transitions.SlideTransition
import com.reviseme.app.di.AppModule
import com.reviseme.app.presentation.screens.MainScreen
import com.reviseme.app.presentation.screens.auth.AuthScreen
import com.reviseme.app.presentation.theme.ReviseMeTheme

@Composable
fun App() {
    ReviseMeTheme {
        val startScreen = if (AppModule.authRepository.isLoggedIn()) {
            MainScreen()
        } else {
            AuthScreen()
        }
        Navigator(startScreen) {
            SlideTransition(it)
        }
    }
}
