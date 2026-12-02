package cl.inacap.lumicontrolrgb.lighting

import cl.inacap.lumicontrolrgb.model.RgbColor

internal object InputValidator {
    fun color(color: RgbColor): Boolean =
        color.r in 0..255 && color.g in 0..255 && color.b in 0..255

    fun brightness(percent: Int): Boolean = percent in 0..100
}

