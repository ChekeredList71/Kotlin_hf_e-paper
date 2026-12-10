package hardware.dac

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// TODO: az összes suspend és majd kívül dontöm el, hogy scope.async vagy scope.launch-al hívom meg
class AlsaDAC(val cardID: Int) {
    private suspend fun runAmixerCommand(vararg args: String): String =
        withContext(Dispatchers.IO) {
            val amixProc = ProcessBuilder("amixer", "-c", cardID.toString(), *args)
                .redirectErrorStream(true)
                .start()

            check(amixProc.waitFor() == 0) {
                "amixer command '${args.joinToString(separator = " ")}' failed:\n" +
                        amixProc.inputStream.bufferedReader().readText()
            }

            return@withContext amixProc.inputStream.bufferedReader().readText()
        }


    suspend fun setDigitalPlaybackVolumePercent(volume: Int) {
        require(volume in 0..100) { "volume must be between 0 and 100 percent" }
        runAmixerCommand("set", "Digital", "$volume%")
    }

    suspend fun getDigitalPlaybackVolumePercent(): Int {
        val match = Regex("Front Left: Playback \\d+ \\[(\\d+)").find(
            runAmixerCommand("get", "Digital")
        )
        // TODO: handle if nothing is matched

        return match?.groupValues?.get(1)?.toInt() ?: 0
    }

    suspend fun setAnaloguePlaybackVolume(volume: Int) {
        require(volume in 0..1) { "Analog volume amp accepts 0 (-6 dB gain) or 1 (0 dB gain)" }
        runAmixerCommand("set", "Analogue", volume.toString())
    }
}
