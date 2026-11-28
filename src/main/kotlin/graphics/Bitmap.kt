package graphics

/**
 * A ByteArray representation of an image/graphic. Datastructure to convert a Canvas into.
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

    /**
     * Return a pixel of the bitmap.
     * @param x hadd ne kelljen már...
     * @param y szintúgy */
    fun getPixel(x: Int, y: Int): Int {
        require(x in 0 until width && y in 0 until height)

        return pixels[y * width + x].toInt()
    }

}
