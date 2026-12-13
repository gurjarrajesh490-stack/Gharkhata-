package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri

object WhatsAppHelper {

    fun normalizeIndianWhatsAppNumber(rawPhone: String): String {
        val digits = rawPhone.filter { it.isDigit() }
        return when {
            digits.length == 10 -> "91$digits"
            digits.length == 11 && digits.startsWith("0") -> "91${digits.drop(1)}"
            digits.length >= 11 -> digits
            else -> ""
        }
    }

    /**
     * Opens WhatsApp directly to the customer's chat with a prefilled reminder message
     * when a phone number is present, or opens WhatsApp's contact picker otherwise.
     */
    fun sendWhatsAppReminder(
        context: Context,
        rawPhone: String,
        message: String
    ) {
        val normalizedPhone = normalizeIndianWhatsAppNumber(rawPhone)
        val encodedText = Uri.encode(message)

        if (normalizedPhone.isNotEmpty()) {
            val waUri = Uri.parse("https://wa.me/$normalizedPhone?text=$encodedText")
            val directIntent = Intent(Intent.ACTION_VIEW, waUri)
            val started = tryStartIntent(context, directIntent)
            if (started) return
        }

        // Try WhatsApp or WhatsApp Business direct share sheet
        for (pkg in listOf("com.whatsapp", "com.whatsapp.w4b")) {
            val waIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                setPackage(pkg)
                putExtra(Intent.EXTRA_TEXT, message)
            }
            if (tryStartIntent(context, waIntent)) return
        }

        // Final fallback: generic Android share chooser
        val fallback = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "GharKhata Udhar Reminder")
            putExtra(Intent.EXTRA_TEXT, message)
        }
        tryStartIntent(context, Intent.createChooser(fallback, "Send Udhar Reminder"))
    }

    private fun tryStartIntent(context: Context, intent: Intent): Boolean {
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }
}
