package com.cumplewii.app.feature.pages.cumples

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cumplewii.app.core.model.Birthday
import com.cumplewii.app.feature.player.CumpleWiiUiState
import com.cumplewii.app.feature.player.CumpleWiiViewModel
import com.cumplewii.app.ui.components.EmptyState
import com.cumplewii.app.ui.components.GlassCard
import com.cumplewii.app.ui.components.GoldPill
import com.cumplewii.app.ui.components.WiButton
import com.cumplewii.app.ui.components.WiField
import com.cumplewii.app.ui.components.WiHero
import com.cumplewii.app.ui.theme.WiCss
import com.cumplewii.app.ui.theme.WiText
import java.time.LocalDate
import java.time.Month
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun InicioCumple(state: CumpleWiiUiState, viewModel: CumpleWiiViewModel, onOpenCumples: () -> Unit) {
    val today = LocalDate.now()
    val upcoming = state.birthdays.take(4)
    val todayBirthdays = state.birthdays.filter { it.daysUntil(today) == 0L }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            WiHero(
                title = "Hola, ${state.profile?.nombre?.ifBlank { "fiesta" } ?: "fiesta"}",
                subtitle = "CumpleWii te ayuda a recordar, celebrar y llegar con un detalle bonito.",
                icon = Icons.Rounded.Cake,
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                MetricCard("Hoy", todayBirthdays.size.toString(), WiCss.primary, Modifier.weight(1f))
                MetricCard("Guardados", state.birthdays.size.toString(), Color(0xFF1F8A70), Modifier.weight(1f))
                MetricCard("Mes", state.birthdays.count { it.mes == today.monthValue }.toString(), Color(0xFFB23A48), Modifier.weight(1f))
            }
        }
        if (todayBirthdays.isNotEmpty()) {
            item {
                GlassCard(intensity = 0.82f) {
                    GoldPill("Cumple de hoy")
                    Spacer(Modifier.height(10.dp))
                    todayBirthdays.forEach { BirthdayRow(it, onEdit = { viewModel.saveBirthday(it) }, onDelete = {}) }
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("Proximos cumpleanos", style = WiText.h2, modifier = Modifier.weight(1f))
                WiButton("Nuevo", onClick = onOpenCumples, icon = Icons.Rounded.Add)
            }
        }
        if (upcoming.isEmpty()) {
            item {
                EmptyState(
                    message = "Aun no tienes cumpleanos guardados.",
                    icon = Icons.Rounded.Cake,
                    actionText = "Crear primero",
                    onAction = onOpenCumples,
                )
            }
        } else {
            items(upcoming, key = { it.id.ifBlank { it.nombre + it.fechaTexto } }) { birthday ->
                BirthdayCard(birthday, onEdit = onOpenCumples, onDelete = {})
            }
        }
    }
}

@Composable
fun CumplesPage(state: CumpleWiiUiState, viewModel: CumpleWiiViewModel) {
    var query by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<Birthday?>(null) }
    val filtered = state.birthdays.filter { it.nombre.contains(query, ignoreCase = true) || it.nota.contains(query, ignoreCase = true) }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                WiHero("Cumples", "Crea, edita y ordena tus personas importantes.", Icons.Rounded.Event)
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    WiField(
                        value = query,
                        onValueChange = { query = it },
                        label = "Buscar cumple",
                        leadingIcon = Icons.Rounded.Search,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = { editing = Birthday() },
                        modifier = Modifier.size(52.dp).clip(CircleShape).background(WiCss.gold),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Agregar", tint = WiCss.black)
                    }
                }
            }
            if (filtered.isEmpty()) {
                item {
                    EmptyState(
                        message = if (query.isBlank()) "Crea tu primer cumpleanos." else "No encontramos resultados.",
                        icon = Icons.Rounded.Person,
                        actionText = "Agregar cumple",
                        onAction = { editing = Birthday() },
                    )
                }
            } else {
                items(filtered, key = { it.id.ifBlank { it.nombre + it.fechaTexto } }) { birthday ->
                    BirthdayCard(
                        birthday = birthday,
                        onEdit = { editing = birthday },
                        onDelete = { viewModel.deleteBirthday(birthday) },
                    )
                }
            }
        }
    }

    if (editing != null) {
        BirthdayDialog(
            birthday = editing ?: Birthday(),
            onDismiss = { editing = null },
            onSave = {
                viewModel.saveBirthday(it)
                editing = null
            },
        )
    }
}

@Composable
fun MesesPage(state: CumpleWiiUiState) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            WiHero("Meses", "Vista anual con senales de cada fecha especial.", Icons.Rounded.CalendarMonth)
        }
        items((1..12).toList()) { month ->
            MonthCard(month, state.birthdays.filter { it.mes == month }.sortedBy { it.dia })
        }
    }
}

