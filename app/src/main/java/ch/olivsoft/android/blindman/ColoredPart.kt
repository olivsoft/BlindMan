package ch.olivsoft.android.blindman

import android.content.SharedPreferences
import android.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.Color as Color64

enum class ColoredPart(
    private val defaultColor: Int
) {
    FIELD(Color.rgb(0, 0x80, 0xFF)),
    PLAYER(Color.rgb(0xFF, 0x80, 0)),
    OBSTACLE(Color.rgb(0xC0, 0xFF, 0)),
    GOAL(Color.rgb(0, 0xFF, 0x80));

    var color = defaultColor
    var color64: Color64
        set(value) {
            color = value.toArgb()
        }
        get() {
            return Color64(color)
        }

    companion object {
        fun resetAll() {
            entries.forEach { it.color = it.defaultColor }
        }

        fun getColors(p: SharedPreferences, prefix: String) {
            entries.forEach {
                it.color = p.getInt(prefix + it.name, it.defaultColor)
            }
        }

        fun putColors(e: SharedPreferences.Editor, prefix: String) {
            entries.forEach {
                e.putInt(prefix + it.name, it.color)
            }
        }
    }
}
