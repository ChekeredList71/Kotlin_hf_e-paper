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
import java.io.InputStream
import java.lang.Thread.sleep
import javax.imageio.ImageIO

private const val SCREEN_WIDTH = 128  // ez okkal van megcserélve
private const val SCREEN_HEIGHT = 296

class Display(pi4jContext: Context) {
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

    // GPIO in from screen
    private val screenBusy = pi4jContext.digitalInput<DigitalInputProvider>().create<DigitalInput>(GPIOPins.BUSY_PIN)

    /**
     * Screen SPI handler */
    private val screenData = pi4jContext.create(
        Spi.newConfigBuilder(pi4jContext)
            .id("screen-out")
            .bus(SpiBus.BUS_0)
            .chipSelect(SpiChipSelect.CS_0)
            .baud(10_000)  //TODO: test, if it's unstabel on a high freqency
            .mode(SpiMode.MODE_0)
            .build()
    )

    /**
     * touch I2C handler */
    private val touchData = pi4jContext.create(
        I2C.newConfigBuilder(pi4jContext)
            .id("touch-control")
            .bus(1)
            .device(0x48)
            .build()
    )

    /**
     * Send a command optionally with parameters to screen over SPI.
     * @param command HEX command to send
     * @param params optional parameters */
    fun sendCommand(command: Int, vararg params: Int) {
        // command
        commandDataSelect.low()
        screenData.write(command)

        // params
        if (params.isNotEmpty()) {
            commandDataSelect.high()
            params.forEach { screenData.write(it) }
        }

        commandDataSelect.low()
    }

    /**
     * Init the screen for BW operation. No grey shades.
     *
     * WARNING: the first fullRefresh() has to be called with loadTemp = true, or the screen won't do anything. */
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

        sendCommand(0x11, 0x03) // Data entry: Y incr, X incr, update on X direction

        setDisplayRAMWindow(0, SCREEN_WIDTH-1, 0, SCREEN_HEIGHT-1)

        sendCommand(0x21, 0x00, 0x80)  // Display update control

        setXRAMPosition(0)
        setYRAMPosition(0)

        while (isBusy()) {
            println("Screen busy after RAM set")
            sleep(10)
        }
    }

    /**
     * Init the screen for greyscale operation. 4 shades.
     *
     * WARNING: the first fullRefresh() has to be called with loadTemp = false, or the screen will only load the BW RAM,
     * and the grey RAM will be ignored. */
    fun initGrey() {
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

        sendCommand(0x74, 0x54)  //set analog block control
        sendCommand(0x7E, 0x3B)  //set digital block control

        sendCommand(0x01, 0x27, 0x01, 0x00)  // Driver output control

        sendCommand(0x11, 0x03) // Data entry: Y incr, X incr, update on X direction

        setDisplayRAMWindow(0, SCREEN_WIDTH-1, 0, SCREEN_HEIGHT-1)

        sendCommand(0x3C, 0x00)  // Border Waveform Control

        sendCommand(0x21, 0x00, 0x80)  // Display update control

        setXRAMPosition(0)
        setYRAMPosition(0)

        while (isBusy()) {
            println("Screen busy after RAM set")
            sleep(10)
        }

        loadLUT(LUTWaveForms.GRAY_4_LUT)
    }

    /**
     * Trigger a HW reset */
    private fun resetPin() {
        externalReset.high()
        sleep(20)
        externalReset.low()
        sleep(10)
        externalReset.high()
        sleep(20)
    }

    /**
     * Read BUSY GPIO PIN */
    fun isBusy() : Boolean {
        return screenBusy.isHigh
    }

    /**
     * Write LUT register, akármi is az
     * @param arr the LUT array
     * */
    private fun loadLUT(arr: IntArray) {
        // Write LUT register
        sendCommand(0x32, *arr.copyOfRange(0, 153))

        sendCommand(0x3f, arr[153])  // Option for LUT end
        sendCommand(0x03, arr[154])  // Gate Driving voltage Control
        sendCommand(0x04, *arr.copyOfRange(155, 158))  // Source Driving voltage Control, params: [VSH, VSH2, VSL]
        sendCommand(0x2C, arr[158])
    }

    /**
     * Set the screen size window for the RAM.
     * @param xStart beginning of the RAM window on X axis
     * @param xEnd end of the RAM window on X axis
     * @param yStart beginning of the RAM window on Y axis
     * @param yEnd end of the RAM window on Y axis */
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

    /**
     * Set RAM addr X position counter (cursor)
     * @param x new position */
    private fun setXRAMPosition(x: Int) {
        sendCommand(0x4E, x and 0xFF)
    }

    /**
     * Set RAM addr Y position counter (cursor)
     * @param y new position */
    private fun setYRAMPosition(y: Int) {
        sendCommand(0x4F,
            y and 0xFF,
            (y shr 8) and 0xFF
        )
    }

    /**
    * Turn the screen fully white */
    fun setFullWhite() {
        sendCommand(0x24, *IntArray(SCREEN_WIDTH / 8 * SCREEN_HEIGHT) { 0xFF })
    }

    fun setFullBlack() {
        sendCommand(0x24, *IntArray(SCREEN_WIDTH / 8 * SCREEN_HEIGHT) { 0x00 })
    }

    /**
     * Fully refresh the screen.
     *
     * Sets the operation steps for Master Activate signal. Loads temperature, if loadTemp is set.
     * Then executes Master Activate.
     *
     *  Set display update operations in order:
     *  Enable screen clock, load correct LUT for temp. (only on loadTemp = true), enable analog voltage,
     *  DISPLAY MODE 1, disable analog, disable clock.
     *  @param loadTemp use the internal sensor to measure the temperature, then select the matching waveform for driving
     *  the display, from the waveform LUT.
     *  (https://www.crystalfontz.com/controllers/uploaded/SSD1680.pdf#page=17)*/
    fun fullRefresh(loadTemp: Boolean = false) {
        // so IDK why, but I need to use 0xC7 if I want the screen to work in Greyscale mode...
        // With 0xF7 it doesn't load the BW RAM
        sendCommand(0x22, if (loadTemp) 0xF7 else 0xC7)
        sendCommand(0x20)
    }

    /**
     * Turn the screen fully white */
    fun partialRefresh() {

    }

    // Chat GPT generálása, de le tudom ennél jobban implementálni
