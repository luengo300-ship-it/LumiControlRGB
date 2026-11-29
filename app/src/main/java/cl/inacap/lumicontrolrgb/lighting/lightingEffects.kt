package cl.inacap.lumicontrolrgb.lighting

import cl.inacap.lumicontrolrgb.model.LightingMode
import cl.inacap.lumicontrolrgb.model.LightingState
import cl.inacap.lumicontrolrgb.model.RgbColor
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt

object LightingEffects {
    private val off = RgbColor(0, 0, 0)

    /** Devuelve el color visible tras el tiempo indicado en milisegundos. */
    fun colorAt(state: LightingState, elapsedMillis: Long): RgbColor {
        if (!state.powered || state.brightness == 0) return off

        val brightness = state.brightness / 100.0
        val mode = state.mode

        if (mode == null || !mode.supportsCadence) {
            return dim(state.rgb, brightness)
        }

        val cycle = state.cadence.cycleMillis
        val phase = (elapsedMillis.coerceAtLeast(0L) % cycle).toDouble() / cycle

        val color = when (mode) {
            LightingMode.DISCO -> when {
                phase < 1.0 / 3 -> mode.primaryRgb
                phase < 2.0 / 3 -> mode.secondaryRgb
                else -> mode.tertiaryRgb
            }

            LightingMode.DESCANSO -> when {
                phase < 1.0 / 3 ->
                    mix(mode.primaryRgb, mode.secondaryRgb, phase * 3)
                phase < 2.0 / 3 ->
                    mix(mode.secondaryRgb, mode.tertiaryRgb, phase * 3 - 1)
                else ->
                    mix(mode.tertiaryRgb, mode.primaryRgb, phase * 3 - 2)
            }

            LightingMode.NAVIDENO -> when {
                phase < 0.38 -> mode.primaryRgb
                phase < 0.50 -> mode.tertiaryRgb
                phase < 0.88 -> mode.secondaryRgb
                else -> mode.tertiaryRgb
            }

            LightingMode.ROCKERO -> when {
                phase < 0.10 -> mode.primaryRgb
                phase >= 0.18 && phase < 0.28 -> mode.tertiaryRgb
                else -> dim(mode.secondaryRgb, 0.16)
            }

            LightingMode.RELAJADO -> {
                val intensity = 0.30 + 0.70 * (1.0 + cos(2 * PI * phase)) / 2
                dim(state.rgb, intensity)
            }

            LightingMode.LECTURA, LightingMode.DIURNO,
            LightingMode.ESTUDIO, LightingMode.NOCHE -> state.rgb
        }

        return dim(color, brightness)
    }

    private fun dim(color: RgbColor, intensity: Double): RgbColor = RgbColor(
        (color.r * intensity).roundToInt(),
        (color.g * intensity).roundToInt(),
        (color.b * intensity).roundToInt()
    )

    private fun mix(from: RgbColor, to: RgbColor, fraction: Double): RgbColor = RgbColor(
        (from.r + (to.r - from.r) * fraction).roundToInt(),
        (from.g + (to.g - from.g) * fraction).roundToInt(),
        (from.b + (to.b - from.b) * fraction).roundToInt()
    )
}