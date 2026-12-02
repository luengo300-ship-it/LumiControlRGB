package cl.inacap.lumicontrolrgb.model

data class RgbColor(val r: Int, val g: Int, val b: Int)

enum class Cadence(val label: String, val cycleMillis: Long) {
    SLOW("Lenta", 7_000L),
    MEDIUM("Media", 4_000L),
    FAST("Rápida", 1_800L);

    companion object {
        fun fromLabel(label: String): Cadence? =
            values().firstOrNull { it.label == label }
    }
}

data class LightingState(
    val powered: Boolean,
    val rgb: RgbColor,
    val brightness: Int,
    val mode: LightingMode?,
    val cadence: Cadence
) {
    val supportsCadence: Boolean
        get() = mode?.supportsCadence == true

    companion object {
        val INITIAL = LightingState(
            powered = true,
            rgb = LightingMode.RELAJADO.primaryRgb,
            brightness = 70,
            mode = LightingMode.RELAJADO,
            cadence = Cadence.MEDIUM
        )
    }
}