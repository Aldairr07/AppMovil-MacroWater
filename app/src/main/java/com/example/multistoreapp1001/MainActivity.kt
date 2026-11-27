package com.example.multistoreapp1001

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.rememberNavController
import com.example.multistoreapp1001.data.local.ThemePreferences
import com.example.multistoreapp1001.data.repository.AuthRepository
import com.example.multistoreapp1001.navigation.AppNavHost
import com.example.multistoreapp1001.navigation.AppRoute
import com.example.multistoreapp1001.ui.theme.MultiStoreApp1001Theme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var authRepository: AuthRepository

    @Inject
    lateinit var themePreferences: ThemePreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Si ya hay una sesión guardada, se entra directo a la pantalla principal.
        val inicio = if (authRepository.usuarioActual != null) {
            AppRoute.Home.route
        } else {
            AppRoute.Auth.route
        }

        setContent {
            val modoOscuroGuardado by themePreferences.modoOscuro.collectAsState(initial = null)
            val modoOscuro = modoOscuroGuardado ?: isSystemInDarkTheme()

            MultiStoreApp1001Theme(darkTheme = modoOscuro) {
                val navController = rememberNavController()
                AppNavHost(
                    navController = navController,
                    startDestination = inicio
                )
            }
        }
    }
}
