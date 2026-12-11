package music


class AudioPlayer {
    private var process: Process? = null

    fun play(streamUrl: String) {
        process = ProcessBuilder(
            "mpv",
            "--tls-verify=no",
            "--no-video",
            "--ao=alsa",
            "--audio-device=alsa/plughw:CARD=IQaudIODAC,DEV=0",
            "--input-ipc-server=/tmp/mpv-socket",
            streamUrl
        )
            .redirectErrorStream(true)
            .start()

        println("in mpv callback: $streamUrl")

        // for debugging
        process?.inputStream?.bufferedReader()?.let { reader ->
            Thread {
                reader.forEachLine { println("mpv: $it") }
            }.start()
        }
        process?.onExit()?.thenAccept {
            println("mpv exited with code: ${it.exitValue()}")
        }
    }
}
