package cl.inacap.lumicontrolrgb.lighting

import cl.inacap.lumicontrolrgb.model.Cadence
import cl.inacap.lumicontrolrgb.model.LightingMode
import cl.inacap.lumicontrolrgb.model.LightingState
import cl.inacap.lumicontrolrgb.model.RgbColor

data class LightingResult(val success: Boolean, val message: String)

class LightingController {
    private var state = LightingState.INITIAL

    @Synchronized
    fun getState(): LightingState = state

    fun turnOn(): LightingResult = setPowered(true)

    fun turnOff(): LightingResult = setPowered(false)

    @Synchronized
    private fun setPowered(powered: Boolean): LightingResult {
        state = state.copy(powered = powered)
        return LightingResult(true, "Estado actualizado")
    }

    @Synchronized
    fun setColor(color: RgbColor): LightingResult {
        if (!InputValidator.color(color)) {
            return LightingResult(false, "Error: valor RGB fuera de rango")
        }
        state = state.copy(rgb = color, mode = null)
        return LightingResult(true, "Color personalizado aplicado")
    }

    @Synchronized
    fun setBrightness(percent: Int): LightingResult {
        if (!InputValidator.brightness(percent)) {
            return LightingResult(false, "Error: brillo fuera de rango")
        }
        state = state.copy(brightness = percent)
        return LightingResult(true, "Brillo ${percent}% aplicado")
    }

    fun setMode(label: String): LightingResult =
        LightingMode.fromLabel(label)?.let(::setMode)
            ?: LightingResult(false, "Error: modo inexistente")

    @Synchronized
    fun setMode(mode: LightingMode): LightingResult {
        state = state.copy(mode = mode, rgb = mode.primaryRgb)
        return LightingResult(true, "Modo ${mode.label} activado")
    }

    fun setCadence(label: String): LightingResult =
        Cadence.fromLabel(label)?.let(::setCadence)
            ?: LightingResult(false, "Error: cadencia inválida")

    @Synchronized
    fun setCadence(cadence: Cadence): LightingResult {
        if (!state.supportsCadence) {
            return LightingResult(false, "Error: la cadencia requiere un modo dinámico")
        }
        state = state.copy(cadence = cadence)
        return LightingResult(true, "Cadencia ${cadence.label.lowercase()} aplicada")
    }
}

