package com.cumplewii.app.feature.shell

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.cumplewii.app.core.audio.PlaybackState
import com.cumplewii.app.core.streak.StreakState
import com.cumplewii.app.feature.admin.Admin
import com.cumplewii.app.feature.admin.Usuarios
import com.cumplewii.app.feature.gestor.Gestor
import com.cumplewii.app.feature.pages.ajustes.Ajustes
import com.cumplewii.app.feature.pages.cumples.CumplesPage
import com.cumplewii.app.feature.pages.cumples.InicioCumple
import com.cumplewii.app.feature.pages.cumples.MesesPage
import com.cumplewii.app.feature.pages.musica.Musica
import com.cumplewii.app.feature.player.CumpleWiiUiState
import com.cumplewii.app.feature.player.CumpleWiiViewModel
import com.cumplewii.app.feature.smiles.Mensajes
import com.cumplewii.app.feature.smiles.Notas
import com.cumplewii.app.feature.smiles.Notificaciones
import com.cumplewii.app.feature.smiles.NuevoPost
import com.cumplewii.app.feature.smiles.Planificar
import com.cumplewii.app.feature.smiles.Racha
import com.cumplewii.app.feature.web.Acerca
import com.cumplewii.app.feature.web.Blog
import com.cumplewii.app.feature.web.ChatWil
import com.cumplewii.app.feature.web.Contacto
import com.cumplewii.app.feature.web.Dashboard
import com.cumplewii.app.feature.web.Descubre
import com.cumplewii.app.feature.web.Feedback
import com.cumplewii.app.feature.web.OraPorMi
import com.cumplewii.app.feature.web.Privacidad
import com.cumplewii.app.feature.web.Terminos
import com.cumplewii.app.ui.components.Showi

@Composable
internal fun WiMain(
    page: WiPage,
    state: CumpleWiiUiState,
    playback: PlaybackState,
    viewModel: CumpleWiiViewModel,
    blogBackSignal: Int = 0,
    onBlogPostOpenChange: (Boolean) -> Unit = {},
    ajustesBackSignal: Int = 0,
    onAjustesSubPageOpenChange: (Boolean) -> Unit = {},
    streak: StreakState = StreakState(),
    onNavigate: (WiPage) -> Unit = {},
) {
    Showi(target = page, modifier = Modifier.fillMaxSize()) { current ->
        when (current) {
            WiPage.Oracion -> InicioCumple(state, viewModel) { onNavigate(WiPage.Biblia) }
            WiPage.Biblia -> CumplesPage(state, viewModel)
            WiPage.Citas -> MesesPage(state)
            WiPage.Musica -> Musica(
                tracks = state.music,
                likes = state.musicLikes,
                loading = state.musicLoading,
                playback = playback,
                onRefresh = viewModel::refreshMusic,
                onPlay = viewModel::play,
                onToggle = viewModel::togglePlayback,
                onPrevious = viewModel::previous,
                onNext = viewModel::next,
                onLoop = viewModel::toggleLoopOne,
                onToggleLike = viewModel::toggleMusicLike,
            )
            WiPage.Ajustes -> Ajustes(
                state = state,
                viewModel = viewModel,
                backSignal = ajustesBackSignal,
                onSubPageOpenChange = onAjustesSubPageOpenChange,
            )
            WiPage.Dashboard -> Dashboard(state.profile, state.publicQuotes, onNavigate)
            WiPage.Descubre -> Descubre(onNavigate)
            WiPage.Blog -> Blog(backSignal = blogBackSignal, onPostOpenChange = onBlogPostOpenChange)
            WiPage.OraPorMi -> OraPorMi()
            WiPage.ChatWil -> ChatWil()
            WiPage.Acerca -> Acerca(onNavigate)
            WiPage.Terminos -> Terminos(onNavigate)
            WiPage.Privacidad -> Privacidad(onNavigate)
            WiPage.Feedback -> Feedback()
            WiPage.Contacto -> Contacto()
            WiPage.Mensajes -> Mensajes(onNavigate)
            WiPage.Notificaciones -> Notificaciones(onNavigate)
            WiPage.Racha -> Racha(streak)
            WiPage.Notas -> Notas()
            WiPage.Planificar -> Planificar()
            WiPage.NuevoPost -> NuevoPost()
            WiPage.Admin -> Admin()
            WiPage.Usuarios -> Usuarios()
            WiPage.Gestor -> Gestor()
        }
    }
}
