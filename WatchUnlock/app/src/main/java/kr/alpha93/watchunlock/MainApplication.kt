package kr.alpha93.watchunlock

import android.app.Application
import androidx.datastore.dataStore
import kr.alpha93.watchunlock.preferences.PreferenceSerializer


class MainApplication : Application() {

    internal val prefs by dataStore("preferences.pb", PreferenceSerializer)

}
