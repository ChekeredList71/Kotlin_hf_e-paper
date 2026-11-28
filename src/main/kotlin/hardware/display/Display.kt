package hardware.display

import framebuffer.FrameBuffer

interface Display<T : FrameBuffer> {
    val width: Int
    val height: Int

    fun init()
    fun hardwareReset()
    fun isBusy(): Boolean
    fun setFullWhite()
    fun setFullBlack()
    fun fullRefresh(loadTemp: Boolean = false)
    fun displayFrameBuffer(frameBuffer: T)
}