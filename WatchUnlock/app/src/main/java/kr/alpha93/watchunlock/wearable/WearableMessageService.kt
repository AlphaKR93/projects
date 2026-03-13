package kr.alpha93.watchunlock.wearable

import android.provider.Settings
import android.util.Log
import com.google.android.gms.wearable.CapabilityInfo
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.WearableListenerService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kr.alpha93.watchunlock.MainApplication


class WearableMessageService : WearableListenerService() {

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    override fun onCapabilityChanged(p0: CapabilityInfo) {
        Log.i("WearableMessageListener", "capability changed: ${p0.name} (${p0.nodes.size} nodes)")
    }

    override fun onMessageReceived(event: MessageEvent) {
        Log.i("WearableMessageListener", "received: ${event.sourceNodeId}/${event.path} (${event.requestId})")
        when (event.path) {
            "/keep_unlocked" -> scope.launch {
                val app = applicationContext as MainApplication
                val baseLockTime = Settings.Secure.getInt(contentResolver, "lock_screen_lock_after_timeout")
                app.prefs.updateData { it.copy(current = true, base_lock_time = baseLockTime) }

                Settings.Secure.putInt(contentResolver, "lock_screen_lock_after_timeout", 86400000)
            }
            "/lock_smartphone" -> scope.launch {
                val app = applicationContext as MainApplication
                val prefs = app.prefs.data.map { it.base_lock_time }.first()
                Settings.Secure.putInt(contentResolver, "lock_screen_lock_after_timeout", prefs)

                app.prefs.updateData { it.copy(current = false) }
            }
        }
    }

}
