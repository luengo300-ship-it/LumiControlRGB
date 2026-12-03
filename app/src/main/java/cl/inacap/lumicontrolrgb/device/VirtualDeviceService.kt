package cl.inacap.lumicontrolrgb.device

import cl.inacap.lumicontrolrgb.lighting.LightingController
import cl.inacap.lumicontrolrgb.lighting.LightingResult
import cl.inacap.lumicontrolrgb.model.ConnectionState
import cl.inacap.lumicontrolrgb.model.DeviceCommand
import cl.inacap.lumicontrolrgb.model.DeviceResponse
import cl.inacap.lumicontrolrgb.model.LightingState

data class DeviceActivity(val id: Long, val command: String, val response: DeviceResponse)

data class DeviceSnapshot(
    val connection: ConnectionState,
    val lighting: LightingState,
    val activity: List<DeviceActivity>
) {
    val connected: Boolean get() = connection == ConnectionState.CONNECTED
}

/**
 * Punto de entrada único para los comandos de la interfaz.
 *
 * Uso desde la UI (integración en MainActivity):
 * - send(DeviceCommand): envía un comando y devuelve un DeviceResponse.
 * - connect() / disconnect(): simulan la conexión del dispositivo.
 * - snapshot(): entrega el estado de conexión, la iluminación y el registro de actividad.
 *
 * La interfaz no debe modificar LightingController directamente.
 */

class VirtualDeviceService {
    private val lighting = LightingController()
    private var connection = ConnectionState.CONNECTED
    private val activity = ArrayDeque<DeviceActivity>()
    private var nextActivityId = 0L

    @Synchronized
    fun snapshot(): DeviceSnapshot = DeviceSnapshot(connection, lighting.getState(), activity.toList())

    @Synchronized
    fun connect(): DeviceResponse {
        connection = ConnectionState.CONNECTED
        return record("CONNECT", DeviceResponse(true, "Dispositivo virtual conectado"))
    }

    @Synchronized
    fun disconnect(): DeviceResponse {
        connection = ConnectionState.DISCONNECTED
        return record("DISCONNECT", DeviceResponse(true, "Conexión virtual interrumpida"))
    }

    @Synchronized
    fun send(command: DeviceCommand): DeviceResponse {
        val response = if (connection == ConnectionState.DISCONNECTED) {
            DeviceResponse(false, "Dispositivo virtual desconectado")
        } else {
            execute(command)
        }
        return record(command.label, response)
    }

    private fun execute(command: DeviceCommand): DeviceResponse = when (command) {
        DeviceCommand.LedOn -> lighting.turnOn().toResponse()
        DeviceCommand.LedOff -> lighting.turnOff().toResponse()
        is DeviceCommand.SetColor -> lighting.setColor(command.color).toResponse()
        is DeviceCommand.SetBrightness -> lighting.setBrightness(command.percent).toResponse()
        is DeviceCommand.SetMode -> lighting.setMode(command.name).toResponse()
        is DeviceCommand.SetSpeed -> lighting.setCadence(command.cadence).toResponse()
        is DeviceCommand.Invalid -> DeviceResponse(false, "Comando inválido")
    }

    private fun LightingResult.toResponse(): DeviceResponse = DeviceResponse(success, message)

    private fun record(command: String, response: DeviceResponse): DeviceResponse {
        activity.addFirst(DeviceActivity(++nextActivityId, command, response))
        if (activity.size > 12) activity.removeLast()
        return response
    }
}