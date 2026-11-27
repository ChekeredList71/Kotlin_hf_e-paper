import com.pi4j.Pi4J
import com.pi4j.util.Console
import graphics.Canvas


fun main() {
//    val pi4j = Pi4J.newAutoContext();
//
//    val application = Application(pi4j)
//    application.start()

    val canvas = Canvas(296, 128)

    canvas.clear(3)

    canvas.drawPixel(10, 5, 0)

    println(canvas.getPixel(10, 5)) // 0
    println(canvas.getPixel(0, 0))  // 3

}