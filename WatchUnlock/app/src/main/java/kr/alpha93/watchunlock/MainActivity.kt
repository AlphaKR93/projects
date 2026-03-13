package kr.alpha93.watchunlock

import android.Manifest
import android.bluetooth.BluetoothDevice
import android.companion.AssociationInfo
import android.companion.AssociationRequest
import android.companion.BluetoothDeviceFilter
import android.companion.CompanionDeviceManager
import android.content.Intent
import android.content.IntentSender
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.IntentSenderRequest
import androidx.annotation.RequiresApi
import androidx.annotation.RequiresPermission
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.ListItemShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.getSystemService
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.flow.map
import kr.alpha93.lyra.android.activity.ActivityResultCallback
import kr.alpha93.lyra.android.activity.PermissionRequestCallback
import kr.alpha93.lyra.android.compat.getExtra
import kr.alpha93.lyra.android.compat.hasPermission
import kr.alpha93.lyra.android.showToast
import kr.alpha93.watchunlock.presentation.theme.WatchUnlockTheme


class MainActivity : ComponentActivity() {
    companion object {
        private const val OPTIONS_TOTAL_COUNT = 3
    }

    val activityLauncher = registerForActivityResult(ActivityResultCallback()) {}
    val permissionRequester = registerForActivityResult(PermissionRequestCallback()) {}

    private class CompanionDeviceCallback(
        private val activity: MainActivity,
        private val companionDeviceName: MutableState<String>
    ) : CompanionDeviceManager.Callback() {
        @RequiresApi(Build.VERSION_CODES.TIRAMISU)
        @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
        override fun onAssociationPending(intentSender: IntentSender) = handleAssociation(intentSender)

        @RequiresApi(Build.VERSION_CODES.TIRAMISU)
        override fun onAssociationCreated(associationInfo: AssociationInfo) {
            val cdm = activity.getSystemService<CompanionDeviceManager>()!!
            val filter = cdm.myAssociations.filter { it.deviceMacAddress != associationInfo.deviceMacAddress }
            if (filter.isNotEmpty()) {
                check(filter.size == 1) { "WHY ARE SO MANY ASSOCIATIONS IN HERE\nExpected exactly one association, received: ${filter.size}" }
                cdm.disassociate(filter.first().id)
            }

            companionDeviceName.value = (associationInfo.displayName ?: associationInfo.deviceMacAddress).toString()
        }

        @Deprecated("Legacy support for 12L or lower")
        @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
        override fun onDeviceFound(intentSender: IntentSender) = handleAssociation(intentSender)

        @RequiresPermission(Manifest.permission.BLUETOOTH_CONNECT)
        private fun handleAssociation(intentSender: IntentSender) {
            activity.activityLauncher.launch(IntentSenderRequest.Builder(intentSender).build() to {
                when (resultCode) {
                    RESULT_OK -> {
                        val pair = data?.getExtra<BluetoothDevice>(CompanionDeviceManager.EXTRA_DEVICE)
                        pair?.createBond()
                    }
                    RESULT_CANCELED -> {
                        Log.i("MainActivity", "Companion device association canceled by user.")
                    }
                    else -> {
                        Log.e("MainActivity", "Companion device association failed with result code: $resultCode")
                    }
                }
            })
        }

        override fun onFailure(error: CharSequence?) {
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WatchUnlockTheme {
                ComposableView()
            }
        }

        val capability = Wearable.getCapabilityClient(this)
        capability.addLocalCapability(CAPABILITY_WATCH_UNLOCK)
    }

