package io.github.shijianjs.ktjs.vaadin.slider

import io.github.shijianjs.ktjs.vaadin.shadowQuery
import kotlin.js.Promise
import kotlin.js.js
import kotlin.js.unsafeCast
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import io.github.shijianjs.ktjs.vaadin.attach
import io.github.shijianjs.ktjs.vaadin.detachAll
import io.github.shijianjs.ktjs.vaadin.nextRender
import io.github.shijianjs.ktjs.vaadin.nextUpdate
import io.github.shijianjs.ktjs.vaadin.on
import web.dom.document
import web.html.HTMLElement
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.dom.element.invoke

/**
 * Translated from `packages/slider/test/slider.test.js` and the public part of
 * `packages/slider/test/range-slider.test.js`.
 *
 * The pointer/keyboard interaction cases are skipped (they need real pointer sequences); the value,
 * bounds, step and attribute cases are translated.
 */
class SliderTest {
    private val attached = mutableListOf<HTMLElement>()

    private fun <T : HTMLElement> attach(element: T): T = io.github.shijianjs.ktjs.vaadin.attach(element).also { attached += it }

    @BeforeTest
    fun register() {
        registerSlider()
        registerRangeSlider()
    }

    @AfterTest
    fun cleanup() {
        detachAll(attached)
        attached.clear()
    }

    private fun newSlider(): SliderElement = attach(VaadinTagName.slider())

    private fun newRangeSlider(): RangeSliderElement = attach(VaadinTagName.rangeSlider())

    @Test
    fun isDefinedInTheCustomElementRegistry() {
        val ctor = registerSlider()
        val slider = newSlider()

        assertEquals("vaadin-slider", slider.tagName.lowercase())
        assertEquals("vaadin-slider", js("(ctor) => ctor.is")(ctor) as String)
    }

    @Test
    fun rangeSliderIsDefinedInTheCustomElementRegistry() {
        val ctor = registerRangeSlider()
        val slider = newRangeSlider()

        assertEquals("vaadin-range-slider", slider.tagName.lowercase())
        assertEquals("vaadin-range-slider", js("(ctor) => ctor.is")(ctor) as String)
    }

    @Test
    fun hasTheDefaultValueAndBounds(): Promise<Unit> {
        val slider = newSlider()

        return nextRender(slider).then {
            assertEquals(0.0, slider.value)
            // The bounds and the step stay `undefined` until they are assigned; the element then
            // falls back to 0 / 100 / 1 internally.
            assertEquals(null, js("(slider) => slider.min == null ? null : slider.min")(slider))
            assertEquals(null, js("(slider) => slider.max == null ? null : slider.max")(slider))
            assertEquals(null, js("(slider) => slider.step == null ? null : slider.step")(slider))
        }
    }

    @Test
    fun storesTheValue(): Promise<Unit> {
        val slider = newSlider()

        return nextRender(slider)
            .then {
                slider.value = 42.0
                nextUpdate(slider)
            }
            .then { assertEquals(42.0, slider.value) }
    }

    @Test
    fun firesValueChanged(): Promise<Unit> {
        val slider = newSlider()
        var fired = 0
        on(slider, "value-changed") { fired++ }

        return nextRender(slider)
            .then {
                slider.value = 10.0
                nextUpdate(slider)
            }
            .then { assertTrue(fired > 0, "expected a value-changed event, got $fired") }
    }

    @Test
    fun appliesTheBounds(): Promise<Unit> {
        val slider = attach(VaadinTagName.slider { min = 10.0; max = 20.0; step = 2.0; value = 14.0 })

        return nextRender(slider).then {
            assertEquals(10.0, slider.min)
            assertEquals(20.0, slider.max)
            assertEquals(2.0, slider.step)
            assertEquals(14.0, slider.value)
        }
    }

    @Test
    fun reflectsDisabled(): Promise<Unit> {
        val slider = newSlider()

        return nextUpdate(slider)
            .then {
                slider.disabled = true
                nextUpdate(slider)
            }
            .then { assertTrue(slider.hasAttribute("disabled")) }
    }

    @Test
    fun isInvalidWhenRequiredAndUnset(): Promise<Unit> {
        val slider = attach(VaadinTagName.slider { required = true })

        return nextRender(slider).then {
            slider.validate()
            assertTrue(slider.invalid)
        }
    }

    @Test
    fun rendersTheTrack(): Promise<Unit> {
        val slider = newSlider()

        return nextRender(slider).then {
            assertNotNull(shadowQuery(slider, "[part~=track]"))
        }
    }

    // range slider

    @Test
    fun rangeSliderHasTwoValues(): Promise<Unit> {
        val slider = newRangeSlider()

        return nextRender(slider).then {
            assertEquals(2, slider.value.size)
        }
    }

    @Test
    fun rangeSliderStoresTheValues(): Promise<Unit> {
        val slider = newRangeSlider()

        return nextRender(slider)
            .then {
                slider.value = js("[20, 80]")
                nextUpdate(slider)
            }
            .then {
                assertEquals(2, slider.value.size)
                assertEquals(20.0, slider.value[0].toString().toDouble())
            }
    }

    @Test
    fun rangeSliderExposesTheAccessibleNames(): Promise<Unit> {
        val slider = attach(VaadinTagName.rangeSlider { accessibleNameStart = "From"; accessibleNameEnd = "To" })

        return nextRender(slider).then {
            assertEquals("From", slider.accessibleNameStart)
            assertEquals("To", slider.accessibleNameEnd)
        }
    }

    // Kotlin-only coverage

    @Test
    fun createSliderAppliesTheConfigureBlock() {
        val slider = attach(VaadinTagName.slider { value = 25.0 })

        assertEquals(25.0, slider.value)
    }

    @Test
    fun tagNameAndAttributeConstantsAreExposed() {
        assertEquals("vaadin-slider", document.createElement(io.github.shijianjs.ktjs.vaadin.VaadinTagName.slider).tagName.lowercase())
        assertEquals(
            "vaadin-range-slider",
            document.createElement(io.github.shijianjs.ktjs.vaadin.VaadinTagName.rangeSlider).tagName.lowercase(),
        )
        assertEquals("min", VaadinTagName.slider().minAttr.name)
        assertEquals("max", VaadinTagName.slider().maxAttr.name)
        assertEquals("step", VaadinTagName.slider().stepAttr.name)
        assertEquals("value", VaadinTagName.slider().valueAttr.name)
        assertEquals("accessible-name-start", VaadinTagName.rangeSlider().accessibleNameStartAttr.name)
        assertEquals("accessible-name-end", VaadinTagName.rangeSlider().accessibleNameEndAttr.name)
    }

    @Test
    fun eventTypesAreExposed() {
        assertNotNull(SliderEvents.valueChanged)
    }

    @Test
    fun sliderIsNotReadonlyByDefault(): Promise<Unit> {
        val slider = newSlider()

        return nextRender(slider).then { assertFalse(slider.readonly) }
    }
}
