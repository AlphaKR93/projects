package kr.alpha93.revenge.patcher.step

import app.revenge.manager.installer.utils.ManifestPatcher
import kr.alpha93.revenge.patcher.utils.ZipUtil
import java.io.File
import java.util.zip.ZipFile

/**
 * Modifies each APKs manifest in order to change the package and app name as well as whether or not its debuggable
 */
class PatchManifestsStep(
    val packageName: String,
    val appName: String,
    val debuggable: Boolean,
) {

    fun run(
        baseApk: File,
        libsApk: File,
        langApk: File,
        resApk: File,
    ) {
        arrayOf(baseApk, libsApk, langApk, resApk).forEach { apk ->
            //runner.logger.i("Reading AndroidManifest.xml from ${apk.name}")
            val manifest = ZipFile(apk).use { zip ->
                val file = checkNotNull(zip.getEntry("AndroidManifest.xml")) { "No manifest in ${apk.name}" }
                zip.getInputStream(file).readAllBytes()
            }

            val patched =
                if (apk == baseApk) ManifestPatcher.patchManifest(
                    manifestBytes = manifest,
                    packageName = packageName,
                    appName = appName,
                    debuggable = debuggable,
                )
                else ManifestPatcher.renamePackage(manifest, packageName)

            val void = manifest.size - patched.size
            ZipUtil.replaceEntry(apk, "AndroidManifest.xml", patched)//, if (void > 0) void else 0)
        }
    }

}
