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
import java.util.concurrent.TimeUnit

private const val SCREEN_WIDTH = 256
private const val SCREEN_HEIGHT = 128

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


    fun init() {
        // set default signals
        externalReset.high()
        touchReset.high()
        commandDataSelect.low()  // LOW: command mode
        touchInterrupt.low()
        touchEnable.low()

        // reset signals
        externalReset.pulse(10, TimeUnit.MILLISECONDS)
        touchReset.pulse(10, TimeUnit.MILLISECONDS)

        // screen software reset
        screenData.write(0x12)

        for (i in 0..100) {
            println("Software reset: ${screenBusy.pull().value}")
            sleep(100)
        }

        // Driver output control whatever (see: page 19 https://files.waveshare.com/upload/7/79/2.9inch-e-paper-v2-specification.pdf)
        commandDataSelect.low()
        screenData.write(0x01)
        //TODO: MÉGIS MIÉRT AKARJA A DOKUMENTÁCIÓ,
        // HOGY FUTTASSAK EGY 3 BYTE PARAMÉTERÚ PARACSOT, DE CSAK AZ 1. PARAMÉTERE COMMAND HIGH, TÖBBI COMMAND LOW????????
        // Ezek hülyék???
        commandDataSelect.high()
        screenData.write(0X27, 0x01, 0x00)

        // "Dara entry sequence setting" ja írni se tudtok bazdmeg
        commandDataSelect.low()
        screenData.write(0x03)
        commandDataSelect.high()
        screenData.write(0x011)  // X increment, Y increment, X address counter increse
        // TODO: talán ide mégis y increment kell, mert y a width és x a height?

        // RAM window (screen size?) setting
        // X RAM start and end
        commandDataSelect.low()
        screenData.write(0x44)
        commandDataSelect.high()
        screenData.write(0x00, 0x10)  // start: 0, end: 16 (16*8 = 128)
        // Y RAM start and end
        commandDataSelect.low()
        screenData.write(0x45)
        commandDataSelect.high()
        screenData.write(0x00, 0x00, 0x25, 0x00)  // start: 0, end: 37 (37*8 = 296)

        // set temperature
        commandDataSelect.low()
        screenData.write(0x1A)
        commandDataSelect.high()
        screenData.write(0x190)

        // Display Update control 2 (olyan jó, hogy egy második epizódot is kiadtak)
        // Display Update Sequence Option: Enable the stage for Master Activation (akármi is az)
        commandDataSelect.low()
        screenData.write(0x22)
        commandDataSelect.high()
        screenData.write(0xB1)  // itt a doksi 0xB1 -et ír, de nem akarok hőmérsékletet állítgatni, szóval legyen már ez is jó

        // MASTER ACTIVATION
        commandDataSelect.low()
        screenData.write(0x20)

        for (i in 0..100) {
            println("Master act: ${screenBusy.pull().value}")
            sleep(100)
        }

    }

    fun isBusy() {

    }

    // command with parameters
    fun sendCommand(payload: ByteArray) {

    }

    // command without param
    fun sendCommand(singleCommand: Byte) {

    }

    fun refresh() {

    }

    fun setFullWhite() {
        // set RAM X to 0
        commandDataSelect.low()
        screenData.write(0x4e)
        commandDataSelect.high()
        screenData.write(0x00)

        // set RAM Y to 0
        commandDataSelect.low()
        screenData.write(0x4f)
        commandDataSelect.high()
        screenData.write(0x00, 0x00)

        // run command 0x24 for black and white register selection
        commandDataSelect.low()
        screenData.write(0x24)

        // start writing data
        commandDataSelect.high()
        for (i in 0..< SCREEN_HEIGHT*SCREEN_WIDTH)  // ONE BIT
                screenData.write(0x0)


        // set RAM X to 0
        commandDataSelect.low()
        screenData.write(0x4e)
        commandDataSelect.high()
        screenData.write(0x00)

        // set RAM Y to 0
        commandDataSelect.low()
        screenData.write(0x4f)
        commandDataSelect.high()
        screenData.write(0x00, 0x00)

        // Display update sequence
        // TODO: rájonni, hogy miért 0xC7
        commandDataSelect.low()
        screenData.write(0x22)
        commandDataSelect.high()
        screenData.write(0xC7)

        // MASTER ACTIVATION
        commandDataSelect.low()
        screenData.write(0x20)

        for (i in 0..100) {
            println("Master act: ${screenBusy.pull().value}")
            sleep(100)
        }
    }

    fun setFullBlack() {

    }

    fun startDeepSleep() {

    }
}