//    fun initializeFullMode() {
//        reset()
//        initializeController()
//        loadFullLut()
//    }
//
//    fun initializePartialMode() {
//        reset()
//        initializeController()
//        loadPartialLut()
//        configurePartialMode()
//    }
//
//    fun refreshFull() {
//        sendCommand(0x22, 0xC7)
//        sendCommand(0x20)
//        waitUntilIdle()
//    }
//
//    fun refreshPartial() {
//        sendCommand(0x22, 0x0F)
//        sendCommand(0x20)
//        waitUntilIdle()
//    }

    fun startDeepSleep() {

    }

    /**
     * Display a BMP file.
     *
     * The function converts the pic to greyscale then sends it to RAM and executes Master activation. */
    fun displayBMPFile(file: InputStream) {
        val bitmap = ImageIO.read(file)

        try {
            check(bitmap.width == 296) {"width must be 296 pixels"}
            check(bitmap.height == 128) {"height must be 128 pixels"}
        } catch (e: IllegalStateException) {
            println("displayBPMFile: improper image dimensions: ${bitmap.width}*${bitmap.height}, no data written to RAM")
            e.printStackTrace()
            return
        }

        val ramBW = IntArray(SCREEN_WIDTH * SCREEN_HEIGHT / 8)
        val ramGrey = IntArray(SCREEN_WIDTH * SCREEN_HEIGHT / 8)

        for (x in 0 until SCREEN_HEIGHT) {
            for (y in 0 until SCREEN_WIDTH) {
                // image appears mirrored horizontally, IDK why, it should be something in the screen init...
                // but I kinda don't care anymore, so let's just mirror the image here and it'll work lol
                val color = bitmap.getRGB(SCREEN_HEIGHT -1 - x, y)

                // relative luminance from linear RGB, source: https://en.wikipedia.org/wiki/Relative_luminance
                // TODO: ezt tedd bele a design a szoftverfejlesztés színes részébe
                val brightness = (
                        (((color shr 16) and 0xFF) * 299 +
                                ((color shr 8) and 0xFF) * 587 +
                                (color and 0xFF) * 114)
                        ) / 1000

                val pixel = when {
                    brightness < 64 -> 0
                    brightness < 128 -> 2
                    brightness < 192 -> 1
                    else -> 3
                }

                // index of a pixel, when all pixels are lined up left to right, top to bottom
                val pixelIndex = x * SCREEN_WIDTH + y

                // RAM index of a byte, in which the previous pixel belongs to
                val byteIndex = pixelIndex shr 3  // eqv. with div by 2^3

                // the position of the current pixel in byte (how manyeth bit in a RAM byte)
                val bitPosition = 7 - (pixelIndex and 7)  // eqv. with % 8

                // put upper (MSB) bit in BW RAM
                ramBW[byteIndex] = (
                        ramBW[byteIndex] or
                                (((pixel shr 1) and 1) shl bitPosition)
                        )

                // put lower (LSB) bit in grey RAM
                ramGrey[byteIndex] = (
                        ramGrey[byteIndex] or
                                ((pixel and 1) shl bitPosition)
                        )
            }
        }

        bitmap.flush()

        sendCommand(0x24)
        commandDataSelect.high()
        for (byte in ramBW) {
            screenData.write(byte)
        }
        commandDataSelect.low()

        while (isBusy()) {
            sleep(100)
        }

        sendCommand(0x26)
        commandDataSelect.high()
        for (byte in ramGrey) {
            screenData.write(byte)
        }
        commandDataSelect.low()
    }
}

