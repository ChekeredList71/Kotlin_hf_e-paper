package graphics

import java.awt.image.BufferedImage
import java.io.InputStream
import java.io.IOException
import javax.imageio.ImageIO

class ImageLoader {

    /**
     * Load an InputStream to a BufferedImage. */
    fun load(input: InputStream): BufferedImage {
        return ImageIO.read(input)
            ?: throw IOException("Unsupported or invalid image format")
    }
}