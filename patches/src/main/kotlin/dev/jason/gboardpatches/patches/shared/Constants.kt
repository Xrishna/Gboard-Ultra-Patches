package dev.jason.gboardpatches.patches.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    const val GBOARD_PACKAGE_NAME = "com.google.android.inputmethod.latin"
    const val GBOARD_TARGET_VERSION_NAME = "18.5.4.993608717-release-arm64-v8a"
    const val GBOARD_PATCH_VERSION = "5.0.0"
    const val GBOARD_PATCH_AUTHOR = "Xrishna"
    const val GBOARD_PATCH_AUTHOR_URL = "https://github.com/Xrishna"
    const val GBOARD_PATCH_REPOSITORY_URL = "https://github.com/Xrishna/Gboard-Ultra-Patches"

    val COMPATIBILITY_GBOARD = Compatibility(
        name = "Gboard",
        packageName = GBOARD_PACKAGE_NAME,
        targets = setOf(
            AppTarget(
                version = GBOARD_TARGET_VERSION_NAME,
            ),
        ),
    )
}
