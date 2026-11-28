package graphics

import hardware.display.Display
import framebuffer.FrameBuffer
import ui.Screen
import java.lang.Thread.sleep

class Renderer<T : FrameBuffer>(
    private val canvas: Canvas,
    private val frameBuf: T,
    private val driver: Display<T>
) {
    /**
     * Render a screen.
     *
     * Clears the canvas, then a canvas draws it's contents onto the screen.
     * Then a framebuffer is created and sent to the screen. */
    fun render(screen: Screen) {
        canvas.clear(3)
        screen.render(canvas)

        println(canvas.getPixel(275, 30))  // 3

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
