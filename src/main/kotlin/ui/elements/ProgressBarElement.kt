package ui.elements

import graphics.Canvas
import ui.UIElement

class ProgressBarElement(
    override val x: Int,
    override val y: Int,
    val x2: Int,
    val y2: Int,
    override val isVisible: Boolean,
    override val isEnabled: Boolean,
    val color: Int,
    var progressPercent: Int
) : UIElement {
    override val width: Int = x2 - x
    override val height: Int = y2 - y

    override var onTouch: (() -> Unit)? = null

    override fun drawSelfOnCanvas(canvas: Canvas) {
        canvas.drawLine(x, y, x2, y2, color)
        canvas.drawCircle(x + width / (progressPercent / 100), y, 7, 0, true)
    }
}