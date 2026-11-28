package ui

import graphics.Canvas
import graphics.Font

class NowPlayingScreen(val font: Font) : Screen {
    /**
     * Draws the contents of Now Playing screen to the canvas.
     * */
    override fun render(canvas: Canvas) {
        canvas.drawText(
            "Dummy text",
            10,
            10,
            font,
            0
        )

        canvas.drawLine(10, 118, 286, 118, 0)
        canvas.drawRect(20, 20, 100, 50, 0, true)

    }
}