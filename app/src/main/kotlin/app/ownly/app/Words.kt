package app.ownly.app

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

fun day(millis: String): String = dated(millis)?.let { DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH).format(it) }.orEmpty()

fun brief(millis: String, today: LocalDate = LocalDate.now()): String = dated(millis)?.let {
    DateTimeFormatter.ofPattern(if (it.isAfter(today.minusYears(1))) "d MMM" else "d MMM yyyy", Locale.ENGLISH).format(it)
}.orEmpty()

fun money(amount: String): String = amount.toLongOrNull()?.let { "%,d UZS".format(Locale.ENGLISH, it) }.orEmpty()

fun chapter(face: Face): String = when (face.text("status")) {
    "" -> if (face.text("edited").isEmpty()) "Kept in review" else "Edited"
    "owned" -> "Added"
    else -> face.text("status").replaceFirstChar { it.uppercase() }
}

private fun dated(millis: String): LocalDate? = millis.toLongOrNull()?.let { Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate() }
