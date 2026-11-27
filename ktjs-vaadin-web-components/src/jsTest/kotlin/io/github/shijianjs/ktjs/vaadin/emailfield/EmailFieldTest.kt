package io.github.shijianjs.ktjs.vaadin.emailfield

import io.github.shijianjs.ktjs.vaadin.query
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
import io.github.shijianjs.ktjs.vaadin.typeInto
import web.dom.document
import web.html.HTMLElement
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.dom.element.invoke

/**
 * Translated from `packages/email-field/test/email-field.test.js`.
 *
 * The element extends `TextFieldElement`; the suite only asserts the `email` input type and the
 * email-specific validation, so the shared text-field behaviour is covered by `TextFieldTest`.
 */
class EmailFieldTest {
    private val attached = mutableListOf<HTMLElement>()

    private fun <T : HTMLElement> attach(element: T): T = io.github.shijianjs.ktjs.vaadin.attach(element).also { attached += it }

    @BeforeTest
    fun register() {
        registerEmailField()
    }

    @AfterTest
    fun cleanup() {
        detachAll(attached)
        attached.clear()
    }

    private fun newField(): EmailFieldElement = attach(VaadinTagName.emailField())

    @Test
    fun isDefinedInTheCustomElementRegistry() {
        val ctor = registerEmailField()
        val field = newField()

        assertEquals("vaadin-email-field", field.tagName.lowercase())
        assertEquals("vaadin-email-field", js("(ctor) => ctor.is")(ctor) as String)
    }

    @Test
    fun usesTheEmailInputType(): Promise<Unit> {
        val field = newField()

        return nextRender(field).then {
            val input = assertNotNull(query(field, "input"))
            assertEquals("email", input.getAttribute("type"))
        }
    }

    @Test
    fun acceptsAValidAddress(): Promise<Unit> {
        val field = newField()

        return nextRender(field)
            .then {
                typeInto(field, "foo@example.com")
                nextUpdate(field)
            }
            .then { assertTrue(field.checkValidity()) }
    }

    @Test
    fun rejectsAnInvalidAddress(): Promise<Unit> {
        val field = newField()

        return nextRender(field)
            .then {
                typeInto(field, "foo")
                nextUpdate(field)
            }
            .then { assertFalse(field.checkValidity()) }
    }

    @Test
    fun requiresAValueWhenRequired(): Promise<Unit> {
        val field = attach(VaadinTagName.emailField { required = true })

        return nextRender(field).then {
            assertFalse(field.checkValidity())
            field.validate()
            assertTrue(field.invalid)
        }
    }

    // Kotlin-only coverage

    @Test
    fun createEmailFieldAppliesTheConfigureBlock() {
        val field = attach(VaadinTagName.emailField { label = "Email" })

        assertEquals("Email", field.label)
    }

    @Test
    fun tagNameAndAttributeConstantsAreExposed() {
        assertEquals("vaadin-email-field", document.createElement(io.github.shijianjs.ktjs.vaadin.VaadinTagName.emailField).tagName.lowercase())
        assertEquals("value", VaadinTagName.emailField().valueAttr.name)
        assertEquals("label", VaadinTagName.emailField().labelAttr.name)
        assertEquals("pattern", VaadinTagName.emailField().patternAttr.name)
        assertEquals("inputmode", VaadinTagName.emailField().inputmodeAttr.name)
    }

    @Test
    fun eventTypesAreExposed() {
        assertNotNull(EmailFieldEvents.valueChanged)
        assertNotNull(EmailFieldEvents.input)
        assertNotNull(EmailFieldEvents.validated)
    }
}
