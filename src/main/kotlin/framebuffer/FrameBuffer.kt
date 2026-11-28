package framebuffer

import graphics.Canvas

interface FrameBuffer {
    val width: Int
    val height: Int

    fun updateFromCanvas(canvas: Canvas)
    fun getRAMBW(): ByteArray
}