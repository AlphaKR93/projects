package kr.alpha93.revenge.patcher.step

import app.revenge.manager.installer.utils.Signer
import kr.alpha93.revenge.patcher.utils.ZipUtil
import java.io.File

class SignApkStep(
    private val cacheDir: File,
    private val keyStore: Signer.KeyStoreInfo,
    private val modName: String,
) {

    fun run(
        baseApk: File,
        libsApk: File,
        langApk: File,
        resApk: File,
    ) {
        // runner.logger.i("Creating dir for signed apks: ${signedDir.absolutePath}")
        val signed = cacheDir.resolve("signed").apply { mkdirs() }
        val apks = listOf(baseApk, libsApk, langApk, resApk)

        // Align resources.arsc due to targeting api 30 for silent install
        for (file in apks) {
            //runner.logger.i("Byte aligning ${file.name}")
            val bytes = ZipUtil.readEntry(file, "resources.arsc") ?: continue
            ZipUtil.replaceEntry(file, "resources.arsc", bytes, 4096)
        }

        val signer = Signer(cacheDir.resolve("work_signer").apply { mkdirs() }, keyStore, modName)
        apks.forEach {
            //runner.logger.i("Signing ${it.name}")
            signer.signApk(it, File(signed, it.name))
        }
    }

}
