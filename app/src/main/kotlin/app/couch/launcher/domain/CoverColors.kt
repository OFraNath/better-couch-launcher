package app.couch.launcher.domain

import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

object CoverColors {
    const val DEFAULT: Int = 0xFF2A3F5A.toInt()

    private fun a(c: Int) = c ushr 24 and 0xFF
    private fun r(c: Int) = c shr 16 and 0xFF
    private fun g(c: Int) = c shr 8 and 0xFF
    private fun b(c: Int) = c and 0xFF
    private fun argb(r: Int, g: Int, b: Int) = (0xFF shl 24) or (r shl 16) or (g shl 8) or b

    private fun saturation(c: Int): Float {
        val hi = max(r(c), max(g(c), b(c)))
        val lo = min(r(c), min(g(c), b(c)))
        return if (hi == 0) 0f else (hi - lo).toFloat() / hi
    }

    /** Average of the colourful opaque pixels, else of all opaque pixels, else [DEFAULT]. */
    fun dominant(pixels: IntArray): Int {
        val opaque = pixels.filter { a(it) >= 200 }
        val colourful = opaque.filter { saturation(it) > 0.35f && max(r(it), max(g(it), b(it))) > 40 }
        val pool = colourful.ifEmpty { opaque }
        if (pool.isEmpty()) return DEFAULT
        return argb(
            pool.map(::r).average().roundToInt(),
            pool.map(::g).average().roundToInt(),
            pool.map(::b).average().roundToInt(),
        )
    }

    fun darken(color: Int, factor: Float): Int = argb(
        (r(color) * factor).roundToInt(),
        (g(color) * factor).roundToInt(),
        (b(color) * factor).roundToInt(),
    )
}
