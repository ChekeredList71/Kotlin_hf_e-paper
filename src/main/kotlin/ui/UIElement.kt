package ui

import graphics.Canvas

interface UIElementWithContent<T>: UIElement {
    val content: T  // ezt nem tudom jobban elnevezni... ez String, ha szöveg, Bitmap ha valami kép vagy ikon...
}

interface UIElement {
    val x: Int
    val y: Int
    val width: Int
    val height: Int
    val isVisible: Boolean
    val isEnabled: Boolean
    var onTouch: (() -> Unit)?

    fun drawSelfOnCanvas(canvas: Canvas)

    fun onTouch() {
        if (!isEnabled) return

        onTouch?.invoke()
    }
    fun onUpSwipe() {

    }
    fun onDownSwipe() {

    }
    fun onLeftSwipe() {

    }
    fun onRightSwipe() {

    }
}