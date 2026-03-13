package kr.alpha93.watchunlock.preferences

import androidx.datastore.core.Serializer
import java.io.InputStream
import java.io.OutputStream


internal object PreferenceSerializer : Serializer<Preferences> {
    override val defaultValue: Preferences
        get() = Preferences()

    override suspend fun readFrom(input: InputStream): Preferences =
        Preferences.ADAPTER.decode(input)

    override suspend fun writeTo(t: Preferences, output: OutputStream) =
        Preferences.ADAPTER.encode(output, t)
}
