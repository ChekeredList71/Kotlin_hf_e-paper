package ui.elements

import graphics.Canvas
import ui.UIElement

class SwipeNavigationElement(
    override val content: Nothing,
    override val x: Int,
    override val y: Int,
    override val width: Int,
    override val height: Int,
    override val isVisible: Boolean,
    override val isEnabled: Boolean
) : UIElement<Nothing> {
    override fun drawSelfOnCanvas(canvas: Canvas) {
        TODO("Not yet implemented")
    }

    override fun onTouch() {
        // does nothing
    }

    override fun onUpSwipe() {

    }

    override fun onDownSwipe() {

    }

    override fun onLeftSwipe() {

    }

    override fun onRightSwipe() {

    }
}