import com.pi4j.context.Context
import hardware.display.SSD1680Display
import framebuffer.SSD1680FrameBuffer
import graphics.Canvas
import graphics.Font
import graphics.Navigator
import graphics.RenderWorker
import graphics.Renderer
import graphics.UIController
import hardware.dac.AlsaDAC
import musicStreaming.Subsonic
import ui.screens.HomeScreen
import java.util.concurrent.CountDownLatch

class Application(pi4jContext: Context) {
    val dac = AlsaDAC(1)
    val display = SSD1680Display(pi4jContext)
    val font = Font.load(this::class.java.getResourceAsStream("/JetBrainsMonoNL-Regular.ttf")!!, 16)
    val frameBuf = SSD1680FrameBuffer()

    val client = Subsonic()

    val canvas = Canvas(296, 128)

    val homeScreen = HomeScreen(font, client)

    val uiController = UIController(
        RenderWorker(Renderer(canvas, frameBuf, display)),
        Navigator(homeScreen)
    )


    fun start() {
        display.init()
        display.touchInit()

        display.onTouchEvent = { point ->
            uiController.click(point)
        }

        display.allowTouch(true)

        uiController.init()

        CountDownLatch(1).await()
    }
}