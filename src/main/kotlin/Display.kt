import com.pi4j.context.Context
import com.pi4j.io.gpio.digital.DigitalInput
import com.pi4j.io.gpio.digital.DigitalInputProvider
import com.pi4j.io.gpio.digital.DigitalOutput
import com.pi4j.io.gpio.digital.DigitalOutputProvider
import com.pi4j.io.i2c.I2C
import com.pi4j.io.spi.Spi
import com.pi4j.io.spi.SpiBus
import com.pi4j.io.spi.SpiChipSelect
import com.pi4j.io.spi.SpiMode
import java.lang.Thread.sleep

private const val SCREEN_WIDTH = 128  // ez okkal van megcserélve
private const val SCREEN_HEIGHT = 296

private object GPIOPins {
    /** Screen BUSY signal */
    const val BUSY_PIN = 24

    /** Screen DATA / COMMAND mode selector
     *
     * LOW: COMMAND
     *
     * HIGH: DATA */
    const val DC_PIN = 25

    /** Chip select
     *
     * SPI chip selection, HIGH active */
    const val CS_PIN = 8

    /** Screen external reset
     *
     * LOW active */
    const val ERST_PIN = 17

    /** Screen DATA IN
     *
     * SPI MOSI */
    const val DIN_PIN = 10  // NOT GPIO, already added in screenData

    /** Screen SPI clock */
    const val CLK_PIN = 11  // NOT GPIO, already added in screenData

    /** Touch enable signal
     *
     * HIGH active */
    const val EN_PIN = 23

    /** Touch screen I2C DATA config */
    const val TOUCH_SDA_PIN = 2

    /** Touch controller I2C CLK pin */
    const val TOUCH_SCL_PIN = 3

    /** Touch interrupt pin */
    const val TOUCH_INT = 27

    /** Touch reset pin */
    const val TOUCH_RST = 22
}

class Display(private val pi4jContext: Context) {
    // GPIO out to screen
    private val commandDataSelect =
        pi4jContext.digitalOutput<DigitalOutputProvider>().create<DigitalOutput>(GPIOPins.DC_PIN)
    private val externalReset =
        pi4jContext.digitalOutput<DigitalOutputProvider>().create<DigitalOutput>(GPIOPins.ERST_PIN)
    private val touchInterrupt =
        pi4jContext.digitalOutput<DigitalOutputProvider>().create<DigitalOutput>(GPIOPins.TOUCH_INT)
    private val touchReset =
        pi4jContext.digitalOutput<DigitalOutputProvider>().create<DigitalOutput>(GPIOPins.TOUCH_RST)
    private val touchEnable = pi4jContext.digitalOutput<DigitalOutputProvider>().create<DigitalOutput>(GPIOPins.EN_PIN)
    //private val chipSelect = pi4jContext.digitalOutput<DigitalOutputProvider>().create<DigitalOutput>(GPIOPins.CS_PIN)

    // GPIO in from screen
    private val screenBusy = pi4jContext.digitalInput<DigitalInputProvider>().create<DigitalInput>(GPIOPins.BUSY_PIN)

    // Screen SPI
    private val screenData = pi4jContext.create(
        Spi.newConfigBuilder(pi4jContext)
            .id("screen-out")
            .bus(SpiBus.BUS_0)
            .chipSelect(SpiChipSelect.CS_0)
            .baud(10_000)  //TODO: test, if it's unstabel on a high freqency
            .mode(SpiMode.MODE_0)
            .build()
    )

    // touch I2C
    private val touchData = pi4jContext.create(
        I2C.newConfigBuilder(pi4jContext)
            .id("touch-control")
            .bus(1)
            .device(0x48)
            .build()
    )


    private fun resetPin() {
        externalReset.high()
        sleep(20)
        externalReset.low()
        sleep(10)
        externalReset.high()
        sleep(20)
    }

    // set the screen size window in the ram
    private fun setDisplayRAMWindow(xStart: Int, xEnd: Int, yStart: Int, yEnd: Int) {
        // set X window size
        sendCommand(0x44,
            (xStart shr 3),
            (xEnd shr 3)
        )

        // set Y window size
        sendCommand(0x45,
            (yStart and 0xFF),
            (yStart shr 8),
            (yEnd and 0xFF),
            (yEnd shr 8)
        )
    }

    private fun setXRAM(x: Int) {
        sendCommand(0x4E, x and 0xFF)
    }

    private fun setYRAM(y: Int) {
        sendCommand(0x4F,
            y and 0xFF,
            (y shr 8) and 0xFF
        )
    }

    fun init() {
        resetPin()
        while (isBusy()) {
            println("Screen busy after reset pin")
            sleep(10)
        }

        sendCommand(0x12)  // software reset
        while (isBusy()) {
            println("Screen busy after 0x12")
            sleep(10)
        }

        sendCommand(0x01, 0x27, 0x01, 0x00)  // Driver output control

        sendCommand(0x11, 0x03) // Data entry: Y incr, X incr, update on Y direction

        // TODO: cser
        setDisplayRAMWindow(0, SCREEN_WIDTH-1, 0, SCREEN_HEIGHT-1)

        sendCommand(0x21, 0x00, 0x80)  // Display update control

        setXRAM(0)
        setYRAM(0)

        while (isBusy()) {
            println("Screen busy after RAM set")
            sleep(10)
        }

    }

    fun isBusy() : Boolean {
        return screenBusy.isHigh
    }

    // command with optional parameters
    fun sendCommand(command: Int, vararg params: Int) {
        // command
        commandDataSelect.low()
        screenData.write(command)

        // params
        commandDataSelect.high()
        params.forEach { screenData.write(it) }

        commandDataSelect.low()
    }


    fun refresh() {

    }

    fun setFullWhite() {
        sendCommand(0x24, *IntArray(SCREEN_WIDTH / 8 * SCREEN_HEIGHT) { 0xFF })
    }

    fun setFullBlack() {
        sendCommand(0x24, *IntArray(SCREEN_WIDTH / 8 * SCREEN_HEIGHT) { 0x00 })
    }

    fun turnOnDisplay() {
        sendCommand(0x22, 0xF7)
        sendCommand(0x20)
    }

    fun startDeepSleep() {

    }
}