package kr.alpha93.watchunlock.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import androidx.wear.compose.ui.tooling.preview.WearPreviewDevices
import androidx.wear.compose.ui.tooling.preview.WearPreviewFontScales
import kr.alpha93.watchunlock.MainApplication
import kr.alpha93.watchunlock.presentation.theme.WatchUnlockTheme


@Composable
fun WearApp() {
    WatchUnlockTheme {
        AppScaffold {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("Watch Unlock", style = MaterialTheme.typography.titleLarge)

                val context = LocalContext.current
                Button(
                    onClick = {
                        (context.applicationContext as MainApplication).lockSmartphone()
                    }
                ) {
                    Text("Lock immediately")
                }
            }
        }
    }
}

@WearPreviewDevices
@WearPreviewFontScales
@Composable
fun DefaultPreview() {
    WearApp()
}
