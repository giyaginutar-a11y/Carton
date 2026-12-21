package com.example.ui.util

fun formatRelativeChatTime(sentAtMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
    if (sentAtMillis <= 0L) return ""

    val elapsedSeconds = (nowMillis - sentAtMillis).coerceAtLeast(0L) / 1_000L
    val elapsedMinutes = elapsedSeconds / 60L
    val elapsedHours = elapsedMinutes / 60L
    val elapsedDays = elapsedHours / 24L

    return when {
        elapsedSeconds < 60L -> "Baru saja"
        elapsedMinutes < 60L -> "$elapsedMinutes menit lalu"
        elapsedHours < 24L -> "$elapsedHours jam lalu"
        elapsedDays < 7L -> "$elapsedDays hari lalu"
        elapsedDays < 30L -> "${elapsedDays / 7L} minggu lalu"
        elapsedDays < 365L -> "${elapsedDays / 30L} bulan lalu"
        else -> "${elapsedDays / 365L} tahun lalu"
    }
}