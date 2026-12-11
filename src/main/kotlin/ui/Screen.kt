package ui

import graphics.Canvas

/**
 * Interface of a Screen. A Screen represents an application view.
 * */
interface Screen<out T> {
    val uiElements: T
    var onContentChanged: (() -> Unit)?

    /**
     * Draws the contents of a screen to the canvas.
     * */
    fun render(canvas: Canvas)

    /**
     * TODO: document
     */
    fun onEnter()
    fun onLeave()
    fun whichElementTouchedAt(x: Int, y: Int)
}