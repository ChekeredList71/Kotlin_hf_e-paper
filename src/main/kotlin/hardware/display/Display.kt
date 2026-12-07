package hardware.display

import framebuffer.FrameBuffer
import java.awt.Point

interface Display<T : FrameBuffer> {
    val width: Int
    val height: Int

    fun init()
    fun hardwareReset()
    fun isBusy(): Boolean
    fun setFullWhite()  //ezeknek valszeg nincs sok értelme, hogy interface szinten elvártak legyenek
    fun setFullBlack()
    fun fullRefresh(loadTemp: Boolean = false)
    fun displayFrameBuffer(frameBuffer: T)
    fun touchInit()
    fun touchHWReset()
    fun isTouchInterruptActive(): Boolean
    fun allowTouch(enabled: Boolean)
    fun getTouchCoordinates(): Array<Point>
    fun getTouchPointCount(): Int
}