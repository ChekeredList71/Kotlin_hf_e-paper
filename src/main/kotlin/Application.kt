import com.pi4j.context.Context

class Application(private val pi4jContext: Context) {
    val display = Display(pi4jContext)

    fun start() {
        display.init()
        display.setFullBlack()
        display.turnOnDisplay()
    }

}