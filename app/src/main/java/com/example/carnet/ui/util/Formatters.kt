package com.example.carnet.ui.util

import com.example.carnet.data.TransactionType
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private const val NBSP = '\u00A0' // espace insécable : "12 500 Ar" ne se coupe jamais en deux lignes

/** 12500 -> "12 500 Ar" */
fun formatAmount(amount: Long): String {
    val symbols = DecimalFormatSymbols(Locale.FRANCE).apply { groupingSeparator = NBSP }
    return DecimalFormat("#,##0", symbols).format(amount) + NBSP + "Ar"
}

/** Entrée -> "+ 50 000 Ar", Dépense -> "− 2 500 Ar" */
fun formatSignedAmount(type: TransactionType, amount: Long): String {
    val sign = if (type == TransactionType.ENTREE) "+" else "\u2212"
    return "$sign$NBSP${formatAmount(amount)}"
}

/** Timestamp -> "Aujourd'hui · 12:10", "Hier · 18:30" ou "22 nov. · 16:00" */
fun formatDate(timestamp: Long, now: Long = System.currentTimeMillis()): String {
    val time = SimpleDateFormat("HH:mm", Locale.FRANCE).format(Date(timestamp))
    val daysAgo = Math.round((startOfDay(now) - startOfDay(timestamp)) / 86_400_000.0)
    val day = when (daysAgo) {
        0L -> "Aujourd'hui"
        1L -> "Hier"
        else -> SimpleDateFormat("d MMM", Locale.FRANCE).format(Date(timestamp))
    }
    return "$day · $time"
}

private fun startOfDay(timestamp: Long): Long =
    Calendar.getInstance().apply {
        timeInMillis = timestamp
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis