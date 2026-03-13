package kr.alpha93.watchunlock.wearable

import android.companion.AssociationInfo
import android.companion.CompanionDeviceManager
import android.companion.CompanionDeviceService
import android.companion.DevicePresenceEvent
import android.os.Build
import android.provider.Settings
import androidx.annotation.RequiresApi
import androidx.core.content.getSystemService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kr.alpha93.watchunlock.MainApplication


class WearableCompanionService : CompanionDeviceService() {

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    val cdm by lazy { this.getSystemService<CompanionDeviceManager>()!! }

    @Deprecated("Legacy support")
    override fun onDeviceDisappeared(address: String) {
        if (cdm.associations.isEmpty()) return

        check(cdm.associations.size == 1) { "Unexpected multiple associations: ${cdm.associations.size}" }
        if (address != cdm.associations.first()) return

        scope.launch {
            val app = application as MainApplication
            val prefs = app.prefs.data.map { it.base_lock_time }.first()
            Settings.Secure.putInt(contentResolver, "lock_screen_lock_after_timeout", prefs)

            app.prefs.updateData { it.copy(current = false) }
        }
    }

    @Deprecated("Legacy support")
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onDeviceDisappeared(associationInfo: AssociationInfo) {
        if (cdm.myAssociations.isEmpty()) return
        handleDeviceDisconnect(associationInfo)
    }

    @RequiresApi(Build.VERSION_CODES.BAKLAVA)
    override fun onDevicePresenceEvent(event: DevicePresenceEvent) {
        if (cdm.myAssociations.isEmpty()) return
        handleDeviceDisconnect(cdm.myAssociations.first { it.id == event.associationId })
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun handleDeviceDisconnect(associationInfo: AssociationInfo) {
        check(cdm.myAssociations.size == 1) { "Unexpected multiple associations: ${cdm.myAssociations.size}" }
        if (associationInfo.id != cdm.myAssociations.first().id) return

        scope.launch {
            val app = application as MainApplication
            val prefs = app.prefs.data.map { it.base_lock_time }.first()
            Settings.Secure.putInt(contentResolver, "lock_screen_lock_after_timeout", prefs)

            app.prefs.updateData { it.copy(current = false) }
        }
    }

}
