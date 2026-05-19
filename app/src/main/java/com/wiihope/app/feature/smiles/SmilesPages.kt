package com.cumplewii.app.feature.smiles

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.StickyNote2
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cumplewii.app.core.notifications.LocalMessage
import com.cumplewii.app.core.notifications.LocalMessageStore
import com.cumplewii.app.core.notifications.NotificationPrefs
import com.cumplewii.app.core.streak.StreakState
import com.cumplewii.app.feature.shell.WiPage
import com.google.firebase.messaging.FirebaseMessaging
import com.cumplewii.app.ui.components.GlassCard
import com.cumplewii.app.ui.components.WiButton
import com.cumplewii.app.ui.components.WiField
import com.cumplewii.app.ui.components.WiHero
import com.cumplewii.app.ui.components.WiInfoCard
import com.cumplewii.app.ui.theme.WiCss
import com.cumplewii.app.ui.theme.WiText
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject

private const val PREFS = "CumpleWii_local_notes"
private const val KEY_NOTES = "notes"
private const val KEY_DOCS = "docs"

private data class LocalItem(val id: String, val title: String, val body: String)

@Composable
internal fun Racha(state: StreakState) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { WiHero("Racha", "Un fueguito de amor para volver cada dia.", Icons.Rounded.LocalFireDepartment) }
        item {
            GlassCard(Modifier.fillMaxWidth(), intensity = 0.78f) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Box(
                        Modifier
                            .size(96.dp)
                            .background(if (state.activeToday) WiCss.gold.copy(alpha = 0.26f) else WiCss.grayLight.copy(alpha = 0.22f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = if (state.activeToday) WiCss.warning else WiCss.gray,
                            modifier = Modifier.size(54.dp),
                        )
                    }
                    Text("${state.current}", style = WiText.display.copy(color = WiCss.primary), modifier = Modifier.padding(top = 12.dp))
                    Text("dias caminando con fe", style = WiText.h3)
                    Text(
                        "No es competencia. Es una pequena forma de volver a ti y a Dios.",
                        style = WiText.body,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                StreakMiniCard("Mejor racha", "${state.best}", Modifier.weight(1f))
                StreakMiniCard("Gracias libres", "${state.graceLeft}/3", Modifier.weight(1f))
            }
        }
        item {
            WiInfoCard(
                "Regla amable",
                "Suma una vez por dia al abrir CumpleWii. Si faltas un dia, usamos una gracia mensual automaticamente. Tienes 3 gracias cada mes.",
                Icons.Rounded.Favorite,
            )
        }
    }
}

