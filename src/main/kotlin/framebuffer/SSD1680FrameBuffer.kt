package framebuffer

import graphics.Canvas
import kotlin.experimental.or

class SSD1680FrameBuffer : FrameBuffer {
    override val width: Int = 296
    override val height: Int = 128

    private val ramBW = ByteArray(width * height / 8)
    private val ramGrey = ByteArray(width * height / 8)

    override fun updateFromCanvas(canvas: Canvas) {
        ramBW.fill(0)
        ramGrey.fill(0)

        for (y in 0 until height) {
            for (x in 0 until width) {
                val pixel = canvas.getPixel(width - 1 - x, y)

                // index of a pixel, when all pixels are lined up left to right, top to bottom
                val pixelIndex = x * height + y

                // RAM index of a byte, in which the previous pixel belongs to
                val byteIndex = pixelIndex shr 3  // eqv. with div by 2^3

                // the position of the current pixel in byte (how manyeth bit in a RAM byte)
                val bitPosition = 7 - (pixelIndex and 7)  // eqv. with % 8

                // put upper (MSB) bit in BW RAM
                ramBW[byteIndex] = (
                        ramBW[byteIndex] or
                                (((pixel shr 1) and 1) shl bitPosition).toByte()
                        )

                // put lower (LSB) bit in grey RAM
                ramGrey[byteIndex] = (
                        ramGrey[byteIndex] or
                                ((pixel and 1) shl bitPosition).toByte()
                        )
            }
        }
    }

    override fun getRAMBW(): ByteArray {
        return ramBW
    }

    fun getRAMGrey(): ByteArray {
        return ramGrey
    }
}