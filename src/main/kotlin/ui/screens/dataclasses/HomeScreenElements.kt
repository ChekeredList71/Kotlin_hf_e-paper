package ui.screens.dataclasses

import ui.UIElement
import ui.elements.ButtonElement
import ui.elements.LineElement
import ui.elements.ReleaseElement
import javax.sound.sampled.Line

data class HomeScreenElements(
    val recommended1: ReleaseElement,
    val recommended2: ReleaseElement,
    val recommended3: ReleaseElement,
    val bottomLine: LineElement,
    val moveLeft: ButtonElement,
    val toAlbums: ButtonElement,
    val toTracks: ButtonElement,
    val moveRight: ButtonElement,
    val sideLine: LineElement,
    val toArtists: ButtonElement,
    val search: ButtonElement,
    val settings: ButtonElement,
): ScreenElements {
    override fun iterator(): Iterator<UIElement> =
        listOf(
            recommended1,
            recommended2,
            recommended3,
            bottomLine,
            moveLeft,
            toAlbums,
            toTracks,
            moveRight,
            sideLine,
            toArtists,
            search,
            settings,
        ).iterator()

}