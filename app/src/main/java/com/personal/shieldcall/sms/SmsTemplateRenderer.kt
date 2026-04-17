package com.personal.shieldcall.sms

import java.text.DateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SmsTemplateRenderer @Inject constructor() {
    fun render(template: String, number: String, nowMillis: Long = System.currentTimeMillis()): String {
        val locale = Locale("pt", "BR")
        val date = Date(nowMillis)
        val dateText = DateFormat.getDateInstance(DateFormat.SHORT, locale).format(date)
        val timeText = DateFormat.getTimeInstance(DateFormat.SHORT, locale).format(date)
        return template
            .replace("{numero}", number)
            .replace("{data}", dateText)
            .replace("{hora}", timeText)
    }
}
