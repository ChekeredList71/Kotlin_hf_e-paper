package ui.screens.dataclasses

import ui.UIElement
import ui.elements.ButtonElement
import ui.elements.ImageElement
import ui.elements.ProgressBarElement
import ui.elements.TextElement

data class NowPlayingScreenElements (
    var songTitle: TextElement,
    var songArtistName: TextElement,
    var songAlbumTitle: TextElement,

    var songTime: TextElement,

    var artistImage: ImageElement,

    val playPauseButton: ButtonElement,
    val nextButton: ButtonElement,
    val prevButton: ButtonElement,
    val volDownButton: ButtonElement,
    val volUpButton: ButtonElement,
    val progressBar: ProgressBarElement,
    val likeButton: ButtonElement,
): ScreenElements {
    override operator fun iterator(): Iterator<UIElement> =
        listOf(
            songTitle,
            songArtistName,
            songAlbumTitle,
            songTime,
            artistImage,
            playPauseButton,
            nextButton,
            prevButton,
            volDownButton,
            volUpButton,
            likeButton,
        ).iterator()
}