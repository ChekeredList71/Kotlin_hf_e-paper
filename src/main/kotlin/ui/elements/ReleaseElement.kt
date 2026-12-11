package ui.elements

import dev.zt64.subsonic.api.model.Album
import dev.zt64.subsonic.api.model.Song
import graphics.Bitmap
import graphics.Canvas
import graphics.Font
import ui.UIElementWithContent

class ReleaseElement(
    override val x: Int,
    override val y: Int,
    override val width: Int,
    override val height: Int,
    override var isVisible: Boolean,
    override var isEnabled: Boolean,
    override var content: Song?,  //TODO: rájönni, hogy hogy tudom itt a null-t elkerülni
    var cover: Bitmap,
    val font: Font,
    val textColor: Int,
): UIElementWithContent<Song?> {
    override var onTouch: (() -> Unit)? = null;

    override fun drawSelfOnCanvas(canvas: Canvas) {
        if (!isVisible) return
        canvas.drawBitmap(cover, x, y)
        canvas.drawText(content?.title ?: "", x, y + cover.height + 1, font, textColor)
        canvas.drawText(content?.artistName ?: "", x, y + cover.height + 1 + 16, font, textColor)  //FIXME: miután kijavítottam a broken custom font rendszert, azután a +16-ot font.height-ra cserélni
        canvas.drawText(content?.year?.toString() ?: "", x, y + cover.height + 1 + 16 *2, font, textColor)
    }

}
