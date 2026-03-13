package kr.alpha93.watchunlock

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import kr.alpha93.watchunlock.handler.BootReceiver.Companion.registerServices
import kr.alpha93.watchunlock.presentation.WearApp


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { WearApp() }

        registerServices(this)
    }

}
