package kr.alpha93.watchunlock

import android.app.Application
import com.google.android.gms.wearable.CapabilityClient
import com.google.android.gms.wearable.Node
import com.google.android.gms.wearable.Wearable
import kr.alpha93.watchunlock.handler.OffBodySensorReceiver


class MainApplication : Application() {

    internal val presenceReceiver: OffBodySensorReceiver by lazy { OffBodySensorReceiver(this) }

    private fun requestCapability(task: (Node) -> Unit) {
        Wearable.getCapabilityClient(this)
            .getCapability(CAPABILITY_WATCH_UNLOCK, CapabilityClient.FILTER_REACHABLE)
            .addOnSuccessListener { info ->
                if (info?.nodes?.isEmpty() != false) return@addOnSuccessListener
                check(info.nodes.size == 1) { "WHY ARE SO MANY NODES IN HERE\nExpected exactly one node, received: ${info.nodes.size}" }

                task(info.nodes.first())
            }
    }

    fun lockSmartphone() = requestCapability { node ->
        Wearable.getMessageClient(this).sendMessage(node.id, "/lock_smartphone", byteArrayOf())
    }

    fun keepUnlocked() = requestCapability { node ->
        Wearable.getMessageClient(this).sendMessage(node.id, "/keep_unlocked", byteArrayOf())
    }

}