    @Composable
    private fun ComposableView() {
        val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())

        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            topBar = {
                TopAppBar(
                    title = { Text("Watch Unlock") },
                    scrollBehavior = scrollBehavior,
                )
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
                    .consumeWindowInsets(innerPadding),
                contentPadding = innerPadding,
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                item {
                    CompanionDeviceSelector()
                }
                item {
                    SegmentedListItem(
                        onClick = {},
                        shapes = ListItemDefaults.segmentedShapes(1, OPTIONS_TOTAL_COUNT),
                        colors = ListItemDefaults.segmentedColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                        supportingContent = {
                            val application = LocalContext.current.applicationContext as? MainApplication
                            if (application == null) {
                                Text("Unknown")
                                return@SegmentedListItem
                            }

                            val state = application.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS)

                            if (state == PackageManager.PERMISSION_GRANTED) {
                                Text("Granted", color = MaterialTheme.colorScheme.primary)
                            } else {
                                Text("Denied", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    ) {
                        Text("Write Secure Settings")
                    }
                }
                item {
                    SegmentedListItem(
                        onClick = {},
                        shapes = ListItemDefaults.segmentedShapes(2, OPTIONS_TOTAL_COUNT),
                        colors = ListItemDefaults.segmentedColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                        supportingContent = {
                            CurrentState()
                        }
                    ) {
                        Text("Current state")
                    }
                }
                item {
                    Spacer(Modifier.size(16.dp))
                    SegmentedListItem(
                        onClick = {
                            Intent(Intent.ACTION_VIEW, Uri.Builder().apply {
                                scheme("https")
                                authority("github.com")
                                appendPath("AlphaKR93")
                                appendPath("WatchUnlock")
                            }.build()).also {
                                startActivity(it)
                            }
                        },
                        shapes = ListItemDefaults.shapes().copy(
                            shape = (ListItemDefaults.shapes().shape as CornerBasedShape).copy(
                                topStart = CornerSize(16.dp),
                                topEnd = CornerSize(16.dp),
                                bottomStart = CornerSize(16.dp),
                                bottomEnd = CornerSize(16.dp)
                            )
                        ),
                        colors = ListItemDefaults.segmentedColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                        supportingContent = {
                            Text("https://github.com/AlphaKR93/WatchUnlock")
                        }
                    ) {
                        Text("GitHub")
                    }
                }
            }
        }
    }

    @Composable
    private fun CurrentState() {
        val scope = rememberCoroutineScope()
        val store = remember(this) { (applicationContext as? MainApplication)?.prefs?.data?.map { it.current } }
        if (store == null) {
            Text("Unknown")
            return
        }

        val currentState by store.collectAsState(initial = false, scope.coroutineContext)
        Text(if (currentState) "Unlocked" else "Locked")
    }

    @Composable
    private fun CompanionDeviceSelector(activity: MainActivity? = this) {
        val cdm = getSystemService<CompanionDeviceManager>()

        val companionDeviceName = remember {
            if (activity == null) return@remember mutableStateOf("Unknown")
            checkNotNull(cdm) { "Activity is not null, but CompanionDeviceManager is null" }

            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                Log.w("CompanionDeviceSelector", "Legacy device; using deprecated method")
                if (cdm.associations.isNotEmpty()) {
                    check(cdm.associations.size == 1) { "WHY ARE SO MANY ASSOCIATIONS IN HERE\nExpected exactly one association, received: ${cdm.associations.size}" }
                    return@remember mutableStateOf(cdm.associations.first())
                }
            } else {
                if (cdm.myAssociations.isNotEmpty()) {
                    check(cdm.myAssociations.size == 1) { "WHY ARE SO MANY ASSOCIATIONS IN HERE\nExpected exactly one association, received: ${cdm.myAssociations.size}" }
                    return@remember mutableStateOf((cdm.myAssociations.first().displayName ?: cdm.myAssociations.first().deviceMacAddress).toString())
                }
            }

            mutableStateOf("No device paired")
        }

        SegmentedListItem(
            onClick = {
                if (activity == null) return@SegmentedListItem
                checkNotNull(cdm) { "Activity is not null, but CompanionDeviceManager is null" }

                if (!activity.hasPermission(Manifest.permission.BLUETOOTH_CONNECT)) {
                    permissionRequester.launch(Manifest.permission.BLUETOOTH_CONNECT to request@{
                        if (!it) {
                            showToast("Bluetooth permission is required to connect to a companion device", Toast.LENGTH_LONG)
                            return@request
                        }

                        companionDeviceName.value = companionDeviceName.value // Trigger recomposition
                        val request = AssociationRequest.Builder().addDeviceFilter(BluetoothDeviceFilter.Builder().build()).setSingleDevice(false).build()
                        cdm.associate(request, CompanionDeviceCallback(activity, companionDeviceName), null)
                    })
                    return@SegmentedListItem
                }

                val request = AssociationRequest.Builder().addDeviceFilter(BluetoothDeviceFilter.Builder().build()).setSingleDevice(false).build()
                cdm.associate(request, CompanionDeviceCallback(activity, companionDeviceName), null)
            },
            shapes = ListItemDefaults.segmentedShapes(0, OPTIONS_TOTAL_COUNT),
            colors = ListItemDefaults.segmentedColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            supportingContent = {
                if (activity?.hasPermission(Manifest.permission.BLUETOOTH_CONNECT) != true) {
                    Text("Permission denied", color = MaterialTheme.colorScheme.error)
                    return@SegmentedListItem
                }

                Text(companionDeviceName.value)
            }
        ) {
            Text("Wearable Device")
        }
    }
}
