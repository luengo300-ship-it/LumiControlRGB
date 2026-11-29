package cl.inacap.lumicontrolrgb.lighting

import cl.inacap.lumicontrolrgb.model.Cadence
import cl.inacap.lumicontrolrgb.model.LightingMode
import cl.inacap.lumicontrolrgb.model.LightingState
import cl.inacap.lumicontrolrgb.model.RgbColor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LightingControllerTest {
    private val controller = LightingController()

    @Test
    fun initialStateMatchesPrototype() {
        val state = controller.getState()
        assertTrue(state.powered)
        assertEquals(RgbColor(67, 97, 238), state.rgb)
        assertEquals(70, state.brightness)
        assertEquals(LightingMode.RELAJADO, state.mode)
        assertEquals(Cadence.MEDIUM, state.cadence)
    }

    @Test
    fun powerRestoresPreviousSettings() {
        val initial = controller.getState()
        assertTrue(controller.turnOff().success)
        assertEquals(initial.copy(powered = false), controller.getState())
        assertTrue(controller.turnOn().success)
        assertEquals(initial, controller.getState())
    }

    @Test
    fun rgbAndBrightnessAcceptInclusiveBoundaries() {
        assertTrue(controller.setColor(RgbColor(0, 255, 128)).success)
        assertTrue(controller.setBrightness(0).success)
        assertEquals(0, controller.getState().brightness)
        assertTrue(controller.setBrightness(100).success)
        assertEquals(100, controller.getState().brightness)
        assertEquals(RgbColor(0, 255, 128), controller.getState().rgb)
    }

    @Test
    fun invalidInputsPreserveState() {
        val initial = controller.getState()
        assertFalse(controller.setColor(RgbColor(-1, 0, 0)).success)
        assertFalse(controller.setColor(RgbColor(0, 256, 0)).success)
        assertFalse(controller.setColor(RgbColor(0, 0, 256)).success)
        assertFalse(controller.setBrightness(-1).success)
        assertFalse(controller.setBrightness(101).success)
        assertFalse(controller.setMode("Fiesta").success)
        assertFalse(controller.setCadence("Turbo").success)
        assertEquals(initial, controller.getState())
    }

    @Test
    fun eachModeUsesItsPrimaryColorAndCadenceRule() {
        assertEquals(9, LightingMode.values().size)
        assertEquals(5, LightingMode.values().count { it.supportsCadence })

        for (mode in LightingMode.values()) {
            assertTrue(controller.setMode(mode.label).success)
            val state = controller.getState()
            assertEquals(mode, state.mode)
            assertEquals(mode.primaryRgb, state.rgb)
            assertEquals(mode.supportsCadence, controller.setCadence("Rápida").success)

            if (!mode.supportsCadence) {
                assertEquals(state, controller.getState())
            }
        }
    }

    @Test
    fun customColorClearsModeAndDisablesCadence() {
        controller.setMode(LightingMode.DISCO)
        controller.setCadence(Cadence.SLOW)
        assertTrue(controller.setColor(RgbColor(10, 20, 30)).success)

        val custom = controller.getState()
        assertEquals(null, custom.mode)
        assertFalse(custom.supportsCadence)
        assertFalse(controller.setCadence(Cadence.FAST).success)
        assertEquals(custom, controller.getState())

        controller.setMode(LightingMode.NAVIDENO)
        assertEquals(Cadence.SLOW, controller.getState().cadence)
    }

    @Test
    fun offAndZeroBrightnessShowBlackAndCustomColorUsesBrightness() {
        controller.setColor(RgbColor(200, 100, 50))
        controller.setBrightness(50)
        val state = controller.getState()

        assertEquals(RgbColor(100, 50, 25), LightingEffects.colorAt(state, 0))
        assertEquals(
            RgbColor(0, 0, 0),
            LightingEffects.colorAt(state.copy(powered = false), 0)
        )
        assertEquals(
            RgbColor(0, 0, 0),
            LightingEffects.colorAt(state.copy(brightness = 0), 0)
        )
    }

    @Test
    fun staticModesHaveDistinctFixedColors() {
        val colors = LightingMode.values().filterNot { it.supportsCadence }.map { mode ->
            val state = fullBrightness(mode)
            val color = LightingEffects.colorAt(state, 0)
            assertEquals(mode.primaryRgb, color)
            assertEquals(color, LightingEffects.colorAt(state, 12_345))
            color
        }

        assertEquals(4, colors.distinct().size)
    }

    @Test
    fun dynamicModesProduceDistinctRepeatingPatterns() {
        val times = listOf(0L, 500L, 900L, 1_600L, 2_200L, 3_250L)
        val patterns = LightingMode.values().filter { it.supportsCadence }.map { mode ->
            val state = fullBrightness(mode)
            val colors = times.map { LightingEffects.colorAt(state, it) }
            assertTrue(colors.distinct().size > 1)
            assertEquals(colors, times.map { LightingEffects.colorAt(state, it + 4_000) })
            colors
        }

        assertEquals(5, patterns.distinct().size)
    }

    @Test
    fun cadenceChangesEffectTiming() {
        val fast = fullBrightness(LightingMode.DISCO).copy(cadence = Cadence.FAST)
        val slow = fast.copy(cadence = Cadence.SLOW)

        assertEquals(LightingMode.DISCO.secondaryRgb, LightingEffects.colorAt(fast, 600))
        assertEquals(LightingMode.DISCO.primaryRgb, LightingEffects.colorAt(slow, 600))
    }

    private fun fullBrightness(mode: LightingMode): LightingState {
        controller.setMode(mode)
        controller.setBrightness(100)
        return controller.getState()
    }
}