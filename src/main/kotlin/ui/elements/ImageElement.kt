package ui.elements

import graphics.Bitmap
import graphics.Canvas
import ui.UIElementWithContent

class ImageElement(
    override var content: Bitmap,
    override val x: Int,
    override val y: Int,
    override val width: Int,
    override val height: Int,
    override var isVisible: Boolean,
    override var isEnabled: Boolean
) : UIElementWithContent<Bitmap> {
    override var onTouch: (() -> Unit)? = null

    override fun drawSelfOnCanvas(canvas: Canvas) {
        if (!isVisible) return
        canvas.drawBitmap(content, x, y)
    }

}