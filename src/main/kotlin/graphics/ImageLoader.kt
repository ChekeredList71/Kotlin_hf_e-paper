package graphics

import java.awt.image.BufferedImage
import java.io.IOException
import java.io.InputStream
import javax.imageio.ImageIO

class ImageLoader {
    companion object Factory {
        /**
         * Load an InputStream to a BufferedImage. */
        fun load(input: InputStream): BufferedImage {
            return ImageIO.read(input)
                ?: throw IOException("Unsupported or invalid image format")
        }
    }
}