package ui.screens

import graphics.Bitmap
import graphics.Canvas
import graphics.Font
import graphics.ImageLoader
import graphics.ImageProcessor
import hardware.dac.AlsaDAC
import io.ktor.utils.io.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.launch
import ui.Screen
import ui.elements.ButtonElement
import ui.elements.ImageElement
import ui.elements.ProgressBarElement
import ui.elements.TextElement
import ui.screens.dataclasses.NowPlayingScreenElements
import java.time.LocalTime

class NowPlayingScreen(font: Font, val alsaDAC: AlsaDAC) : Screen<NowPlayingScreenElements> {
    var timeSongIsAt: LocalTime = LocalTime.of(0,0,0)
    var songDuration: LocalTime = LocalTime.of(0,0, 0)
    // TODO: kell nekem ez egyáltalán? valszeg nem

    val ioScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    override var onContentChanged: (() -> Unit)? = null


    override val uiElements = NowPlayingScreenElements(
        songTitle = TextElement(
            "Title",
            120,
            30,
            156,
            16,
            isVisible = true,
            isEnabled = true,
            font,
            3
        ),
        songArtistName = TextElement(
            "Artist",
            120,
            46,
            156,
            16,
            isVisible = true,
            isEnabled = true,
            font,
            3
        ),
        songAlbumTitle = TextElement(
            "Album",
            120,
            62,
            156,
            16,
            isVisible = true,
            isEnabled = true,
            font,
            3
        ),
        songTime = TextElement(
            "${timeSongIsAt.minute}:${timeSongIsAt.second}/${songDuration.hour}:${songDuration.minute}",
            0,
            0,
            0,
            0,
            isVisible = false,
            isEnabled = false,
            font,
            3
        ),
        artistImage = ImageElement(
            Bitmap(90, 90, ByteArray(90 * 90)),
            10,
            9,
            90,
            90,
            isVisible = true,
            isEnabled = false
        ),
        playPauseButton = ButtonElement(
            content = ImageProcessor.toGrayscaleBitmap(
                ImageLoader.load(this::class.java.getResourceAsStream("/icons/nowplaying/playPause.bmp")!!)
            ),
            136,
            106,
            24,
            24,
            isVisible = true,
            isEnabled = true
        ),
        nextButton = ButtonElement(
            content = ImageProcessor.toGrayscaleBitmap(
                ImageLoader.load(this::class.java.getResourceAsStream("/icons/nowplaying/next.bmp")!!)
            ),
            199,
            106,
            24,
            24,
            isVisible = true,
            isEnabled = true
        ),
        prevButton = ButtonElement(
            content = ImageProcessor.toGrayscaleBitmap(
                ImageLoader.load(this::class.java.getResourceAsStream("/icons/nowplaying/prev.bmp")!!)
            ),
            73,
            106,
            24,
            24,
            isVisible = true,
            isEnabled = true
        ),
        volDownButton = ButtonElement(
            content = ImageProcessor.toGrayscaleBitmap(
                ImageLoader.load(this::class.java.getResourceAsStream("/icons/nowplaying/volDown.bmp")!!)
            ),
            10,
            106,
            24,
            24,
            isVisible = true,
            isEnabled = true
        ),
        volUpButton = ButtonElement(
            content = ImageProcessor.toGrayscaleBitmap(
                ImageLoader.load(this::class.java.getResourceAsStream("/icons/nowplaying/volUp.bmp")!!)
            ),
            262,
            106,
            24,
            24,
            isVisible = true,
            isEnabled = true
        ),
        progressBar = ProgressBarElement(
            0,
            108,
            296,
            108,
            isVisible = true,
            isEnabled = false,
            color = 3,
            progressPercent = 0
        ),
        likeButton = ButtonElement(
            content = ImageProcessor.toGrayscaleBitmap(
                ImageLoader.load(this::class.java.getResourceAsStream("/icons/nowplaying/hearth.bmp")!!)
            ),
            266,
            9,
            20,
            20,
            isVisible = true,
            isEnabled = true
        ),
    )

    init {
        uiElements.apply {
            volDownButton.onTouch = {
                ioScope.launch {
                    alsaDAC.setDigitalPlaybackVolumePercent(alsaDAC.getDigitalPlaybackVolumePercent() - 5)
                }
            }

            volUpButton.onTouch = {
                ioScope.launch {
                    alsaDAC.setDigitalPlaybackVolumePercent(alsaDAC.getDigitalPlaybackVolumePercent() + 5)
                }
            }
        }
    }

    /**
     * Draws the contents of Now Playing screen to the canvas.
     * */
    override fun render(canvas: Canvas) {
        uiElements.iterator().forEach { it.drawSelfOnCanvas(canvas) }
    }

    override fun onEnter() {
        fetchData()
        TODO("Not yet implemented")
    }

    override fun onLeave() {
        ioScope.coroutineContext.cancelChildren(CancellationException("Leaving home home screen"))
    }

    override fun whichElementTouchedAt(x: Int, y: Int) {
        TODO("Not yet implemented")
    }

    fun fetchData() {
        TODO("subsonic data loading")
    }
}