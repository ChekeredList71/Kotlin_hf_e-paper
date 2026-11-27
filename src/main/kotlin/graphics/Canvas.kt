package graphics

import kotlin.math.abs

class Canvas(val width: Int, val height: Int) {
    private val pixels = ByteArray(width * height)

    init {
        require(width > 0 && height > 0) {
            "dimensions must be positive"
        }
    }

    /**
     * Fill the screen with the same color
     * @param color 0 for black, 1 for light grey, 2 for dark grey, 3 for white.
     * */
    fun clear(color: Int) {
        require(color in 0..3)

        pixels.fill(color.toByte())
    }

    /**
     * Draw a pixel in given coordinate.
     * @param x width value
     * @param y height value
     * @param color 0 for black, 1 for light grey, 2 for dark grey, 3 for white.
     * */
    fun drawPixel(x: Int, y: Int, color: Int) {
        // when px is out of bounds, just ignore it
        if (x !in 0 until width || y !in 0 until height) {
            return
        }

        require(color in 0..3) {"colors must be in 0..3, not color: $color"}

        pixels[y * width + x] = color.toByte()
    }

    /**
     * Read pixel on coordinate. TODO: Document */
    fun getPixel(x: Int, y: Int): Int {
        require(x in 0 until width && y in 0 until height) {
            "pixel must be in $width * $height canvas: called pixel coordinates: ($x, $y)"
        }

        return pixels[y * width + x].toInt()
    }

    /**
     * Draws a line onto the canvas.
     * */
    fun drawRect(x: Int, y: Int, width: Int, height: Int, color: Int, filled: Boolean = false) {
        require(color in 0..3) {"colors must be in 0..3, not color: $color"}
        require(width > 0 && height > 0) { "dimensions must be positive, use drawLine for " }

        // top left of rectangle in bounds
        val startX = maxOf(0, x)
        val startY = maxOf(0, y)

        // bottom right of rectangle in bounds
        val endX = minOf(this.width, x + width)
        val endY = minOf(this.height, y + height)

        // rectangle is fully out ouf the canvas, so nothing to draw
        if (startX >= endX || startY >= endY) return

        if (filled) {
            for (pixelY in startY until endY) {
                for (pixelX in startX until endX) {
                    // no need for drawPixel, while px here is impossible to be OOB
                    pixels[pixelY * this.width + pixelX] = color.toByte()
                }
            }
        } else {
            for (pixelX in startX until endX) {
                drawPixel(pixelX, y, color)
                drawPixel(pixelX, y + height - 1, color)
            }

            for (pixelY in startY until endY) {
                drawPixel(x, pixelY, color)
                drawPixel(x + width - 1, pixelY, color)
            }
        }
    }

    /**
     * Draws a line onto the canvas.
     *
     * @param x0 startpoint of the line, x coordinate
     * @param y0 startpoint of the line, y coordinate
     * @param x1 endpoint of the line, x coordinate
     * @param y1 endpoint of the line, y coordinate
     * */
    fun drawLine(x0: Int, y0: Int, x1: Int, y1: Int, color: Int) {
        require(color in 0..3) {"colors must be in 0..3, not color: $color"}

        // ezt innen loptam: https://unseel.com/cs/bresenham-line (JavaScript implementation)

        val dx = abs(x1 - x0)
        val dy = abs(y1 - y0)

        val sx = if (x0 < x1) 1 else -1
        val sy = if (y0 < y1) 1 else -1

        var x = x0
        var y = y0

        var err = dx - dy

        while (true) {
            drawPixel(x, y, color)

            if (x == x1 && y == y1) break

            val e2 = 2 * err

            if (e2 >= dy) {
                err += dy
                x += sx
            }

            if (e2 <= dx) {
                err += dx
                y += sy
            }
        }
    }

    /**
     * Draws a bitmap onto the canvas.
     *
     * @param bitmap bitmap to draw
     * @param x x coordinate for the top left of the bitmap
     * @param y y coordinate for the top left of the bitmap
     * */
    fun drawBitmap(bitmap: Bitmap, x: Int, y: Int) {
        for (pixelY in y until bitmap.height + y) {
            for (pixelX in x until bitmap.width + x) {
                drawPixel(pixelX, pixelY, bitmap.getPixel(pixelX - x, pixelY - y))
            }
        }
    }

}