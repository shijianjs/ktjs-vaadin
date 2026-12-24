package io.github.shijianjs.ktjs.vaadin.datetimepicker

import js.objects.unsafeJso
import kotlin.js.Promise
import kotlin.js.js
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
 * Translated from `packages/date-time-picker/test/date-time-picker.test.js`.
 *
 * The dropdown and keyboard cases are skipped; the value API, the date/time placeholders, the
 * `defaultTime` and the attribute contract are translated.
 */
class DateTimePickerTest {
    private val attached = mutableListOf<HTMLElement>()

    private fun <T : HTMLElement> attach(element: T): T = io.github.shijianjs.ktjs.vaadin.attach(element).also { attached += it }

    @BeforeTest
    fun register() {
        registerDateTimePicker()
    }

    @AfterTest
    fun cleanup() {
        detachAll(attached)
        attached.clear()
    }

    private fun newPicker(): DateTimePickerElement = attach(VaadinTagName.dateTimePicker())

    @Test
    fun isDefinedInTheCustomElementRegistry() {
        val ctor = registerDateTimePicker()
        val picker = newPicker()

        assertEquals("vaadin-date-time-picker", picker.tagName.lowercase())
        assertEquals("vaadin-date-time-picker", js("(ctor) => ctor.is")(ctor) as String)
    }

    @Test
    fun exposesTheTypedI18n(): Promise<Unit> {
        val picker = newPicker()

        return nextRender(picker).then {
            picker.i18nProperty =
                unsafeJso<DateTimePickerI18n> {
                    dateLabel = "Date"
                    timeLabel = "Time"
                }
            val custom = picker.i18nProperty
            assertEquals("Date", custom?.dateLabel)
            assertEquals("Time", custom?.timeLabel)
            // `i18nProperty` maps to `i18n`, the nullable custom bundle the component reads from.
            assertEquals("Date", js("(picker) => picker.i18n.dateLabel")(picker) as String)
        }
    }

    @Test
    fun hasAnEmptyValueByDefault(): Promise<Unit> {
        val picker = newPicker()

        return nextRender(picker).then { assertEquals("", picker.value) }
    }

    @Test
    fun storesAnIsoDateTime(): Promise<Unit> {
        val picker = newPicker()

        return nextRender(picker)
            .then {
                picker.value = "2024-05-17T12:30"
                nextUpdate(picker)
            }
            .then { assertEquals("2024-05-17T12:30", picker.value) }
    }

    @Test
    fun firesValueChanged(): Promise<Unit> {
        val picker = newPicker()
        var fired = 0
        on(picker, "value-changed") { fired++ }

        return nextRender(picker)
            .then {
                picker.value = "2024-05-17T12:30"
                nextUpdate(picker)
            }
            .then { assertTrue(fired > 0, "expected a value-changed event, got $fired") }
    }

    @Test
    fun appliesThePlaceholdersAndDefaultTime(): Promise<Unit> {
        val picker = attach(
            VaadinTagName.dateTimePicker {
                datePlaceholder = "Date"
                timePlaceholder = "Time"
                defaultTime = "00:00"
            },
        )

        return nextRender(picker).then {
            assertEquals("Date", picker.datePlaceholder)
            assertEquals("Time", picker.timePlaceholder)
            assertEquals("00:00", picker.defaultTime)
        }
    }

    @Test
    fun appliesTheBounds(): Promise<Unit> {
        val picker = attach(
            VaadinTagName.dateTimePicker {
                min = "2024-01-01T00:00"
                max = "2024-12-31T23:59"
            },
        )

        return nextRender(picker).then {
            assertEquals("2024-01-01T00:00", picker.min)
            assertEquals("2024-12-31T23:59", picker.max)
        }
    }

    @Test
    fun rendersTheDateAndTimePickers(): Promise<Unit> {
        val picker = newPicker()

        return nextRender(picker).then {
            val datePicker = js("(picker) => picker.querySelector('vaadin-date-picker') || picker.shadowRoot.querySelector('vaadin-date-picker')")(picker)
            val timePicker = js("(picker) => picker.querySelector('vaadin-time-picker') || picker.shadowRoot.querySelector('vaadin-time-picker')")(picker)
            assertNotNull(datePicker)
            assertNotNull(timePicker)
        }
    }

    @Test
    fun isInvalidWhenRequiredAndEmpty(): Promise<Unit> {
        val picker = attach(VaadinTagName.dateTimePicker { required = true })

        return nextRender(picker).then {
            assertFalse(picker.checkValidity())
            picker.validate()
            assertTrue(picker.invalid)
        }
    }

    // Kotlin-only coverage

    @Test
    fun createDateTimePickerAppliesTheConfigureBlock() {
        val picker = attach(VaadinTagName.dateTimePicker { label = "Meeting" })

        assertEquals("Meeting", picker.label)
    }

    @Test
    fun tagNameAndAttributeConstantsAreExposed() {
        assertEquals(
            "vaadin-date-time-picker",
            document.createElement(io.github.shijianjs.ktjs.vaadin.VaadinTagName.dateTimePicker).tagName.lowercase(),
        )
        assertEquals("date-placeholder", VaadinTagName.dateTimePicker().datePlaceholderAttr.name)
        assertEquals("time-placeholder", VaadinTagName.dateTimePicker().timePlaceholderAttr.name)
        assertEquals("default-time", VaadinTagName.dateTimePicker().defaultTimeAttr.name)
        assertEquals("min", VaadinTagName.dateTimePicker().minAttr.name)
        assertEquals("max", VaadinTagName.dateTimePicker().maxAttr.name)
    }

    @Test
    fun eventTypesAreExposed() {
        assertNotNull(DateTimePickerEvents.valueChanged)
    }
}
