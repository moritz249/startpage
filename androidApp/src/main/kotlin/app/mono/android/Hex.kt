package app.mono.android

import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

/** A colour like `#rrggbb`, as custom themes keep it, with the web app's rules for what goes well on it. */
data class Hex(val r: Int, val g: Int, val b: Int) {
    val text: String get() = "#%02x%02x%02x".format(java.util.Locale.ROOT, r, g, b)
    val argb: Int get() = (255 shl 24) or (r shl 16) or (g shl 8) or b

    /** [part] of the way to [other]. */
    fun mixed(other: Hex, part: Double): Hex {
        fun mix(x: Int, y: Int) = (x + (y - x) * part).roundToInt()
        return Hex(mix(r, other.r), mix(g, other.g), mix(b, other.b))
    }

    val luminance: Double get() {
        fun linear(v: Int): Double = (v / 255.0).let { if (it <= 0.03928) it / 12.92 else ((it + 0.055) / 1.055).pow(2.4) }
        return 0.2126 * linear(r) + 0.7152 * linear(g) + 0.0722 * linear(b)
    }

    fun contrast(other: Hex): Double {
        val x = luminance
        val y = other.luminance
        return (max(x, y) + 0.05) / (min(x, y) + 0.05)
    }

    /** Black or white text, whichever is easier to read on this colour. */
    val readable: Hex get() = if ((luminance + 0.05) / 0.053 >= 1.005 / (luminance + 0.05)) BLACK else WHITE

    /** Quiet text on this colour, still easy to read (contrast 5 or more). */
    val muted: Hex get() {
        var part = 0.6
        while (part < 1 && mixed(readable, part).contrast(this) < 5) part += 0.05
        return mixed(readable, min(1.0, part))
    }

    companion object {
        val BLACK = Hex(10, 10, 10)
        val WHITE = Hex(250, 250, 249)
        private val FORM = Regex("#[0-9a-fA-F]{6}")

        /** Null if the text isn't `#rrggbb`. */
        fun of(text: String?): Hex? = text?.takeIf(FORM::matches)?.drop(1)?.toInt(16)?.let(::of)
        /** From 0x(AA)RRGGBB; the opacity is dropped. */
        fun of(argb: Int): Hex = Hex(argb shr 16 and 255, argb shr 8 and 255, argb and 255)
    }
}
