package ui.screens

import graphics.Canvas
import graphics.Font
import ui.Screen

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
            3
        )

        canvas.drawLine(10, 118, 286, 118, 3)
        canvas.drawRect(20, 20, 100, 50, 3, true)

    }

    override fun onEnter() {
        TODO("Not yet implemented")
    }

    override fun onLeave() {
        TODO("Not yet implemented")
    }

    override fun whichElementTouchedAt(x: Int, y: Int) {
        TODO("Not yet implemented")
    }
}