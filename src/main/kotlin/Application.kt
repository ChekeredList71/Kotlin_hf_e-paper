import com.pi4j.context.Context
import hardware.display.SSD1680Display
import framebuffer.SSD1680FrameBuffer
import graphics.Canvas
import graphics.Font
import graphics.Renderer
import ui.NowPlayingScreen
import java.lang.Thread.sleep

class Application(private val pi4jContext: Context) {
    val display = SSD1680Display(pi4jContext)
    val font = Font.load(this::class.java.getResourceAsStream("/Terminus.ttf")!!, 16)
    val frameBuf = SSD1680FrameBuffer()
    val canvas = Canvas(296, 128)
    val renderer = Renderer(canvas, frameBuf, display)

    fun start() {
        display.init()

//        val nowPlaying = NowPlayingScreen(font)
//        renderer.render(nowPlaying)

        //display.displayBMPFile(this::class.java.getResourceAsStream("/black.bmp")!!)
        display.setFullBlack()
        display.fullRefresh()
        while (display.isBusy()) {sleep(100)}
    }

}