private object GPIOPins {
    /** Screen BUSY signal */
    const val BUSY_PIN = 24

    /** Screen DATA / COMMAND mode selector
     *
     * LOW: COMMAND
     *
     * HIGH: DATA */
    const val DC_PIN = 25

    /** Screen external reset
     *
     * LOW active */
    const val ERST_PIN = 17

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

private object LUTWaveForms {
    // Source: https://github.com/waveshareteam/Touch_e-Paper_HAT/blob/main/c/lib/EPD/EPD_2in9_V2.c
    val REFRESH_PARTIAL = intArrayOf(
        0x0,0x40,0x0,0x0,0x0,0x0,0x0,0x0,0x0,0x0,0x0,0x0,
        0x80,0x80,0x0,0x0,0x0,0x0,0x0,0x0,0x0,0x0,0x0,0x0,
        0x40,0x40,0x0,0x0,0x0,0x0,0x0,0x0,0x0,0x0,0x0,0x0,
        0x0,0x80,0x0,0x0,0x0,0x0,0x0,0x0,0x0,0x0,0x0,0x0,
        0x0,0x0,0x0,0x0,0x0,0x0,0x0,0x0,0x0,0x0,0x0,0x0,
        0x0A,0x0,0x0,0x0,0x0,0x0,0x0,
        0x1,0x0,0x0,0x0,0x0,0x0,0x0,
        0x1,0x0,0x0,0x0,0x0,0x0,0x0,
        0x0,0x0,0x0,0x0,0x0,0x0,0x0,
        0x0,0x0,0x0,0x0,0x0,0x0,0x0,
        0x0,0x0,0x0,0x0,0x0,0x0,0x0,
        0x0,0x0,0x0,0x0,0x0,0x0,0x0,
        0x0,0x0,0x0,0x0,0x0,0x0,0x0,
        0x0,0x0,0x0,0x0,0x0,0x0,0x0,
        0x0,0x0,0x0,0x0,0x0,0x0,0x0,
        0x0,0x0,0x0,0x0,0x0,0x0,0x0,
        0x0,0x0,0x0,0x0,0x0,0x0,0x0,
        0x22,0x22,0x22,0x22,0x22,0x22,0x0,0x0,0x0,
        0x22,0x17,0x41,0xB0,0x32,0x36
    )

    val REFRESH_FULL = intArrayOf(
        0x90,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	//VS L0	1.00S
        0x60,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	//VS L1
        0x90,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	//VS L2
        0x60,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	//VS L3
        0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	//VS L4
        0x19,	0x19,	0x00,	0x00,	0x00,	0x00,	0x00,						//TP, SR, RP of Group0
        0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,						//TP, SR, RP of Group1
        0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,						//TP, SR, RP of Group2
        0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,						//TP, SR, RP of Group3
        0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,						//TP, SR, RP of Group4
        0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,						//TP, SR, RP of Group5
        0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,						//TP, SR, RP of Group6
        0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,						//TP, SR, RP of Group7
        0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,						//TP, SR, RP of Group8
        0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,						//TP, SR, RP of Group9
        0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,						//TP, SR, RP of Group10
        0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,						//TP, SR, RP of Group11
        0x24,	0x42,	0x22,	0x22,	0x23,	0x32,	0x00,	0x00,	0x00,				//FR, XON
        0x22,	0x17,	0x41,	0xAE,	0x32,	0x38,							//EOPT VGH VSH1 VSH2 VSL VCOM
    )

    val GRAY_4_LUT = intArrayOf(
        0x00,	0x60,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	//VS L0	 //2.28s
        0x20,	0x60,	0x10,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	//VS L1
        0x28,	0x60,	0x14,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	//VS L2
        0x2A,	0x60,	0x15,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	//VS L3
        0x00,	0x90,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	//VS L4
        0x00,	0x02,	0x00,	0x05,	0x14,	0x00,	0x00,						//TP, SR, RP of Group0
        0x1E,	0x1E,	0x00,	0x00,	0x00,	0x00,	0x01,						//TP, SR, RP of Group1
        0x00,	0x02,	0x00,	0x05,	0x14,	0x00,	0x00,						//TP, SR, RP of Group2
        0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,						//TP, SR, RP of Group3
        0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,						//TP, SR, RP of Group4
        0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,						//TP, SR, RP of Group5
        0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,						//TP, SR, RP of Group6
        0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,						//TP, SR, RP of Group7
        0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,						//TP, SR, RP of Group8
        0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,						//TP, SR, RP of Group9
        0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,						//TP, SR, RP of Group10
        0x00,	0x00,	0x00,	0x00,	0x00,	0x00,	0x00,						//TP, SR, RP of Group11
        0x24,	0x22,	0x22,	0x22,	0x23,	0x32,	0x00,	0x00,	0x00,				//FR, XON
        0x22,	0x17,	0x41,	0xAE,	0x32,	0x28,							//EOPT VGH VSH1 VSH2 VSL VCOM
    )
}