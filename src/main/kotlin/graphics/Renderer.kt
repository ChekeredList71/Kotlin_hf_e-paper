package graphics

import hardware.display.Display
import framebuffer.FrameBuffer
import ui.Screen
import ui.screens.dataclasses.ScreenElements
import java.lang.Thread.sleep

class Renderer<T : FrameBuffer>(
    private val canvas: Canvas,
    private val frameBuf: T,
    private val driver: Display<T>
) {
    /**
     * Render a screen.
     *
     * Clears the canvas, then a screen draws it's contents onto the canvas.
     * Then a framebuffer is created and sent to the screen. */
    fun render(screen: Screen<ScreenElements>) {
        canvas.clear(0)
        screen.render(canvas)
        frameBuf.updateFromCanvas(canvas)
        driver.displayFrameBuffer(frameBuf)
        refresh()
    }

    /**
     * Refresh the screen.
     * */
    fun refresh() {
        with(driver) {
            fullRefresh()
            while (isBusy()) {
                sleep(100)
            }
        }
    }

}
