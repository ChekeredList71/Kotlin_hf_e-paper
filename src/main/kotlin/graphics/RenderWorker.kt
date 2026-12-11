package graphics

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import ui.Screen
import ui.screens.dataclasses.ScreenElements

class RenderWorker(private val renderer: Renderer<*>) {
    private val renderScope = CoroutineScope(SupervisorJob() + Dispatchers.IO.limitedParallelism(1))

    private val requests = Channel<Screen<ScreenElements>>(Channel.CONFLATED)

    init {
        renderScope.launch {
            for (screen in requests) {
                renderer.render(screen)
            }
        }
    }

    /**
     * Queue a render operation. */
    fun submit(screen: Screen<ScreenElements>) {
        requests.trySend(screen)
    }

    fun stop() {
        requests.close()
        renderScope.cancel()
    }
}