@Composable
private fun StreakMiniCard(title: String, value: String, modifier: Modifier = Modifier) {
    GlassCard(modifier, intensity = 0.52f) {
        Text(value, style = WiText.h2.copy(color = WiCss.primary))
        Text(title, style = WiText.small, modifier = Modifier.padding(top = 4.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MessageCard(message: LocalMessage, onOpen: () -> Unit, onDelete: () -> Unit, swipeToDelete: Boolean = false) {
    val meta = messageMeta(message.type)
    val card: @Composable () -> Unit = {
        GlassCard(Modifier.fillMaxWidth(), intensity = if (message.read) 0.46f else 0.62f, onClick = onOpen) {
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                Modifier
                    .size(42.dp)
                    .background(meta.color.copy(alpha = 0.14f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(meta.icon, null, tint = meta.color, modifier = Modifier.size(20.dp))
            }
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(message.title.ifBlank { meta.label }, style = WiText.h3, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (!message.read) {
                        Text("Nuevo", style = WiText.tiny.copy(color = WiCss.primary, fontWeight = FontWeight.Bold))
                    }
                }
                Text(message.body, style = WiText.body, modifier = Modifier.padding(top = 6.dp), maxLines = 3, overflow = TextOverflow.Ellipsis)
                Text("${meta.label} - ${formatLocalAge(message.createdAt)}", style = WiText.tiny, modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
    }
    if (!swipeToDelete) {
        card()
        return
    }

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onDelete()
                true
            } else {
                false
            }
        },
    )
    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        backgroundContent = {
            if (dismissState.targetValue == SwipeToDismissBoxValue.EndToStart ||
                dismissState.currentValue == SwipeToDismissBoxValue.EndToStart
            ) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(WiCss.error.copy(alpha = 0.13f), WiCss.glassShape()),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    Row(
                        modifier = Modifier.padding(end = 22.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text("Eliminar", style = WiText.small.copy(color = WiCss.error, fontWeight = FontWeight.Black))
                        Icon(Icons.Rounded.Delete, "Eliminar", tint = WiCss.error, modifier = Modifier.size(20.dp))
                    }
                }
            }
        },
        content = { card() },
    )
}

@Composable
private fun PreferenceRow(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = WiText.h3)
            Text(subtitle, style = WiText.tiny, modifier = Modifier.padding(top = 3.dp))
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
internal fun Mensajes(onNavigate: (WiPage) -> Unit = {}) {
    val context = LocalContext.current
    var messages by remember { mutableStateOf(LocalMessageStore.loadMessages(context)) }

    fun refresh() {
        messages = LocalMessageStore.loadMessages(context)
    }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { WiHero("Mensajes", "Bandeja espiritual guardada en este celular.", Icons.Rounded.Mail) }
        item {
            WiInfoCard(
                "Sin gasto extra",
                "Aqui llegan avisos, reflexiones y novedades guardadas localmente. No usamos una bandeja remota ni lecturas constantes.",
                Icons.Rounded.AutoAwesome,
            )
        }
        if (messages.isEmpty()) {
            item {
                WiInfoCard(
                    "Tu bandeja esta tranquila",
                    "Cuando llegue una novedad de CumpleWii o un mensaje de esperanza, lo veras aqui incluso sin abrir Firebase otra vez.",
                    Icons.Rounded.Favorite,
                )
            }
        } else {
            items(messages, key = { it.id }) { message ->
                MessageCard(
                    message = message,
                    onOpen = {
                        LocalMessageStore.markRead(context, message.id)
                        refresh()
                        screenToPage(message.screen)?.let(onNavigate)
                    },
                    onDelete = {
                        val next = messages.filterNot { it.id == message.id }
                        saveLocalMessages(context, next)
                        messages = next
                    },
                )
            }
        }
    }
}

@Composable
internal fun Notificaciones(onNavigate: (WiPage) -> Unit = {}) {
    val context = LocalContext.current
    var messages by remember { mutableStateOf(LocalMessageStore.loadMessages(context)) }
    var undoMessage by remember { mutableStateOf<LocalMessage?>(null) }

    LaunchedEffect(undoMessage?.id) {
        if (undoMessage != null) {
            delay(5_000)
            undoMessage = null
        }
    }

    fun deleteWithUndo(message: LocalMessage) {
        val next = messages.filterNot { it.id == message.id }
        saveLocalMessages(context, next)
        messages = next
        undoMessage = message
    }

    fun undoDelete() {
        val message = undoMessage ?: return
        val next = (listOf(message) + messages.filterNot { it.id == message.id }).sortedByDescending { it.createdAt }
        saveLocalMessages(context, next)
        messages = next
        undoMessage = null
    }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { WiHero("Notificacion", "Mensajes positivos de CumpleWii (${messages.size})", Icons.Rounded.Notifications) }
        if (messages.isEmpty()) {
            item {
                WiInfoCard(
                    "Sin notificaciones todavia",
                    "Cuando llegue un mensaje de CumpleWii, lo veras aqui como una lista local.",
                    Icons.Rounded.Favorite,
                )
            }
        } else {
            undoMessage?.let { removed ->
                item("undo-${removed.id}") {
                    GlassCard(Modifier.fillMaxWidth(), intensity = 0.56f) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Icon(Icons.Rounded.Delete, null, tint = WiCss.error, modifier = Modifier.size(20.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Mensaje eliminado", style = WiText.h3)
                                Text("Tienes 5 segundos para recuperarlo.", style = WiText.tiny, modifier = Modifier.padding(top = 3.dp))
                            }
                            Text(
                                "Deshacer",
                                style = WiText.small.copy(color = WiCss.primary, fontWeight = FontWeight.Black),
                                modifier = Modifier.clickable(onClick = ::undoDelete),
                            )
                        }
                    }
                }
            }
            item {
                Text("Mensajes Recientes", style = WiText.h3, modifier = Modifier.padding(top = 4.dp))
            }
            items(messages, key = { it.id }) { message ->
                MessageCard(
                    message = message,
                    onOpen = {
                        LocalMessageStore.markRead(context, message.id)
                        messages = LocalMessageStore.loadMessages(context)
                        screenToPage(message.screen)?.takeIf { it != WiPage.Notificaciones }?.let(onNavigate)
                    },
                    onDelete = { deleteWithUndo(message) },
                    swipeToDelete = true,
                )
            }
        }
    }
}

