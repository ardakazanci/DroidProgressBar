package dev.ardakazanci.droidprogress.ui

import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import javax.imageio.ImageIO
import javax.swing.ImageIcon

class DroidProgressAssetsTest {
    @Test
    fun `bundled loader is a readable animated gif`() {
        val resource = javaClass.getResource(DroidProgressAssets.LOADER_PATH)
        assertNotNull("The bundled Droid loader GIF is missing", resource)

        val icon: ImageIcon = DroidProgressAssets.loaderIcon
        assertTrue(icon.iconWidth > 0)
        assertTrue(icon.iconHeight > 0)

        resource.openStream().use { stream ->
            ImageIO.createImageInputStream(stream).use { imageInput ->
                val reader = ImageIO.getImageReadersByFormatName("gif").next()
                try {
                    reader.input = imageInput
                    assertTrue("The loader must contain multiple frames", reader.getNumImages(true) > 1)
                } finally {
                    reader.dispose()
                }
            }
        }
    }
}
