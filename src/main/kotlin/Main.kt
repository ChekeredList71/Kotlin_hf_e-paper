import com.pi4j.Pi4J
import com.pi4j.util.Console


fun main() {
    val pi4j = Pi4J.newAutoContext();

    val application = Application(pi4j)
    application.start()

}