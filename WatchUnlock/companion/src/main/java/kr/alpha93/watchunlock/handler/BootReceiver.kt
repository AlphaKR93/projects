package kr.alpha93.watchunlock.handler

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.Sensor
import android.hardware.SensorManager
import android.util.Log
import androidx.core.content.getSystemService
import kr.alpha93.watchunlock.MainApplication


class BootReceiver : BroadcastReceiver() {
    companion object {

        @JvmStatic
        fun registerServices(context: Context) {
            Log.i("BootReceiver", "Registering services.")

            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_USER_PRESENT)
                addAction(Intent.ACTION_SCREEN_OFF)
                addAction(Intent.ACTION_POWER_CONNECTED)
            }

            context.registerReceiver(UnlockReceiver(), filter)

            val sensor = context.getSystemService<SensorManager>()!!
            val application = context.applicationContext as MainApplication
            sensor.registerListener(application.presenceReceiver, sensor.getDefaultSensor(Sensor.TYPE_LOW_LATENCY_OFFBODY_DETECT), SensorManager.SENSOR_DELAY_NORMAL)
        }

    }

    init {
        Log.i("BootReceiver", "BootReceiver initialized.")
    }

    override fun onReceive(context: Context, intent: Intent) {
        check(intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            "Unexpected intent action: ${intent.action}"
        }

        registerServices(context)
    }
}
