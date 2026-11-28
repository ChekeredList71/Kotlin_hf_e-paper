package graphics

import java.io.InputStream

/**
 * Wrapper for an AWT font. Has a .load() factory to create an instance.
 * */
class Font(val awtFont: java.awt.Font) {
    companion object Factory {
        /**
         * Font factory to load from resources.
         * @param stream load from an imput steam, like resources. */
        fun load(stream: InputStream, size: Int): Font {
            val font = java.awt.Font
                .createFont(java.awt.Font.TRUETYPE_FONT, stream)
                .deriveFont(size)

            return Font(font)
        }
    }
}