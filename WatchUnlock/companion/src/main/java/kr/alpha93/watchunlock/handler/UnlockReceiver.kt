package kr.alpha93.watchunlock.handler

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.PowerManager
import android.util.Log
import androidx.core.content.getSystemService
import kr.alpha93.watchunlock.MainApplication


class UnlockReceiver : BroadcastReceiver() {
    init {
        Log.i("UnlockReceiver", "UnlockReceiver initialized.")
    }

    override fun onReceive(context: Context, intent: Intent) {
        val application = context.applicationContext as MainApplication

        if (intent.action == Intent.ACTION_POWER_CONNECTED) {
            Log.i("UnlockReceiver", "Power connected. Locking smartphone.")
            application.lockSmartphone()
            return
        } else if (intent.action == Intent.ACTION_SCREEN_OFF) {
            if (!context.getSystemService<android.app.KeyguardManager>()!!.isDeviceLocked) return

            Log.i("UnlockReceiver", "Screen turned off. Locking smartphone.")
            application.lockSmartphone()
            return
        }

        check(intent.action == Intent.ACTION_USER_PRESENT) { "Unexpected intent action: ${intent.action}" }

        val isInteractive = context.getSystemService<PowerManager>()!!.isInteractive
        if (!application.presenceReceiver.isPresence || !isInteractive) {
            Log.i("UnlockReceiver", "Skipping unlock conditions not met.")
            return
        }

        Log.i("UnlockReceiver", "Sending unlock request.")
        application.keepUnlocked()
    }
}