@Composable
private fun MetricCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    GlassCard(modifier, intensity = 0.58f) {
        Text(value, style = WiText.h1.copy(color = color))
        Text(label, style = WiText.small)
    }
}

@Composable
private fun BirthdayCard(birthday: Birthday, onEdit: () -> Unit, onDelete: () -> Unit) {
    GlassCard(intensity = 0.62f) {
        BirthdayRow(birthday = birthday, onEdit = onEdit, onDelete = onDelete)
    }
}

@Composable
private fun BirthdayRow(birthday: Birthday, onEdit: () -> Unit, onDelete: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier = Modifier.size(52.dp).clip(RoundedCornerShape(18.dp)).background(WiCss.gold.copy(alpha = 0.28f)),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(birthday.dia.toString().padStart(2, '0'), style = WiText.h3)
                Text(Month.of(birthday.mes).getDisplayName(TextStyle.SHORT, Locale("es")).uppercase(), style = WiText.tiny)
            }
        }
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(birthday.nombre.ifBlank { "Sin nombre" }, style = WiText.h3, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                if (birthday.favorito) Icon(Icons.Rounded.Favorite, contentDescription = null, tint = Color(0xFFFF5C69), modifier = Modifier.size(16.dp))
            }
            Text("${birthday.countdownText()} - ${birthday.fechaTexto}", style = WiText.small)
            if (birthday.nota.isNotBlank()) Text(birthday.nota, style = WiText.tiny, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        IconButton(onClick = onEdit) { Icon(Icons.Rounded.Edit, contentDescription = "Editar") }
        if (birthday.id.isNotBlank()) {
            IconButton(onClick = onDelete) { Icon(Icons.Rounded.Delete, contentDescription = "Borrar", tint = WiCss.error) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MonthCard(month: Int, birthdays: List<Birthday>) {
    GlassCard(intensity = 0.55f) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Text(Month.of(month).getDisplayName(TextStyle.FULL, Locale("es")).replaceFirstChar { it.uppercase() }, style = WiText.h3, modifier = Modifier.weight(1f))
            AssistChip(onClick = {}, label = { Text("${birthdays.size}") }, leadingIcon = { Icon(Icons.Rounded.Today, contentDescription = null, modifier = Modifier.size(16.dp)) })
        }
        Spacer(Modifier.height(10.dp))
        if (birthdays.isEmpty()) {
            Text("Sin cumpleanos guardados.", style = WiText.small)
        } else {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                birthdays.forEach { birthday ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(WiCss.white.copy(alpha = 0.56f))
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                    ) {
                        Text("${birthday.dia} - ${birthday.nombre}", style = WiText.small.copy(fontWeight = FontWeight.SemiBold))
                    }
                }
            }
        }
    }
}

@Composable
private fun BirthdayDialog(birthday: Birthday, onDismiss: () -> Unit, onSave: (Birthday) -> Unit) {
    var nombre by remember(birthday.id) { mutableStateOf(birthday.nombre) }
    var dia by remember(birthday.id) { mutableStateOf(birthday.dia.toString()) }
    var mes by remember(birthday.id) { mutableStateOf(birthday.mes.toString()) }
    var anio by remember(birthday.id) { mutableStateOf(birthday.anio?.toString().orEmpty()) }
    var telefono by remember(birthday.id) { mutableStateOf(birthday.telefono) }
    var nota by remember(birthday.id) { mutableStateOf(birthday.nota) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val cleanDay = dia.toIntOrNull()
                    val cleanMonth = mes.toIntOrNull()
                    if (nombre.isBlank() || cleanDay == null || cleanMonth == null || cleanDay !in 1..31 || cleanMonth !in 1..12) {
                        error = "Completa nombre, dia y mes validos"
                        return@TextButton
                    }
                    onSave(
                        birthday.copy(
                            nombre = nombre,
                            dia = cleanDay,
                            mes = cleanMonth,
                            anio = anio.toIntOrNull(),
                            telefono = telefono,
                            nota = nota,
                        )
                    )
                },
            ) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
        title = { Text(if (birthday.id.isBlank()) "Nuevo cumple" else "Editar cumple") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                WiField(nombre, { nombre = it }, "Nombre", leadingIcon = Icons.Rounded.Person)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WiField(dia, { dia = it.filter(Char::isDigit).take(2) }, "Dia", modifier = Modifier.weight(1f))
                    WiField(mes, { mes = it.filter(Char::isDigit).take(2) }, "Mes", modifier = Modifier.weight(1f))
                    WiField(anio, { anio = it.filter(Char::isDigit).take(4) }, "Ano", modifier = Modifier.weight(1f))
                }
                WiField(telefono, { telefono = it }, "Telefono opcional")
                WiField(nota, { nota = it }, "Nota bonita", singleLine = false, minLines = 2)
                error?.let { Text(it, style = WiText.small.copy(color = WiCss.error)) }
            }
        },
        shape = RoundedCornerShape(26.dp),
    )
}
