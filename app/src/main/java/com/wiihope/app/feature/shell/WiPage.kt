package com.cumplewii.app.feature.shell

enum class WiPage(val label: String, val navIndex: Int? = null) {
    Oracion("Inicio", 0),
    Biblia("Cumples", 1),
    Citas("Meses", 2),
    Blog("Blog", 3),
    Ajustes("Ajustes", 4),
    Dashboard("Dashboard"),
    Musica("Musica"),
    Descubre("Descubre"),
    OraPorMi("Ora por mi"),
    ChatWil("ChatWil"),
    Acerca("Acerca"),
    Terminos("Terminos"),
    Privacidad("Privacidad"),
    Feedback("Feedback"),
    Contacto("Contacto"),
    Mensajes("Mensajes"),
    Notificaciones("Notificaciones"),
    Racha("Racha"),
    Notas("Notas"),
    Planificar("Planificar"),
    NuevoPost("Nuevo Post"),
    Admin("Admin"),
    Usuarios("Usuarios"),
    Gestor("Gestor");

    val isMain: Boolean get() = navIndex != null

    companion object {
        val mainPages = listOf(Oracion, Biblia, Citas, Musica, Blog)

        fun fromLaunchScreen(value: String?): WiPage? = when (value) {
            "home" -> Oracion
            "inicio" -> Oracion
            "cumples" -> Biblia
            "meses" -> Citas
            "music", "player" -> Musica
            "settings" -> Ajustes
            "blog" -> Blog
            "messages" -> Mensajes
            "notifications" -> Notificaciones
            "dashboard" -> Dashboard
            else -> null
        }
    }
}
