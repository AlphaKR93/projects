package kr.alpha93.revenge.patcher

import app.revenge.manager.installer.utils.Signer
import com.github.ajalt.clikt.core.CliktCommand
import com.github.ajalt.clikt.core.parse
import com.github.ajalt.clikt.parameters.options.default
import com.github.ajalt.clikt.parameters.options.option
import com.github.ajalt.clikt.parameters.options.required
import com.github.ajalt.clikt.parameters.types.boolean
import com.github.ajalt.clikt.parameters.types.file
import com.github.ajalt.clikt.parsers.CommandLineParser
import kr.alpha93.revenge.patcher.step.PatchManifestsStep
import kr.alpha93.revenge.patcher.step.ReplaceIconStep
import kr.alpha93.revenge.patcher.step.SignApkStep
import java.io.File

@Suppress("unused")
class RevengePatcher : CliktCommand() {
    val baseApk by option(help = "Path of base.apk").file().required()
    val libsApk by option(help = "Path of libs.apk").file().required()
    val langApk by option(help = "Path of lang.apk").file().required()
    val resApk by option(help = "Path of res.apk").file().required()
    val lspatchJar by option(help = "Path of ls-patch.jar").file().required()
    val outFile by option(help = "Path of output file directory").default(".")
    val cacheDir by option(help = "Path of cache directory").default(".revenge")

    val keystore by option(help = "Path of keystore").file().required()
    val keystorePassword by option(help = "Keystore password").required()
    val keyAlias by option(help = "Key alias").required()
    val keyPassword by option(help = "Key password").required()

    val appName by option(help = "Application name").default("Revenge")
    val packageName by option(help = "Package name").default("app.revenge")
    val debuggable by option().boolean().default(false)

    @Suppress("unused")
    fun main(argv: Array<String>) = CommandLineParser.main(this) { parse(argv) }

    private fun File.clone(parent: File) = copyTo(File(parent, name), overwrite = true)

    override fun run() {
        val cache = File(cacheDir).apply { mkdirs() }
        if (!cache.exists() || !cache.isDirectory) error("cache-dir is not a directory")

        echo("Copying apks into working directory...")
        val baseApk = baseApk.clone(cache)
        val libsApk = libsApk.clone(cache)
        val langApk = langApk.clone(cache)
        val resApk = resApk.clone(cache)

        echo("Applying branding...")
        ReplaceIconStep().run(baseApk)

        echo("Patching manifests...")
        PatchManifestsStep(packageName, appName, debuggable).run(baseApk, libsApk, langApk, resApk)

        echo("Signing apks...")
        val keyStore = Signer.KeyStoreInfo(
            keystore.normalize(),
            keystorePassword.toCharArray(),
            keyAlias,
            keyPassword.toCharArray()
        )
        SignApkStep(cache, keyStore, appName).run(baseApk, libsApk, langApk, resApk)
    }
}
