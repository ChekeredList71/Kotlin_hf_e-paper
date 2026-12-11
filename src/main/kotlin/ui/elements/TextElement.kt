package ui.elements

import graphics.Canvas
import graphics.Font
import ui.UIElementWithContent

class TextElement(
    override var content: String,
    override val x: Int,
    override val y: Int,
    override val width: Int,
    override val height: Int,
    override var isVisible: Boolean,
    override var isEnabled: Boolean,
    val font: Font,
    val color: Int
) : UIElementWithContent<String> {
    override var onTouch: (() -> Unit)? = null

    override fun drawSelfOnCanvas(canvas: Canvas) {
        if (!isVisible) return

        canvas.drawText(content, x, y, font, color)
    }

}