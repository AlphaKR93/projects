package kr.alpha93.revenge.patcher.step

import app.revenge.manager.installer.utils.ArscUtil
import app.revenge.manager.installer.utils.ArscUtil.addColorResource
import app.revenge.manager.installer.utils.ArscUtil.getMainArscChunk
import app.revenge.manager.installer.utils.ArscUtil.getPackageChunk
import app.revenge.manager.installer.utils.ArscUtil.getResourceFileName
import app.revenge.manager.installer.utils.AxmlUtil
import kr.alpha93.revenge.patcher.utils.ZipUtil
import java.io.File


/**
 * Replaces the existing app icons with Revenge tinted ones
 */
class ReplaceIconStep {

    private companion object {

        const val MODDED_APP_ICON = 0xFEB23A42.toInt()

    }

    fun run(baseApk: File) {
        //runner.logger.i("Reading resources.arsc")
        val arsc = ArscUtil.readArsc(baseApk)

        val iconRscIds = AxmlUtil.readManifestIconInfo(baseApk)
        val squareIconFile = arsc.getMainArscChunk().getResourceFileName(iconRscIds.squareIcon, "anydpi-v26")
        val roundIconFile = arsc.getMainArscChunk().getResourceFileName(iconRscIds.roundIcon, "anydpi-v26")

        //runner.logger.i("Patching icon assets (squareIcon=$squareIconFile, roundIcon=$roundIconFile)")

        val backgroundColor = arsc.getPackageChunk().addColorResource("brand", MODDED_APP_ICON)

        val version = AxmlUtil.readVersionCodeInfo(baseApk) % 1000
        val postfix = when {
            version >= 200 -> "canary"
            version >= 100 -> "beta"
            else -> null
        }

        for (rscFile in setOf(squareIconFile, roundIconFile)) { // setOf to not possibly patch same file twice
            val referencePath = if (postfix == null) rscFile else {
                rscFile.replace("_$postfix.xml", ".xml")
            }

            //runner.logger.i("Patching adaptive icon ($rscFile <- $referencePath)")

            AxmlUtil.patchAdaptiveIcon(
                apk = baseApk,
                resourcePath = rscFile,
                referencePath = referencePath,
                backgroundColor = backgroundColor,
            )
        }

        //runner.logger.i("Writing and compiling resources.arsc")
        ZipUtil.replaceEntry(baseApk, "resources.arsc", arsc.toByteArray())
    }

}
