package graphics

import java.awt.RenderingHints
import java.awt.image.BufferedImage
import kotlin.math.abs

/**
 * A Canvas represents the drawing tools and drawn data for a screen.
 * */
class Canvas(val width: Int, val height: Int) {
    private val pixels = ByteArray(width * height)

    init {
        require(width > 0 && height > 0) {
            "dimensions must be positive"
        }
    }

    /**
     * Fill the canvas with the same color.
     * @param color 0 for white, 2 for light grey, 1 for dark grey, 3 for black.
     * */
    fun clear(color: Int) {
        require(color in 0..3)

        pixels.fill(color.toByte())
    }

    /**
     * Draw a pixel in given coordinate.
     * @param x width value
     * @param y height value
     * @param color 0 for white, 2 for light grey, 1 for dark grey, 3 for black.
     * */
    fun drawPixel(x: Int, y: Int, color: Int) {
        // when px is out of bounds, just ignore it
        if (x !in 0 until width || y !in 0 until height) {
            return
        }

        require(color in 0..3) { "colors must be in 0..3, not color: $color" }

        pixels[y * width + x] = color.toByte()
    }

    /**
     * Read pixel.
     * @param x if (programmer.braincCells > 2) programmer.understands = true
     * @param y see above bruv
     * @return 0 for white, 2 for light grey, 1 for dark grey, 3 for black. */
    fun getPixel(x: Int, y: Int): Int {
        require(x in 0 until width && y in 0 until height) {
            "pixel must be in $width * $height canvas: called pixel coordinates: ($x, $y)"
        }

        return pixels[y * width + x].toInt()
    }

    /**
     * Draws a rectangle onto the canvas. Top left corner is at (x, y).
     * @param x x coordinate for top left corner point
     * @param y y coordinate for top left corner point
     * @param width of the rect
     * @param height of the rect
     * @param color color of the rect (0 for white, 2 for light grey, 1 for dark grey, 3 for black)
     * @param filled true, if you want the rect to be filled
     * */
    fun drawRect(x: Int, y: Int, width: Int, height: Int, color: Int, filled: Boolean = false) {
        require(color in 0..3) { "colors must be in 0..3, not color: $color" }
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
     * Draws a circle onto the canvas. Top left corner is at (x, y).
     * @param x x coordinate of the centre
     * @param y y ccoordinate of the centre
     * @param radius radius of the circle
     * @param color color of the rect (0 for white, 2 for light grey, 1 for dark grey, 3 for black)
     * @param filled true, if you want the rect to be filled
     * */
    fun drawCircle(x: Int, y: Int, radius: Int, color: Int, filled: Boolean = false) {
        require(radius >= 0) { "radius must be >= 0" }
        require(color in 0..3) { "colors must be in 0..3, not color: $color" }

        var px = radius
        var py = 0
        var decision = 1 - radius

        while (px >= py) {
            if (filled) {
                // Horizontal scanlines
                for (i in (x - px)..(x + px)) {
                    drawPixel(i, y + py, color)
                    drawPixel(i, y - py, color)
                }

                for (i in (x - py)..(x + py)) {
                    drawPixel(i, y + px, color)
                    drawPixel(i, y - px, color)
                }
            } else {
                // Circle outline
                drawPixel(x + px, y + py, color)
                drawPixel(x - px, y + py, color)
                drawPixel(x + px, y - py, color)
                drawPixel(x - px, y - py, color)

                drawPixel(x + py, y + px, color)
                drawPixel(x - py, y + px, color)
                drawPixel(x + py, y - px, color)
                drawPixel(x - py, y - px, color)
            }

            py++

            if (decision <= 0) {
                decision += 2 * py + 1
            } else {
                px--
                decision += 2 * (py - px) + 1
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
     * @param color color of the line (0 for white, 2 for light grey, 1 for dark grey, 3 for black)
     * */
    fun drawLine(x0: Int, y0: Int, x1: Int, y1: Int, color: Int) {
        require(color in 0..3) { "colors must be in 0..3, not color: $color" }

        // őszintén nem tudom, hogy ez hogy működik
        // innen loptam: https://unseel.com/cs/bresenham-line (JavaScript implementation)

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

    /**
     * Draw text onto the canvas.
     * @param text to render.
     * @param x x coordinate for the top left of the text
     * @param y y coordinate for the top left of the text
     * @param font Font object (sets size and loads TFF)
     * @param color color of the text (0 for white, 2 for light grey, 1 for dark grey, 3 for black)
     * */
    fun drawText(text: String, x: Int, y: Int, font: Font, color: Int) {
        require(color in 0..3) { "colors must be in 0..3, not color: $color" }

        val textAsImage = BufferedImage(
            width,
            height,
            BufferedImage.TYPE_BYTE_BINARY
        )

        val graphics = textAsImage.createGraphics()

        graphics.background = java.awt.Color.BLACK
        graphics.clearRect(0, 0, width, height)

        // TODO: test
        graphics.setRenderingHint(
            RenderingHints.KEY_TEXT_ANTIALIASING,
            RenderingHints.VALUE_TEXT_ANTIALIAS_OFF
        )

        //FIXME: broken custom font, tested with Terminus lol
        //graphics.font = font.awtFont
        graphics.color = java.awt.Color.WHITE

        graphics.drawString(text, x, y)

        graphics.dispose()

        for (pixelY in 0 until height) {
            for (pixelX in 0 until width) {
                if (textAsImage.getRGB(pixelX, pixelY) == java.awt.Color.WHITE.rgb) {
                    drawPixel(pixelX, pixelY, color)
                }
            }
        }
    }


}