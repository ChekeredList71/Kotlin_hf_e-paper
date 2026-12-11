package hardware.display

import com.pi4j.context.Context
import com.pi4j.io.gpio.digital.DigitalInput
import com.pi4j.io.gpio.digital.DigitalInputProvider
import com.pi4j.io.gpio.digital.DigitalOutput
import com.pi4j.io.gpio.digital.DigitalOutputProvider
import com.pi4j.io.gpio.digital.DigitalState
import com.pi4j.io.gpio.digital.DigitalStateChangeListener
import com.pi4j.io.i2c.I2C
import com.pi4j.io.spi.Spi
import com.pi4j.io.spi.SpiBus
import com.pi4j.io.spi.SpiChipSelect
import com.pi4j.io.spi.SpiMode
import framebuffer.SSD1680FrameBuffer
import java.awt.Point
import java.lang.Thread.sleep

class SSD1680Display(pi4jContext: Context) : Display<SSD1680FrameBuffer> {
    override val width = 296
    override val height = 128

    var onTouchEvent: ((Point) -> Unit)? = null

    // GPIO out to screen
    private val commandDataSelect =
        pi4jContext.digitalOutput<DigitalOutputProvider>().create<DigitalOutput>(GPIOPins.DC_PIN)
    private val externalReset =
        pi4jContext.digitalOutput<DigitalOutputProvider>().create<DigitalOutput>(GPIOPins.ERST_PIN)
    private val touchReset =
        pi4jContext.digitalOutput<DigitalOutputProvider>().create<DigitalOutput>(GPIOPins.TOUCH_RST)
    private val touchEnable = pi4jContext.digitalOutput<DigitalOutputProvider>().create<DigitalOutput>(GPIOPins.EN_PIN)

    // GPIO in from screen
    private val screenBusy = pi4jContext.digitalInput<DigitalInputProvider>().create<DigitalInput>(GPIOPins.BUSY_PIN)
    private val touchInterrupt =
        pi4jContext.digitalInput<DigitalInputProvider>().create<DigitalInput>(GPIOPins.TOUCH_INT)

