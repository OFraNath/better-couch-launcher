package app.couch.launcher.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class CoverColorsTest {
    private fun argb(a: Int, r: Int, g: Int, b: Int) = (a shl 24) or (r shl 16) or (g shl 8) or b

    @Test fun ignoresTransparentAndGreyPixels() {
        val red = argb(255, 220, 30, 30)
        val pixels = intArrayOf(red, red, argb(0, 0, 0, 255), argb(255, 128, 128, 128), argb(255, 250, 250, 250))
        assertEquals(red, CoverColors.dominant(pixels))
    }

    @Test fun fallsBackToAverageOfOpaqueWhenNoColourfulPixels() =
        assertEquals(argb(255, 100, 100, 100),
            CoverColors.dominant(intArrayOf(argb(255, 80, 80, 80), argb(255, 120, 120, 120))))

    @Test fun fallsBackToDefaultWhenAllTransparent() =
        assertEquals(CoverColors.DEFAULT, CoverColors.dominant(intArrayOf(0, 0)))

    @Test fun darkenScalesChannels() =
        assertEquals(argb(255, 50, 25, 10), CoverColors.darken(argb(255, 200, 100, 40), 0.25f))
}