@Composable
internal fun PreferenciasNotificaciones() {
    val context = LocalContext.current
    var prefs by remember { mutableStateOf(LocalMessageStore.loadPrefs(context)) }

    fun update(next: NotificationPrefs) {
        prefs = next
        LocalMessageStore.savePrefs(context, next)
        applyTopicPrefs(next)
    }

    LaunchedEffect(Unit) {
        applyTopicPrefs(prefs)
    }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { WiHero("Notificaciones", "Controla que avisos quieres recibir.", Icons.Rounded.Notifications) }
        item {
            GlassCard(Modifier.fillMaxWidth(), intensity = 0.58f) {
                Text("Guardado en este celular", style = WiText.h3)
                Text(
                    "Tus preferencias viven localmente. FCM solo empuja novedades cuando haga falta.",
                    style = WiText.body,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
        }
        item {
            GlassCard(Modifier.fillMaxWidth(), intensity = 0.58f) {
                Column {
                    PreferenceRow("Recordatorios", "Preparado para oracion y lectura diaria", prefs.reminders) {
                        update(prefs.copy(reminders = it))
                    }
                    HorizontalDivider(color = WiCss.goldSoft.copy(alpha = 0.22f))
                    PreferenceRow("Avisos de blog", "Nuevas reflexiones y articulos", prefs.blog) {
                        update(prefs.copy(blog = it))
                    }
                    HorizontalDivider(color = WiCss.goldSoft.copy(alpha = 0.22f))
                    PreferenceRow("Mensajes de esperanza", "Frases y pequenas luces para el dia", prefs.hope) {
                        update(prefs.copy(hope = it))
                    }
                }
            }
        }
    }
}

@Composable
internal fun Notas() {
    val context = LocalContext.current
    var notes by remember { mutableStateOf(loadItems(context, KEY_NOTES)) }
    var text by remember { mutableStateOf("") }

    fun persist(next: List<LocalItem>) {
        notes = next
        saveItems(context, KEY_NOTES, next)
    }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { WiHero("Notas", "Tarjetas pequenas guardadas solo en este celular.", Icons.Rounded.StickyNote2) }
        item {
            GlassCard(Modifier.fillMaxWidth(), intensity = 0.58f) {
                WiField(text, { text = it }, "Nueva nota", singleLine = false, minLines = 2)
                WiButton(
                    "Guardar nota",
                    onClick = {
                        val clean = text.trim()
                        if (clean.isNotBlank()) {
                            persist(listOf(LocalItem(System.currentTimeMillis().toString(), "Nota", clean)) + notes)
                            text = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    icon = Icons.Rounded.Add,
                )
            }
        }
        if (notes.isEmpty()) {
            item { WiInfoCard("Sin notas todavia", "Escribe ideas, frases o recordatorios rapidos. Se guardan localmente.") }
        }
        items(notes, key = { it.id }) { note ->
            GlassCard(Modifier.fillMaxWidth(), intensity = 0.50f) {
                Row(verticalAlignment = Alignment.Top) {
                    Text(note.body, style = WiText.body, modifier = Modifier.weight(1f))
                    IconButton(onClick = { persist(notes.filterNot { it.id == note.id }) }) {
                        Icon(Icons.Rounded.Delete, "Eliminar", tint = WiCss.error)
                    }
                }
            }
        }
    }
}

@Composable
internal fun Planificar() {
    val context = LocalContext.current
    var docs by remember { mutableStateOf(loadItems(context, KEY_DOCS)) }
    var editor by remember { mutableStateOf<LocalItem?>(null) }

    fun persist(next: List<LocalItem>) {
        docs = next
        saveItems(context, KEY_DOCS, next)
    }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { WiHero("Planificar", "Documentos locales tipo borrador.", Icons.Rounded.RocketLaunch) }
        item {
            WiButton(
                "Nuevo documento",
                onClick = { editor = LocalItem("", "", "") },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                icon = Icons.Rounded.Add,
            )
        }
        if (docs.isEmpty()) {
            item { WiInfoCard("Sin documentos", "Crea planes, borradores, ideas de blog o devocionales. Se guardan solo en este celular.") }
        }
        items(docs, key = { it.id }) { doc ->
            GlassCard(Modifier.fillMaxWidth(), intensity = 0.52f, onClick = { editor = doc }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(doc.title.ifBlank { "Sin titulo" }, style = WiText.h3, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(doc.body, style = WiText.small, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    IconButton(onClick = { persist(docs.filterNot { it.id == doc.id }) }) {
                        Icon(Icons.Rounded.Delete, "Eliminar", tint = WiCss.error)
                    }
                }
            }
        }
    }

    editor?.let { current ->
        PlanEditor(
            item = current,
            onDismiss = { editor = null },
            onSave = { saved ->
                val id = saved.id.ifBlank { System.currentTimeMillis().toString() }
                val next = listOf(saved.copy(id = id)) + docs.filterNot { it.id == id }
                persist(next)
                editor = null
            },
        )
    }
}

@Composable
private fun PlanEditor(item: LocalItem, onDismiss: () -> Unit, onSave: (LocalItem) -> Unit) {
    var title by remember(item.id) { mutableStateOf(item.title) }
    var body by remember(item.id) { mutableStateOf(item.body) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (item.id.isBlank()) "Nuevo documento" else "Editar documento", style = WiText.h3) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                WiField(title, { title = it }, "Titulo")
                WiField(body, { body = it }, "Contenido", singleLine = false, minLines = 7)
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(item.copy(title = title.trim(), body = body.trim())) }) {
                Icon(Icons.Rounded.Save, null)
                Spacer(Modifier.height(0.dp))
                Text("Guardar")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

@Composable
internal fun NuevoPost() = SmilePage("Nuevo Post", "Crear reflexiones y contenido para el blog.", Icons.Rounded.Add, "Reservado para editor nativo con titulo, categoria, portada y contenido.")

@Composable
private fun SmilePage(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, body: String) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { WiHero(title, subtitle, icon) }
        item { WiInfoCard("Proximo modulo", body) }
    }
}

