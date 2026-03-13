package kr.alpha93.watchunlock.handler

import android.app.KeyguardManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.os.PowerManager
import android.util.Log
import androidx.core.content.getSystemService
import kr.alpha93.watchunlock.MainApplication
import kotlin.math.round


class OffBodySensorReceiver(private val application: MainApplication) : SensorEventListener {
    var isPresence = false
        private set

    override fun onSensorChanged(event: SensorEvent) {
        check(event.sensor.type == Sensor.TYPE_LOW_LATENCY_OFFBODY_DETECT) { "Unexpected sensor type: ${event.sensor.type}" }
        isPresence = round(event.values[0]) == 1f

        if (!isPresence) {
            Log.i("OffBodySensor", "Device is off-body. Locking smartphone.")
            application.lockSmartphone()
            return
        }

        if (application.getSystemService<KeyguardManager>()!!.isDeviceLocked || !application.getSystemService<PowerManager>()!!.isInteractive) {
            Log.i("OffBodySensor", "Skipping unlock conditions not met.")
            return
        }

        Log.i("OffBodySensor", "Sending unlock request.")
        application.keepUnlocked()
    }

    override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {}
}