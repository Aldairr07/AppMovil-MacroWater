package com.example.multistoreapp1001.navigation

sealed class AppRoute (val route : String){

    // --- MacroWater ---
    data object Auth : AppRoute(route = "auth")
    data object Home : AppRoute(route = "home")
    data object Comida : AppRoute(route = "comida/{nombre}") {
        fun createRoute(nombre: String) = "comida/$nombre"
    }
    data object Alimentos : AppRoute(route = "alimentos")
    data object AlimentoForm : AppRoute(route = "alimento_form/{id}") {
        /** Sin id abre el formulario para un alimento nuevo; con id abre la edición. */
        fun createRoute(id: String? = null) = "alimento_form/${id ?: "nuevo"}"
    }
    data object Historial : AppRoute(route = "historial")
    data object Requerimientos : AppRoute(route = "requerimientos")
    data object Perfil : AppRoute(route = "perfil")

    // --- Pantallas anteriores del proyecto ---
    data object Login : AppRoute(route = "login")
    data object SelectRole : AppRoute(route = "select_role")
    data object RegisterSeller : AppRoute(route = "register_seller")
    data object RegisterCustomer : AppRoute("register_customer")

    data object RegisterStore : AppRoute(route = "register_store")

}
