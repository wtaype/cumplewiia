package com.cumplewii.app.core.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import java.time.LocalDate
import java.time.MonthDay
import java.time.temporal.ChronoUnit

data class Birthday(
    val id: String = "",
    val ownerUid: String = "",
    val usuario: String = "",
    val nombre: String = "",
    val dia: Int = 1,
    val mes: Int = 1,
    val anio: Int? = null,
    val telefono: String = "",
    val nota: String = "",
    val foto: String = "",
    val favorito: Boolean = false,
    val creado: Timestamp = Timestamp.now(),
    val actualizado: Timestamp = Timestamp.now(),
) {
    val fechaTexto: String get() = "${dia.toString().padStart(2, '0')}/${mes.toString().padStart(2, '0')}${anio?.let { "/$it" } ?: ""}"

    fun ageOn(date: LocalDate = LocalDate.now()): Int? =
        anio?.let { birthYear ->
            var age = date.year - birthYear
            if (nextDate(date).year == date.year && MonthDay.of(mes, dia).isAfter(MonthDay.from(date))) age--
            age.coerceAtLeast(0)
        }

    fun nextDate(from: LocalDate = LocalDate.now()): LocalDate {
        val safeDay = safeDayFor(from.year)
        var next = LocalDate.of(from.year, mes, safeDay)
        if (next.isBefore(from)) {
            next = LocalDate.of(from.year + 1, mes, safeDayFor(from.year + 1))
        }
        return next
    }

    fun daysUntil(from: LocalDate = LocalDate.now()): Long = ChronoUnit.DAYS.between(from, nextDate(from))

    fun countdownText(from: LocalDate = LocalDate.now()): String = when (val days = daysUntil(from)) {
        0L -> "Hoy"
        1L -> "Manana"
        else -> "Faltan $days dias"
    }

    private fun safeDayFor(year: Int): Int =
        if (mes == 2 && dia == 29 && !java.time.Year.isLeap(year.toLong())) 28 else dia.coerceIn(1, MonthDay.of(mes.coerceIn(1, 12), 1).month.length(java.time.Year.isLeap(year.toLong())))

    fun toFirestore() = mapOf(
        "ownerUid" to ownerUid,
        "usuario" to usuario,
        "nombre" to nombre.trim(),
        "dia" to dia,
        "mes" to mes,
        "anio" to anio,
        "telefono" to telefono.trim(),
        "nota" to nota.trim(),
        "foto" to foto.trim(),
        "favorito" to favorito,
        "creado" to creado,
        "actualizado" to Timestamp.now(),
    )

    companion object {
        fun fromFirestore(doc: DocumentSnapshot): Birthday {
            val data = doc.data.orEmpty()
            return Birthday(
                id = doc.id,
                ownerUid = data["ownerUid"] as? String ?: "",
                usuario = data["usuario"] as? String ?: "",
                nombre = data["nombre"] as? String ?: "",
                dia = (data["dia"] as? Long)?.toInt() ?: data["dia"] as? Int ?: 1,
                mes = (data["mes"] as? Long)?.toInt() ?: data["mes"] as? Int ?: 1,
                anio = (data["anio"] as? Long)?.toInt() ?: data["anio"] as? Int,
                telefono = data["telefono"] as? String ?: "",
                nota = data["nota"] as? String ?: "",
                foto = data["foto"] as? String ?: "",
                favorito = data["favorito"] as? Boolean ?: false,
                creado = data["creado"] as? Timestamp ?: Timestamp.now(),
                actualizado = data["actualizado"] as? Timestamp ?: Timestamp.now(),
            )
        }
    }
}
