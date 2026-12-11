package graphics

import framebuffer.FrameBuffer
import ui.Screen
import ui.screens.dataclasses.ScreenElements
import java.awt.Point

class UIController(val renderWorker: RenderWorker, val navigator: Navigator) {
    private var needRedraw = false

    /**
     * Redraw current screen, if needed. */
    fun redrawIfNeeded() {
        if (!needRedraw) return

        renderWorker.submit(navigator.currentScreen)
        needRedraw = false
    }

    fun navigateTo(screen: Screen<ScreenElements>) {
        needRedraw = true
        navigator.navigateTo(screen)

        screen.onContentChanged = {
            if (navigator.currentScreen === screen) {
                needRedraw = true
                redrawIfNeeded()
            }
        }

        screen.onEnter()
        redrawIfNeeded()
    }

    //TODO: itt induljon el a renderelés és navigálás
    // az adott gombnak az onClick, stb. fgv-e indítja el, hogy hova megyünk

    fun init() = navigateTo(navigator.initialScreen)

    fun click(point: Point) {
        navigator.currentScreen.uiElements.iterator().forEach {
            if (point.x in it.x..(it.x + it.width) && point.y in it.y.. (it.y + it.height))
                it.onTouch()
        }
    }
}