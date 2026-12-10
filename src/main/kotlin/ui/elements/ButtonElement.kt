package ui.elements

import graphics.Bitmap
import graphics.Canvas
import ui.UIElementWithContent

class ButtonElement(
    override val content: Bitmap,
    override val x: Int,
    override val y: Int,
    override val width: Int,
    override val height: Int,
    override val isVisible: Boolean,
    override val isEnabled: Boolean
): UIElementWithContent<Bitmap> {
    override var onTouch: (() -> Unit)? = null

    // ezt pedig az adott Screen-ből fogom meghívogatni
    override fun drawSelfOnCanvas(canvas: Canvas) {
        canvas.drawBitmap(content, x, y)
    }

}

