import com.pi4j.context.Context
import java.lang.Thread.sleep
import kotlin.jvm.java

class Application(private val pi4jContext: Context) {
    // PÉÉÉÉTER AZ első fullResfresh az loadtemp = true!!!!!!
    val display = Display(pi4jContext)

    fun start() {
        with(display) {
            // szóval, az anomália a fullRefresh() loadTemp paraméterével kapcsolatban:
            // amikor normál init-et használok, és simán fullRefresh() -et (loadTemp = false) hívok meg,
            // akkor semmi sem jelenik meg.
            // csak akkor hajlandó működni normál init()-el, ha az első fullRefresh(loadTemp = true) call fut le.
            // utána a többi az onnantól mehet normálon: fullRefresh()
            // VISZONT ha initGrey() -el állítom be a képernyőt, akkor meg pont a loadTemp = true használata (akár egyszer is )
            // cseszi el a dolgokat, és konkrétan a grey RAM adatai nem töltődnek be.
            // Nem tudom miért, de elfogadom.
            // UPDATE: szóval a loadTemp=true-val beadott parameter ELVILEG nem csak hőmérsékletet tölt be,
            // HANEM AHHOZ TARTOZÓ waveform LUT-ot
            // UPDATE2: ITT ÍRJA a DOKSI (6.9 Waveform Setting searching mechanism), EMBER:
//            According to read temperature and display mode selection, search LUT in OTP from TR0 to TR35 in
//            sequence. The last match will be selected, then, the corresponding WS will be loaded in the LUT register
//            to drive the display.

            //init()
            initGrey()
            setFullWhite()
            fullRefresh()

            while (isBusy()) { sleep(100) }

            setFullBlack()
            fullRefresh()

            while (isBusy()) { sleep(100) }

            displayBMPFile(this::class.java.getResourceAsStream("/ghibli.bmp")!!)
            fullRefresh()

            while (isBusy()) { sleep(100) }
        }
    }

}