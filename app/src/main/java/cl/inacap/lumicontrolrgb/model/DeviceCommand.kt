package cl.inacap.lumicontrolrgb.model

sealed interface DeviceCommand {
    val label: String

    data object LedOn : DeviceCommand {
        override val label = "LED_ON"
    }

    data object LedOff : DeviceCommand {
        override val label = "LED_OFF"
    }

    data class SetColor(val color: RgbColor) : DeviceCommand {
        override val label = "SET_COLOR(${color.r},${color.g},${color.b})"
    }

    data class SetBrightness(val percent: Int) : DeviceCommand {
        override val label = "SET_BRIGHTNESS($percent)"
    }

    data class SetMode(val name: String) : DeviceCommand {
        override val label = "SET_MODE($name)"
    }

    data class SetSpeed(val cadence: String) : DeviceCommand {
        override val label = "SET_SPEED($cadence)"
    }

    data class Invalid(override val label: String = "UNKNOWN_COMMAND") : DeviceCommand
}