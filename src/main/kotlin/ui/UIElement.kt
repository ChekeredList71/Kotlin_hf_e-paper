package ui

import graphics.Canvas

interface UIElement<T> {
    val content: T  // ezt nem tudom jobban elnevezni... ez String, ha szöveg, Bitmap ha valami kép vagy ikon...
    val x: Int
    val y: Int
    val width: Int
    val height: Int
    val isVisible: Boolean
    val isEnabled: Boolean

    fun drawSelfOnCanvas(canvas: Canvas)

    fun onTouch()
    fun onUpSwipe() {

    }
    fun onDownSwipe() {

    }
    fun onLeftSwipe() {

    }
    fun onRightSwipe() {

    }
}