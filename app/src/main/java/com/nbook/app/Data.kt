package com.nbook.app

import android.content.Context
import android.net.Uri
import android.provider.CallLog
import android.provider.ContactsContract.PhoneLookup
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class Call(val number: String, val date: Long) {
    fun time(): String = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US).format(Date(date))
}

// آخر 9 أرقام، ليتطابق 09... مع +2499...
fun key(number: String) = number.filter { it.isDigit() }.takeLast(9)

fun book(c: Context) = c.getSharedPreferences("book", Context.MODE_PRIVATE)

fun readLog(c: Context): List<Call> {
    val list = mutableListOf<Call>()
    c.contentResolver.query(CallLog.Calls.CONTENT_URI,
        arrayOf(CallLog.Calls.NUMBER, CallLog.Calls.DATE),
        null, null, "${CallLog.Calls.DATE} DESC")?.use {
        while (it.moveToNext()) list.add(Call(it.getString(0) ?: "", it.getLong(1)))
    }
    return list
}

fun nameOf(c: Context, number: String): String {
    book(c).getString(key(number), null)?.let { return it }
    if (number.isNotEmpty()) {
        val uri = Uri.withAppendedPath(PhoneLookup.CONTENT_FILTER_URI, Uri.encode(number))
        c.contentResolver.query(uri, arrayOf(PhoneLookup.DISPLAY_NAME), null, null, null)
            ?.use { if (it.moveToFirst()) return it.getString(0) ?: "غير معروف" }
    }
    return "غير معروف"
}
