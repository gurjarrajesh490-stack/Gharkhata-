package com.example.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

object PaymentNotificationHelper {
    const val CHANNEL_ID = "gharkhata_payment_updates"
    const val EXTRA_OPEN_PLAN_ITEM_ID = "extra_open_plan_item_id"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Payment Update Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Reminds you to update the final ₹ price when a planned household item is bought."
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            manager?.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showPaymentUpdateNotification(
        context: Context,
        planItemId: Long,
        itemTitle: String,
        currentAmountPaise: Long
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannel(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_PLAN_ITEM_ID, planItemId)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            planItemId.toInt(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val priceHint = if (currentAmountPaise > 0L) {
            "Abhi ${IndianFormatUtils.formatInr(currentAmountPaise)} (estimate) juda hai — sahi ₹ price update karein."
        } else {
            "Kharcha me jud gaya hai — kitne ₹ ka aaya, tap karke update karein."
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_payment_reminder)
            .setContentTitle("Payment Update: $itemTitle")
            .setContentText(priceHint)
            .setStyle(NotificationCompat.BigTextStyle().bigText(priceHint))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        return runCatching {
            NotificationManagerCompat.from(context).notify(
                (20_000L + (planItemId % 10_000L)).toInt(),
                notification
            )
            true
        }.getOrDefault(false)
    }

    fun cancelPaymentNotification(context: Context, planItemId: Long) {
        runCatching {
            NotificationManagerCompat.from(context).cancel((20_000L + (planItemId % 10_000L)).toInt())
        }
    }
}
