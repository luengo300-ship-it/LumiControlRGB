package cl.inacap.lumicontrolrgb.device

import cl.inacap.lumicontrolrgb.model.Cadence
import cl.inacap.lumicontrolrgb.model.ConnectionState
import cl.inacap.lumicontrolrgb.model.DeviceCommand
import cl.inacap.lumicontrolrgb.model.LightingMode
import cl.inacap.lumicontrolrgb.model.RgbColor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VirtualDeviceServiceTest {
    private val service = VirtualDeviceService()

    @Test
    fun routesLightingCommandsAndPublishesTheUpdatedState() {
        assertTrue(service.send(DeviceCommand.LedOff).success)
        assertFalse(service.snapshot().lighting.powered)
        assertTrue(service.send(DeviceCommand.LedOn).success)
        assertTrue(service.send(DeviceCommand.SetColor(RgbColor(120, 30, 80))).success)
        assertEquals(RgbColor(120, 30, 80), service.snapshot().lighting.rgb)
        assertTrue(service.send(DeviceCommand.SetBrightness(45)).success)
        assertTrue(service.send(DeviceCommand.SetMode("Navideño")).success)
        assertTrue(service.send(DeviceCommand.SetSpeed("Rápida")).success)

        val snapshot = service.snapshot()
        assertTrue(snapshot.connected)
        assertTrue(snapshot.lighting.powered)
        assertEquals(45, snapshot.lighting.brightness)
        assertEquals(LightingMode.NAVIDENO, snapshot.lighting.mode)
        assertEquals(Cadence.FAST, snapshot.lighting.cadence)
        assertEquals("SET_SPEED(Rápida)", snapshot.activity.first().command)
    }

    @Test
    fun rejectsAnUnknownCommandAndLogsItsError() {
        val previous = service.snapshot().lighting
        val result = service.send(DeviceCommand.Invalid())

        assertFalse(result.success)
        val snapshot = service.snapshot()
        assertEquals(previous, snapshot.lighting)
        assertEquals("UNKNOWN_COMMAND", snapshot.activity.first().command)
        assertEquals(result, snapshot.activity.first().response)
    }

    @Test
    fun forwardsLightingValidationErrorsWithoutChangingTheState() {
        val previous = service.snapshot().lighting
        val result = service.send(DeviceCommand.SetBrightness(101))

        assertFalse(result.success)
        assertTrue(result.message.contains("fuera de rango"))
        assertEquals(previous, service.snapshot().lighting)
        assertEquals(result, service.snapshot().activity.first().response)
    }

    @Test
    fun aDisconnectedDeviceRejectsCommandsUntilReconnected() {
        val previous = service.snapshot().lighting
        service.disconnect()
        assertEquals(ConnectionState.DISCONNECTED, service.snapshot().connection)

        val disconnected = service.send(DeviceCommand.SetBrightness(20))
        assertFalse(disconnected.success)
        assertTrue(disconnected.message.contains("desconectado"))
        assertEquals(previous, service.snapshot().lighting)
        assertEquals(disconnected, service.snapshot().activity.first().response)

        service.connect()
        assertEquals(previous, service.snapshot().lighting)
        assertTrue(service.send(DeviceCommand.SetBrightness(20)).success)
        assertEquals(20, service.snapshot().lighting.brightness)
    }

    @Test
    fun retainsTheLatestTwelveEntriesInDescendingOrder() {
        repeat(15) { service.send(DeviceCommand.SetBrightness(it)) }

        val entries = service.snapshot().activity
        assertEquals(12, entries.size)
        assertEquals("SET_BRIGHTNESS(14)", entries.first().command)
        assertEquals("SET_BRIGHTNESS(3)", entries.last().command)
        assertEquals(12, entries.map { it.id }.distinct().size)
    }
}
