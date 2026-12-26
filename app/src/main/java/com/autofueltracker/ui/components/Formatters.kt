package com.autofueltracker.ui.components

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Formatters {
    private val dateFormatter = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
    private val dateTimeFormatter = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
    private val intFormatter = NumberFormat.getIntegerInstance(Locale("kk", "KZ"))

    fun formatDate(millis: Long): String = dateFormatter.format(Date(millis))

    fun formatDateTime(millis: Long): String = dateTimeFormatter.format(Date(millis))

    fun formatKm(km: Int): String = "${intFormatter.format(km)} км"

    fun formatKzt(amount: Double): String = "${intFormatter.format(amount.toLong())} ₸"

    fun formatDecimal(value: Double, decimals: Int = 1): String =
        String.format(Locale.US, "%.${decimals}f", value)
}