private fun loadItems(context: Context, key: String): List<LocalItem> {
    val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(key, "[]").orEmpty()
    return runCatching {
        val arr = JSONArray(raw)
        List(arr.length()) { index ->
            val obj = arr.getJSONObject(index)
            LocalItem(
                id = obj.optString("id"),
                title = obj.optString("title"),
                body = obj.optString("body"),
            )
        }
    }.getOrDefault(emptyList())
}

private fun saveItems(context: Context, key: String, items: List<LocalItem>) {
    val arr = JSONArray()
    items.forEach {
        arr.put(JSONObject().put("id", it.id).put("title", it.title).put("body", it.body))
    }
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .edit()
        .putString(key, arr.toString())
        .apply()
}

private data class MessageMeta(val label: String, val icon: ImageVector, val color: Color)

private fun messageMeta(type: String): MessageMeta = when (type.lowercase()) {
    "blog" -> MessageMeta("Blog", Icons.Rounded.Newspaper, WiCss.info)
    "bible", "biblia" -> MessageMeta("Biblia", Icons.Rounded.Book, WiCss.primary)
    "quotes", "citas" -> MessageMeta("Citas", Icons.Rounded.Favorite, WiCss.secondary)
    "system", "sistema" -> MessageMeta("Sistema", Icons.Rounded.Settings, WiCss.gray)
    else -> MessageMeta("Esperanza", Icons.Rounded.AutoAwesome, WiCss.warning)
}

private fun screenToPage(screen: String): WiPage? = when (screen.lowercase()) {
    "home", "prayer", "oracion" -> WiPage.Oracion
    "bible", "biblia" -> WiPage.Biblia
    "quotes", "citas" -> WiPage.Citas
    "music", "player", "musica" -> WiPage.Musica
    "settings", "ajustes" -> WiPage.Ajustes
    "blog" -> WiPage.Blog
    "messages", "mensajes" -> WiPage.Notificaciones
    "notifications", "notificaciones" -> WiPage.Notificaciones
    "dashboard" -> WiPage.Dashboard
    else -> null
}

private fun formatLocalAge(createdAt: Long): String {
    val diff = ((System.currentTimeMillis() - createdAt) / 1000).coerceAtLeast(0)
    return when {
        diff < 60 -> "Ahora"
        diff < 3600 -> "Hace ${diff / 60} min"
        diff < 86400 -> "Hace ${diff / 3600} h"
        else -> "Hace ${diff / 86400} dias"
    }
}

private fun saveLocalMessages(context: Context, messages: List<LocalMessage>) {
    LocalMessageStore.clear(context)
    messages.asReversed().forEach { LocalMessageStore.saveMessage(context, it) }
}

private fun applyTopicPrefs(prefs: NotificationPrefs) {
    val messaging = FirebaseMessaging.getInstance()
    messaging.subscribeToTopic("CumpleWii_all")
    if (prefs.blog) messaging.subscribeToTopic("CumpleWii_blog") else messaging.unsubscribeFromTopic("CumpleWii_blog")
    if (prefs.hope) {
        messaging.subscribeToTopic("CumpleWii_paz")
        messaging.subscribeToTopic("CumpleWii_esperanza")
    } else {
        messaging.unsubscribeFromTopic("CumpleWii_paz")
        messaging.unsubscribeFromTopic("CumpleWii_esperanza")
    }
    if (prefs.reminders) {
        messaging.subscribeToTopic("CumpleWii_biblia")
        messaging.subscribeToTopic("CumpleWii_felicitaciones")
    } else {
        messaging.unsubscribeFromTopic("CumpleWii_biblia")
        messaging.unsubscribeFromTopic("CumpleWii_felicitaciones")
    }
}
