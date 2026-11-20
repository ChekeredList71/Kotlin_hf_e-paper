import com.pi4j.Pi4J
import com.pi4j.util.Console
import Display
import java.lang.Thread.sleep


fun main() {
    val pi4j = Pi4J.newAutoContext();

    val application = Application(pi4j)
    application.start()

    val platforms = pi4j.platforms()
    val console = Console()

    console.box("Pi4J PLATFORMS")
    console.println()
    platforms.describe().print(System.out)
    console.println()

    while (true) {
        sleep(1000)
    }

}