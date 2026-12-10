import com.pi4j.context.Context
import hardware.display.SSD1680Display
import framebuffer.SSD1680FrameBuffer
import graphics.Canvas
import graphics.Font
import graphics.Renderer
import hardware.dac.AlsaDAC
import musicStreaming.Subsonic
import ui.screens.NowPlayingScreen
import java.lang.Thread.sleep

class Application(pi4jContext: Context) {
    val display = SSD1680Display(pi4jContext)
    val font = Font.load(this::class.java.getResourceAsStream("/JetBrainsMonoNL-Regular.ttf")!!, 16)
    val frameBuf = SSD1680FrameBuffer()
    val canvas = Canvas(296, 128)
    val renderer = Renderer(canvas, frameBuf, display)
    val client = Subsonic()

    fun start() {
        display.init()

        val nowPlaying = NowPlayingScreen(font)
        renderer.render(nowPlaying)


//        display.touchInit()
//        display.allowTouch(true)
//        println(display.readTouchICFirmwareVersion())
//        println("Touch EN pin state: ${display.isTouchingAllowed()}")
//
//        while (true) {
//            println(display.getTouchCoordinates().contentToString())
//
//            sleep(50)
//        }

//        val dac = AlsaDAC(1)
//
//        runBlocking {
//            dac.setDigitalPlaybackVolumePercent(50)
//            println(dac.getDigitalPlaybackVolumePercent())
//
//            client.ping()
//        }
    }

}