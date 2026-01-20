package com.a.messenger.extension

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun Date.toFullDateString(): String {
    val formatter = SimpleDateFormat("dd MMM yyyy, HH:MM", Locale("id", "ID"))
    return formatter.format(this)
}

fun Date.toTimeString(): String {
    val formatter = SimpleDateFormat("HH:mm", Locale.getDefault())
    return formatter.format(this)
}