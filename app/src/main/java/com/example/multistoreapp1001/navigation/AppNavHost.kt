package com.example.multistoreapp1001.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.multistoreapp1001.presentation.alimentos.AlimentoFormScreen
import com.example.multistoreapp1001.presentation.alimentos.AlimentosScreen
import com.example.multistoreapp1001.presentation.auth.AuthScreen
import com.example.multistoreapp1001.presentation.auth.AuthViewModel
import com.example.multistoreapp1001.presentation.comida.ComidaScreen
import com.example.multistoreapp1001.presentation.historial.HistorialScreen
import com.example.multistoreapp1001.presentation.home.HomeScreen
import com.example.multistoreapp1001.presentation.home.HomeViewModel
import com.example.multistoreapp1001.presentation.login.LoginScreen
import com.example.multistoreapp1001.presentation.perfil.PerfilScreen
import com.example.multistoreapp1001.presentation.registerCustomer.RegisterCustomerScreen
import com.example.multistoreapp1001.presentation.registerSeller.RegisterSellerScreen
import com.example.multistoreapp1001.presentation.registerStore.RegisterStoreScreen
import com.example.multistoreapp1001.presentation.requerimientos.RequerimientosScreen
import com.example.multistoreapp1001.presentation.selectRole.SelectRoleScreen

@Composable
fun AppNavHost(
    navController: NavHostController,
    startDestination: String = AppRoute.Auth.route
){
    NavHost(
        navController = navController,
        startDestination = startDestination
    ){
        // ---------- MacroWater ----------
        composable(AppRoute.Auth.route) {
            AuthScreen(
                onAutenticado = {
                    navController.navigate(AppRoute.Home.route) {
                        popUpTo(AppRoute.Auth.route) { inclusive = true }
                    }
                }
            )
        }

        composable(AppRoute.Home.route) {
            val authViewModel: AuthViewModel = hiltViewModel()
            val homeViewModel: HomeViewModel = hiltViewModel()
            val resumen by homeViewModel.resumen.collectAsState()
            val metas by homeViewModel.metas.collectAsState()
            val nombre by homeViewModel.nombre.collectAsState()
            val registrosAgua by homeViewModel.registrosAgua.collectAsState()
            HomeScreen(
                resumen = resumen,
                metas = metas,
                correo = authViewModel.correoActual(),
                nombre = nombre,
                registrosAgua = registrosAgua,
                onCerrarSesion = {
                    authViewModel.cerrarSesion()
                    navController.navigate(AppRoute.Auth.route) {
                        popUpTo(AppRoute.Home.route) { inclusive = true }
                    }
                },
                onOpenComida = { tipo ->
                    navController.navigate(AppRoute.Comida.createRoute(tipo.nombre))
                },
                onOpenAlimentos = { navController.navigate(AppRoute.Alimentos.route) },
                onOpenHistorial = { navController.navigate(AppRoute.Historial.route) },
                onOpenRequerimientos = { navController.navigate(AppRoute.Requerimientos.route) },
                onOpenPerfil = { navController.navigate(AppRoute.Perfil.route) },
                onAgregarAgua = { litros -> homeViewModel.agregarAgua(litros) },
                onEliminarAgua = { registro -> homeViewModel.eliminarAgua(registro) }
            )
        }

        // Desayuno, Almuerzo, Comida y Cena comparten la misma pantalla.
        composable(
            route = AppRoute.Comida.route,
            arguments = listOf(navArgument("nombre") { type = NavType.StringType })
        ) {
            ComidaScreen(
                onBack = { navController.popBackStack() },
                onIrAAlimentos = { navController.navigate(AppRoute.Alimentos.route) }
            )
        }

        composable(AppRoute.Alimentos.route) {
            AlimentosScreen(
                onBack = { navController.popBackStack() },
                onAgregar = { navController.navigate(AppRoute.AlimentoForm.createRoute()) },
                onEditar = { id -> navController.navigate(AppRoute.AlimentoForm.createRoute(id)) }
            )
        }

        composable(
            route = AppRoute.AlimentoForm.route,
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) {
            AlimentoFormScreen(onBack = { navController.popBackStack() })
        }

        composable(AppRoute.Historial.route) {
            HistorialScreen(onBack = { navController.popBackStack() })
        }

        composable(AppRoute.Requerimientos.route) {
            RequerimientosScreen(onBack = { navController.popBackStack() })
        }

        composable(AppRoute.Perfil.route) {
            PerfilScreen(onBack = { navController.popBackStack() })
        }

        // ---------- Pantallas anteriores del proyecto (sin cambios) ----------
        composable(AppRoute.Login.route) {
            LoginScreen(
                onGoToSelectRole = {
                    navController.navigate(AppRoute.SelectRole.route)
                }
            )
        }

        composable(AppRoute.SelectRole.route) {
            SelectRoleScreen(
                onGoToRegisterSeller = {
                    navController.navigate(AppRoute.RegisterSeller.route)
                },
                onGoToRegisterCustomer = {
                    navController.navigate(AppRoute.RegisterCustomer.route)
                }
            )
        }

        composable(AppRoute.RegisterSeller.route) {
            RegisterSellerScreen(
                onBack = {
                    navController.popBackStack()
                },
                onFinishRegisterSeller = {
                    navController.navigate(AppRoute.RegisterStore.route)
                }
            )
        }

        composable(AppRoute.RegisterStore.route) {
            RegisterStoreScreen()
        }

        composable(AppRoute.RegisterCustomer.route) {
            RegisterCustomerScreen(
                onBack = {
                    navController.popBackStack()
                }
            )
        }

    }
}
