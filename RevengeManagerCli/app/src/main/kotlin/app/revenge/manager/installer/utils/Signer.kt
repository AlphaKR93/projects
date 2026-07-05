package app.revenge.manager.installer.utils

import com.android.apksig.ApkSigner
import com.android.apksig.KeyConfig
import java.io.File
import java.security.KeyStore
import java.security.PrivateKey
import java.security.cert.X509Certificate

class Signer(
    private val cacheDir: File,
    private val keyStore: KeyStoreInfo,
    modName: String,
) {

    data class KeyStoreInfo(
        val file: File,
        val filePassword: CharArray?,
        val alias: String,
        val aliasPassword: CharArray,
    )

    private val signerConfig: ApkSigner.SignerConfig by lazy {
        val keyStore = KeyStore.getInstance(KeyStore.getDefaultType())

        this.keyStore.file.inputStream().use { stream ->
            keyStore.load(stream, this.keyStore.filePassword)
        }

        val certificate = keyStore.getCertificate(this.keyStore.alias) as X509Certificate
        val key = keyStore.getKey(this.keyStore.alias, this.keyStore.aliasPassword) as PrivateKey

        ApkSigner.SignerConfig.Builder(modName, KeyConfig.Jca(key), listOf(certificate)).build()
    }

    fun signApk(apkFile: File, output: File) {
        val outputApk = cacheDir.resolve(apkFile.name)

        ApkSigner.Builder(listOf(signerConfig))
            .setV1SigningEnabled(false) // TODO: enable so api <24 devices can work, however zip-alignment breaks
            .setV2SigningEnabled(true)
            .setV3SigningEnabled(true)
            .setInputApk(apkFile)
            .setOutputApk(output)
            .build()
            .sign()

        outputApk.renameTo(apkFile)
    }
}
