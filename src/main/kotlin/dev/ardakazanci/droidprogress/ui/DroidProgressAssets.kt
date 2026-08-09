package dev.ardakazanci.droidprogress.ui

import javax.swing.ImageIcon

internal object DroidProgressAssets {
    const val LOADER_PATH = "/loader/droid-loader.gif"

    val loaderIcon: ImageIcon = ImageIcon(
        requireNotNull(DroidProgressAssets::class.java.getResource(LOADER_PATH)) {
            "Bundled Droid loader GIF is missing: $LOADER_PATH"
        },
        "Animated Android progress indicator",
    )
}
