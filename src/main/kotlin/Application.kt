import com.pi4j.context.Context
import java.lang.Thread.sleep
import kotlin.jvm.java

class Application(private val pi4jContext: Context) {
    // PÉÉÉÉTER AZ első fullResfresh az loadtemp = true!!!!!!
    val display = Display(pi4jContext)

    fun start() {
        display.init()
        display.setFullWhite()
        display.fullRefresh(loadTemp = true)

        while (display.isBusy()) { sleep(100) }

        display.displayBMPFile(this::class.java.getResourceAsStream("/gradient.bmp")!!)

        display.fullRefresh()

//        display.setFullWhite()
//        display.fullRefresh()

        while (display.isBusy()) { sleep(100) }
    }

}