    /**
     * Screen SPI handler */
    private val screenData = pi4jContext.create(
        Spi.newConfigBuilder(pi4jContext)
            .id("screen-out")
            .bus(SpiBus.BUS_0)
            .chipSelect(SpiChipSelect.CS_0)
            .baud(10_000)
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
    private fun sendCommand(command: Int, vararg params: Int) {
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
     * Init the screen for greyscale operation. 4 shades.
     *
     * WARNING: the first fullRefresh() has to be called with loadTemp = false, or the screen will only load the BW RAM,
     * and the grey RAM will be ignored. */
    override fun init() {
        hardwareReset()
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

        setDisplayRAMWindow(0, height - 1, 0, width - 1)

        sendCommand(0x3C, 0x00)  // Border Waveform Control

        sendCommand(0x21, 0x00, 0x80)  // display.Display update control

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
    override fun hardwareReset() {
        externalReset.high()
        sleep(20)
        externalReset.low()
        sleep(10)
        externalReset.high()
        sleep(20)
    }

    /**
     * Read BUSY GPIO PIN */
    override fun isBusy(): Boolean {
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
        sendCommand(
            0x44,
            (xStart shr 3),
            (xEnd shr 3)
        )

        // set Y window size
        sendCommand(
            0x45,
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
        sendCommand(
            0x4F,
            y and 0xFF,
            (y shr 8) and 0xFF
        )
    }

    /**
     * Turn the screen fully white */
    override fun setFullWhite() {
        sendCommand(0x24, *IntArray(height / 8 * width) { 0x00 })
        sendCommand(0x26, *IntArray(height / 8 * width) { 0x00 })
    }

    /**
     * Turn the screen fully black */
    override fun setFullBlack() {
        sendCommand(0x24, *IntArray(height / 8 * width) { 0xFF })
        sendCommand(0x26, *IntArray(height / 8 * width) { 0XFF })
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
    override fun fullRefresh(loadTemp: Boolean) {
        // so IDK why, but I need to use 0xC7 if I want the screen to work in Greyscale mode...
        // With 0xF7 it doesn't load the BW RAM
        sendCommand(0x22, if (loadTemp) 0xF7 else 0xC7)
        sendCommand(0x20)
    }

    override fun displayFrameBuffer(frameBuffer: SSD1680FrameBuffer) {
        val ramBW = frameBuffer.getRAMBW()
        val ramGrey = frameBuffer.getRAMGrey()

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

    /**
     * Reads firmware version form the screen. Was only used for testing. */
    fun readTouchICFirmwareVersion(): String {
        val buf = ByteArray(4)
        touchData.readRegister(0x000A, buf, 4)
        return "IC: ${buf[0].toHexString()} ${buf[1].toHexString()}, Firmware: ${buf[2].toHexString()} ${buf[3].toHexString()}"
    }
    
    /**
     * Initialize the touch controller. The init sequence is just a HW reset.
     * */
    override fun touchInit() {
        touchHWReset()
        touchInterrupt.addListener({ event ->
            if (event.state() == DigitalState.HIGH && getTouchCoordinates().isNotEmpty())
                onTouchEvent?.invoke(getTouchCoordinates()[0])  //FIXME: gyors és vacak áthidalás. Nincs jobb ötlet
        })
    }
    
    /**
     * Hardware reset the screen.
     * */
    override fun touchHWReset() {
        touchReset.high()
        sleep(100)
        touchReset.low()
        sleep(100)
        touchReset.high()
        sleep(100)
    }
    
    /**
     * Read touch interrupt pulse sent from the screen on a touch event.
     * It only sends a pulse, the signal doesn't stay up (IDK why).
     * */
    override fun isTouchInterruptActive(): Boolean {
        return touchInterrupt.isLow // interrupt jel low active (annak tűnik, nem tudom miért)
    }

    override fun allowTouch(enabled: Boolean) {  //TODO: amúgy ezzel mit kezdek??? Nem is használtam, mégis megy valahogy
        if (enabled)
            touchEnable.high()
        else
            touchEnable.low()
    }

    fun isTouchingAllowed(): Boolean {
        return touchEnable.isHigh
    }

    // FIXME: 5 helyett maximum csak kettő ujjat érzékel
    override fun getTouchPointCount(): Int {
        val buf = ByteArray(1)  // igen, ez lehetne Byte is, de nincs ilyen overload-ja .readRegister-nek
        touchData.readRegister(byteArrayOf(0x10, 0x01), buf, 1)  // byteArrayOf kell, mert 0x1001 nem jó neki, mert a vezérlő byte darabonként kéri a regisztert
        return buf[0].toInt()
    }
    
    //FIXME: 5 helyett maximum csak kettő ujjat érzékel itt is, hardver hiba?
    override fun getTouchCoordinates(): Array<Point> {
        // touch status
        val status = ByteArray(1)
        touchData.readRegister(
            byteArrayOf(0x10, 0x01),
            status,
            1
        )

        val count = status[0].toInt() and 0xFF
        if (count !in 1..5) {
            return emptyArray()
        }

        val buf = ByteArray(count * 7)

        touchData.readRegister(
            byteArrayOf(0x10, 0x02),
            buf,
            buf.size
        )

        // FIXME: ezt jó lenne javítani, de igazából a problémák fölött szemet is lehet hunyni
        // touch register kiűrítése
//        touchData.writeRegister(
//            byteArrayOf(0x10, 0x01),
//            byteArrayOf(0x00),
//            1
//        )

        return Array(count) {
            val offset = it * 7

            val x = ((buf[offset + 2].toInt() and 0xFF) shl 8) or
                    (buf[offset + 1].toInt() and 0xFF)

            val y = ((buf[offset + 4].toInt() and 0xFF) shl 8) or
                    (buf[offset + 3].toInt() and 0xFF)

            // x és y tükrözés
            Point(296 - x, 128 - y)
        }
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

    /** Touch interrupt pin */
    const val TOUCH_INT = 27

    /** Touch reset pin */
    const val TOUCH_RST = 22
}

private object LUTWaveForms {
    // Source: https://github.com/waveshareteam/Touch_e-Paper_HAT/blob/main/c/lib/EPD/EPD_2in9_V2.c
    val REFRESH_PARTIAL = intArrayOf(
        0x0, 0x40, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0,
        0x80, 0x80, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0,
        0x40, 0x40, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0,
        0x0, 0x80, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0,
        0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0,
        0x0A, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0,
        0x1, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0,
        0x1, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0,
        0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0,
        0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0,
        0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0,
        0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0,
        0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0,
        0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0,
        0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0,
        0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0,
        0x0, 0x0, 0x0, 0x0, 0x0, 0x0, 0x0,
        0x22, 0x22, 0x22, 0x22, 0x22, 0x22, 0x0, 0x0, 0x0,
        0x22, 0x17, 0x41, 0xB0, 0x32, 0x36
    )

    val REFRESH_FULL = intArrayOf(
        0x90, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,    //VS L0	1.00S
        0x60, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,    //VS L1
        0x90, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,    //VS L2
        0x60, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,    //VS L3
        0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,    //VS L4
        0x19, 0x19, 0x00, 0x00, 0x00, 0x00, 0x00,                        //TP, SR, RP of Group0
        0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,                        //TP, SR, RP of Group1
        0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,                        //TP, SR, RP of Group2
        0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,                        //TP, SR, RP of Group3
        0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,                        //TP, SR, RP of Group4
        0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,                        //TP, SR, RP of Group5
        0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,                        //TP, SR, RP of Group6
        0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,                        //TP, SR, RP of Group7
        0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,                        //TP, SR, RP of Group8
        0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,                        //TP, SR, RP of Group9
        0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,                        //TP, SR, RP of Group10
        0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,                        //TP, SR, RP of Group11
        0x24, 0x42, 0x22, 0x22, 0x23, 0x32, 0x00, 0x00, 0x00,                //FR, XON
        0x22, 0x17, 0x41, 0xAE, 0x32, 0x38,                            //EOPT VGH VSH1 VSH2 VSL VCOM
    )

    val GRAY_4_LUT = intArrayOf(
        0x00, 0x60, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,    //VS L0	 //2.28s
        0x20, 0x60, 0x10, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,    //VS L1
        0x28, 0x60, 0x14, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,    //VS L2
        0x2A, 0x60, 0x15, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,    //VS L3
        0x00, 0x90, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,    //VS L4
        0x00, 0x02, 0x00, 0x05, 0x14, 0x00, 0x00,                        //TP, SR, RP of Group0
        0x1E, 0x1E, 0x00, 0x00, 0x00, 0x00, 0x01,                        //TP, SR, RP of Group1
        0x00, 0x02, 0x00, 0x05, 0x14, 0x00, 0x00,                        //TP, SR, RP of Group2
        0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,                        //TP, SR, RP of Group3
        0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,                        //TP, SR, RP of Group4
        0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,                        //TP, SR, RP of Group5
        0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,                        //TP, SR, RP of Group6
        0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,                        //TP, SR, RP of Group7
        0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,                        //TP, SR, RP of Group8
        0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,                        //TP, SR, RP of Group9
        0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,                        //TP, SR, RP of Group10
        0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,                        //TP, SR, RP of Group11
        0x24, 0x22, 0x22, 0x22, 0x23, 0x32, 0x00, 0x00, 0x00,                //FR, XON
        0x22, 0x17, 0x41, 0xAE, 0x32, 0x28,                            //EOPT VGH VSH1 VSH2 VSL VCOM
    )
}