package ui.screens

import dev.zt64.subsonic.api.model.AlbumListType
import framebuffer.FrameBuffer
import graphics.Bitmap
import graphics.Canvas
import graphics.Font
import graphics.ImageLoader
import graphics.ImageProcessor
import graphics.UIController
import io.ktor.utils.io.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.launch
import music.AudioPlayer
import musicStreaming.Subsonic
import ui.Screen
import ui.elements.ButtonElement
import ui.elements.LineElement
import ui.elements.ReleaseElement
import ui.screens.dataclasses.HomeScreenElements

class HomeScreen(font: Font, val subSonicClient: Subsonic) : Screen<HomeScreenElements> {
    val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    override var onContentChanged: (() -> Unit)? = null

    override val uiElements = HomeScreenElements(
        recommended1 = ReleaseElement(
            10,
            9,
            66,
            90,
            isVisible = false,  // TODO: majd betöltés és adatkitoltes után az onenter ezt átcsapja
            isEnabled = true,
            content = null,
            cover = Bitmap(66, 66, ByteArray(66*66)),
            font,
            3
        ),
        recommended2 = ReleaseElement(
            100,
            9,
            66,
            90,
            isVisible = false,  // TODO: majd betöltés és adatkitoltes után az onenter ezt átcsapja
            isEnabled = true,
            content = null,
            cover = Bitmap(66, 66, ByteArray(66*66)),
            font,
            3
        ),
        recommended3 = ReleaseElement(
            190,
            9,
            66,
            90,
            isVisible = false,  // TODO: majd betöltés és adatkitoltes után az onenter ezt átcsapja
            isEnabled = true,
            content = null,
            cover = Bitmap(66, 66, ByteArray(66*66)),
            font,
            3
        ),
        bottomLine = LineElement(
            0,
            108,
            266,
            108,
            isVisible = true,
            isEnabled = false,
            3
        ),
        moveLeft = ButtonElement(
            ImageProcessor.toGrayscaleBitmap(
                ImageLoader.load(this::class.java.getResourceAsStream("/icons/home/moveLeft.bmp")!!)
            ),
            10,
            106,
            24,
            24,
            isVisible = true,
            isEnabled = true
        ),
        toAlbums = ButtonElement(
            ImageProcessor.toGrayscaleBitmap(
                ImageLoader.load(this::class.java.getResourceAsStream("/icons/home/albums.bmp")!!)
            ),
            86,
            108,
            20,
            20,
            isVisible = true,
            isEnabled = true
        ),
        toTracks = ButtonElement(
            ImageProcessor.toGrayscaleBitmap(
                ImageLoader.load(this::class.java.getResourceAsStream("/icons/home/tracks.bmp")!!)
            ),
            159,
            108,
            20,
            20,
            isVisible = true,
            isEnabled = true
        ),
        moveRight = ButtonElement(
            ImageProcessor.toGrayscaleBitmap(
                ImageLoader.load(this::class.java.getResourceAsStream("/icons/home/moveRight.bmp")!!)
            ),
            232,
            106,
            24,
            24,
            isVisible = true,
            isEnabled = true
        ),
        sideLine = LineElement(266,
            0,
            266,
            128,
            isVisible = true,
            isEnabled = false,
            3  //TODO: EPAPER.BLACK és társai enumokat bevezetni
        ),
        toArtists = ButtonElement(
            ImageProcessor.toGrayscaleBitmap(
                ImageLoader.load(this::class.java.getResourceAsStream("/icons/home/artists.bmp")!!)
            ),
            271,
            10,
            20,
            20,
            isVisible = true,
            isEnabled = true
        ),
        search = ButtonElement(
            ImageProcessor.toGrayscaleBitmap(
                ImageLoader.load(this::class.java.getResourceAsStream("/icons/home/search.bmp")!!)
            ),
            271,
            54,
            20,
            20,
            isVisible = true,
            isEnabled = true
        ),
        settings = ButtonElement(
            ImageProcessor.toGrayscaleBitmap(
                ImageLoader.load(this::class.java.getResourceAsStream("/icons/home/settings.bmp")!!)
            ),
            271,
            98,
            20,
            20,
            isVisible = true,
            isEnabled = true
        )
    )

    // FIXME: ezt nagyon rossz, fogy az idő, tudom, rossz, bocsánat
    val mpvTemporary = AudioPlayer()
    init {
        uiElements.recommended1.onTouch = {
            uiElements.recommended1.content?.let {
                mpvTemporary.play(subSonicClient.getStreamUrl(
                    it.id
                ))
            }
        }

        uiElements.recommended2.onTouch = {
            uiElements.recommended2.content?.let {
                mpvTemporary.play(subSonicClient.getStreamUrl(
                    it.id
                ))
            }
        }

        uiElements.recommended3.onTouch = {
            uiElements.recommended3.content?.let {
                mpvTemporary.play(subSonicClient.getStreamUrl(
                    it.id
                ))
            }
        }
    }

    override fun render(canvas: Canvas) {
        uiElements.iterator().forEach { it.drawSelfOnCanvas(canvas) }
    }

    override fun onEnter() {
        ioScope.launch {
            val releaseElements = uiElements.iterator().asSequence().filter { it is ReleaseElement }.toList()
            //val randomSongs = subSonicClient.getAlbumsID3(AlbumListType.Random, releaseElements.size, 0)
            val randomSongs = subSonicClient.getRandomSongs(3)

            for ((i, randomSong) in randomSongs.withIndex()) {
                randomSong.coverArtId?.let {
                    (releaseElements[i] as ReleaseElement).cover = ImageProcessor.grayScaleAndCropTo(
                        ImageLoader.loadSubsonicCover(subSonicClient,it),
                        66, 66
                    )
                }
                (releaseElements[i] as ReleaseElement).apply {
                    isVisible = true
                    content = randomSong
                }
            }
            onContentChanged?.invoke()
        }
    }

    override fun onLeave() {
        ioScope.coroutineContext.cancelChildren(CancellationException("Leaving home home screen"))
    }

    override fun whichElementTouchedAt(x: Int, y: Int) {
        TODO("Not yet implemented")
    }

    private fun fetchData() {
        val releases = uiElements.iterator()
    }

}