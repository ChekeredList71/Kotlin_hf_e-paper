package graphics

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import musicStreaming.Subsonic
import java.awt.Image
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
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

        suspend fun loadSubsonicCover(subsonic: Subsonic, coverID: String): BufferedImage {
            val bytes = subsonic.getCoverArt(coverID, size = null)

            return withContext(Dispatchers.IO) {
                ImageIO.read(ByteArrayInputStream(bytes))
                    ?: throw IOException("Unsupported or invalid image format")
            }
        }
    }
}