package ui.elements

import graphics.Canvas
import ui.UIElement

class TextElement(
    override val content: String,
    override val x: Int,
    override val y: Int,
    override val width: Int,
    override val height: Int,
    override val isVisible: Boolean,
    override val isEnabled: Boolean
) : UIElement<String> {
    override fun drawSelfOnCanvas(canvas: Canvas) {
        TODO("Not yet implemented")
    }

    override fun onTouch() {
        TODO("Not yet implemented")
    }

}