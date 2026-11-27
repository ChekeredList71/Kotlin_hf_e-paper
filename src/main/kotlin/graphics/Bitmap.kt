package graphics

import java.io.InputStream
import javax.imageio.ImageIO

/**
 * TODO: document
 * */
class Bitmap(val width: Int, val height: Int, private val pixels: ByteArray) {
    init {
        require(width > 0 && height > 0) {
            "Bitmap dimensions must be positive"
        }

        require(pixels.size == width * height) {
            "Pixel array size must match bitmap dimensions"
        }
    }

    // TODO: secondary constructor for creating bitmaps from InputSteams
//    constructor(file: InputStream) : this() {
//        val bitmap = ImageIO.read(file)
//
//        this.width = bitmap.width
//        this.height = bitmap.height
//        this.pixels = bitmap.
//    }

    fun getPixel(x: Int, y: Int): Int {
        require(x in 0 until width && y in 0 until height)

        return pixels[y * width + x].toInt()
    }

}
