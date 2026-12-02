package cl.inacap.lumicontrolrgb.model

enum class LightingMode(
    val label: String,
    val supportsCadence: Boolean,
    val primaryRgb: RgbColor,
    val secondaryRgb: RgbColor,
    val tertiaryRgb: RgbColor,
    val description: String
) {
    DISCO(
        "Disco", true, RgbColor(255, 49, 197), RgbColor(40, 104, 255),
        RgbColor(40, 231, 255), "Colores RGB intensos"
    ),
    DESCANSO(
        "Descanso", true, RgbColor(119, 156, 255), RgbColor(139, 92, 246),
        RgbColor(156, 207, 255), "Transición suave"
    ),
    NAVIDENO(
        "Navideño", true, RgbColor(239, 51, 64), RgbColor(16, 167, 101),
        RgbColor(255, 249, 229), "Rojo, verde y blanco"
    ),
    ROCKERO(
        "Rockero", true, RgbColor(229, 43, 63), RgbColor(23, 92, 255),
        RgbColor(248, 251, 255), "Pulsos fuertes"
    ),
    RELAJADO(
        "Relajado", true, RgbColor(67, 97, 238), RgbColor(139, 92, 246),
        RgbColor(54, 197, 240), "Respiración lenta"
    ),
    LECTURA(
        "Lectura", false, RgbColor(255, 198, 109), RgbColor(255, 221, 160),
        RgbColor(255, 242, 204), "Luz cálida fija"
    ),
    DIURNO(
        "Diurno", false, RgbColor(255, 249, 223), RgbColor(255, 244, 189),
        RgbColor(255, 253, 244), "Luz natural fija"
    ),
    ESTUDIO(
        "Estudio", false, RgbColor(217, 245, 255), RgbColor(255, 255, 255),
        RgbColor(189, 231, 255), "Blanco frío fijo"
    ),
    NOCHE(
        "Noche", false, RgbColor(24, 56, 143), RgbColor(63, 81, 181),
        RgbColor(121, 86, 201), "Azul tenue fijo"
    );

    companion object {
        fun fromLabel(label: String): LightingMode? =
            values().firstOrNull { it.label == label }
    }
}