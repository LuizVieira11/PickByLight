package com.uniso.wms.pickbylight.ui.navigation

sealed class Screen(val route: String) {
    object Dashboard : Screen("dashboard")
    object Recebimento : Screen("recebimento")
    object Separacao : Screen("separacao")
    object Enderecos : Screen("enderecos")
    object Catalogo : Screen("catalogo")
    object Historico : Screen("historico")
    object Ajustes : Screen("ajustes")
    object EspList : Screen("esps")
    object EspDetail : Screen("esps/{espId}") {
        const val ARG_ESP_ID = "espId"
        fun createRoute(espId: String): String = "esps/$espId"
    }
}

