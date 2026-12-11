package graphics

import ui.Screen
import ui.screens.dataclasses.ScreenElements

class Navigator(val initialScreen: Screen<ScreenElements>) {
    private val navigationStack = ArrayDeque<Screen<ScreenElements>>()
    val currentScreen: Screen<ScreenElements>
        get() = navigationStack.last()

    /**
     * Add a Screen to navigation stack.
     * @param screen screen to add */
    fun navigateTo(screen: Screen<ScreenElements>) {
        navigationStack.addLast(screen)
    }

    /**
     * Move navigation stack to previous screen.
     * If the stack is empty, then return the initial screen.
     * @return the new current screen after the back navigation */
    fun back(): Screen<ScreenElements> {
        navigationStack.removeLastOrNull()?.let {
            return it
        }

        navigationStack.addLast(initialScreen)
        return initialScreen
    }

    /**
     * Resets the Navigator to the initial state (the state it was right after instantiation).
     * */
    fun reset() {
        navigationStack.clear()
        navigationStack.addLast(initialScreen)
    }

    /**
     * Reset the Navigator to an initial state, with a specific screen as an initial Screen.
     * @param newInitialScreen screen to set as initial
     * */
    fun reset(newInitialScreen: Screen<ScreenElements>) {
        navigationStack.clear()
        navigationStack.addLast(newInitialScreen)
    }
}