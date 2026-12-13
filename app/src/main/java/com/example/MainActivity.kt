package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.ui.GharKhataApp
import com.example.util.PaymentNotificationHelper

class MainActivity : ComponentActivity() {
    private var openPlanItemId by mutableStateOf<Long?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        PaymentNotificationHelper.ensureChannel(this)
        handleNotificationIntent(intent)
        setContent {
            GharKhataApp(
                openPlanItemIdFromNotification = openPlanItemId,
                onConsumedNotificationPlanId = { openPlanItemId = null }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotificationIntent(intent)
    }

    private fun handleNotificationIntent(intent: Intent?) {
        val planId = intent?.getLongExtra(PaymentNotificationHelper.EXTRA_OPEN_PLAN_ITEM_ID, -1L) ?: -1L
        if (planId > 0L) {
            openPlanItemId = planId
            intent?.removeExtra(PaymentNotificationHelper.EXTRA_OPEN_PLAN_ITEM_ID)
        }
    }
}
