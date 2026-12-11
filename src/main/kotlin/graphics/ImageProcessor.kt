package graphics

import java.awt.RenderingHints
import java.awt.image.BufferedImage
import javax.imageio.ImageIO


class ImageProcessor {
    companion object Factory {
        /**
         * Makes 4 level grayscale bitmap from a BufferedImage.
         * 0b00 for black, 0b10 for dark grey, 0b01 light grey, 0b11 for white.
         * */
        fun toGrayscaleBitmap(image: BufferedImage): Bitmap {
            val source = image.getRGB(
                0, 0,
                image.width, image.height,
                null, 0, image.width
            )

            val result = ByteArray(image.width * image.height)

            for (i in source.indices) {
                val alpha = (source[i] ushr 24) and 0xFF
                val red = (source[i] shr 16) and 0xFF
                val green = (source[i] shr 8) and 0xFF
                val blue = source[i] and 0xFF

                // composite alpha
                // TODO: maybe also apply gamma correction? https://en.wikipedia.org/wiki/Alpha_compositing#Gamma_correction
                val r = (red * alpha + 255 * (255 - alpha)) / 255
                val g = (green * alpha + 255 * (255 - alpha)) / 255
                val b = (blue * alpha + 255 * (255 - alpha)) / 255

                // relative luminance from linear RGB, source: https://en.wikipedia.org/wiki/Relative_luminance
                val brightness = (r * 299 + g * 587 + b * 114) / 1000

                result[i] = when {
                    brightness < 64 -> 3
                    brightness < 128 -> 1
                    brightness < 192 -> 2
                    else -> 0
                }.toByte()
            }

            return Bitmap(image.width, image.height, result)
        }

        fun grayScaleAndCropTo(image: BufferedImage, width: Int, height: Int): Bitmap {
            val resized = BufferedImage(width, height, BufferedImage.TYPE_INT_RGB)
            val g = resized.createGraphics()
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BICUBIC)
            g.drawImage(image, 0, 0, 800, 600, null)
            g.dispose()

            return toGrayscaleBitmap(resized)
        }
    }


}