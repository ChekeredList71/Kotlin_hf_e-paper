package ui.elements

import graphics.Canvas
import ui.UIElement
import ui.UIElementWithContent

class SwipeNavigationElement(
    override val x: Int,
    override val y: Int,
    override val width: Int,
    override val height: Int,
    override var isVisible: Boolean,
    override var isEnabled: Boolean
) : UIElement {
    override fun drawSelfOnCanvas(canvas: Canvas) {
        // does nothing
    }

    override var onTouch: (() -> Unit)? = null


    override fun onUpSwipe() {

    }

    override fun onDownSwipe() {

    }

    override fun onLeftSwipe() {

    }

    override fun onRightSwipe() {

    }
}