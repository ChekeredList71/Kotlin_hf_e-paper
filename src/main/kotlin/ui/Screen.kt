package ui

import graphics.Canvas

/**
 * Interface of a Screen. A Screen represents an application view.
 * */
interface Screen {
    /**
     * Draws the contents of a screen to the canvas.
     * */
    fun render(canvas: Canvas)
//    fun onEnter()
//    fun onLeave()
}