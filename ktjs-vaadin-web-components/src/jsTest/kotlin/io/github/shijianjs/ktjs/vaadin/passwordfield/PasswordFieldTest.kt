package io.github.shijianjs.ktjs.vaadin.passwordfield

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
import io.github.shijianjs.ktjs.vaadin.shadowQuery
import web.dom.document
import web.html.HTMLElement
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.dom.element.invoke

/**
 * Translated from `packages/password-field/test/password-field.test.js`.
 *
 * The reveal-button cases are translated through the `passwordVisible` and `revealButtonHidden`
 * properties; the click sequence on the reveal button uses the part of the shadow root.
 */
class PasswordFieldTest {
    private val attached = mutableListOf<HTMLElement>()

    private fun <T : HTMLElement> attach(element: T): T = io.github.shijianjs.ktjs.vaadin.attach(element).also { attached += it }

    @BeforeTest
    fun register() {
        registerPasswordField()
    }

    @AfterTest
    fun cleanup() {
        detachAll(attached)
        attached.clear()
    }

    private fun newField(): PasswordFieldElement = attach(VaadinTagName.passwordField())

    @Test
    fun isDefinedInTheCustomElementRegistry() {
        val ctor = registerPasswordField()
        val field = newField()

        assertEquals("vaadin-password-field", field.tagName.lowercase())
        assertEquals("vaadin-password-field", js("(ctor) => ctor.is")(ctor) as String)
    }

    @Test
    fun usesThePasswordInputType(): Promise<Unit> {
        val field = newField()

        return nextRender(field).then {
            val input = assertNotNull(query(field, "input"))
            assertEquals("password", input.getAttribute("type"))
        }
    }

    @Test
    fun revealsThePasswordFromTheRevealButton(): Promise<Unit> {
        val field = newField()

        return nextRender(field)
            .then {
                // The clickable node is the `vaadin-password-field-button` slotted into the
                // `reveal` slot; the shadow part is only its wrapper.
                val button = assertNotNull(
                    query(field, "vaadin-password-field-button"),
                )
                js("(button) => button.click()")(button)
                nextUpdate(field)
            }
            .then {
                val input = assertNotNull(query(field, "input"))
                assertTrue(field.passwordVisible)
                assertEquals("text", input.getAttribute("type"))
            }
    }

    @Test
    fun hidesThePasswordAgain(): Promise<Unit> {
        val field = newField()

        return nextRender(field)
            .then {
                val button = assertNotNull(
                    query(field, "vaadin-password-field-button"),
                )
                js("(button) => button.click()")(button)
                nextUpdate(field)
            }
            .then {
                val button = assertNotNull(
                    query(field, "vaadin-password-field-button"),
                )
                js("(button) => button.click()")(button)
                nextUpdate(field)
            }
            .then {
                val input = assertNotNull(query(field, "input"))
                assertFalse(field.passwordVisible)
                assertEquals("password", input.getAttribute("type"))
            }
    }

    @Test
    fun showsTheRevealButtonByDefault(): Promise<Unit> {
        val field = newField()

        return nextRender(field).then {
            assertFalse(field.revealButtonHidden)
            assertNotNull(shadowQuery(field, "[part~=\"reveal-button\"]"))
        }
    }

    @Test
    fun hidesTheRevealButtonWhenConfigured(): Promise<Unit> {
        val field = attach(VaadinTagName.passwordField { revealButtonHidden = true })

        return nextRender(field).then {
            assertTrue(field.revealButtonHidden)
        }
    }

    @Test
    fun togglesTheVisibilityFromTheRevealButton(): Promise<Unit> {
        val field = newField()

        return nextRender(field)
            .then {
                val button = assertNotNull(
                    query(field, "vaadin-password-field-button"),
                )
                js("(button) => button.click()")(button)
                nextUpdate(field)
            }
            .then { assertTrue(field.passwordVisible) }
    }

    // Kotlin-only coverage

    @Test
    fun createPasswordFieldAppliesTheConfigureBlock() {
        val field = attach(VaadinTagName.passwordField { label = "Password" })

        assertEquals("Password", field.label)
    }

    @Test
    fun tagNameAndAttributeConstantsAreExposed() {
        assertEquals(
            "vaadin-password-field",
            document.createElement(io.github.shijianjs.ktjs.vaadin.VaadinTagName.passwordField).tagName.lowercase(),
        )
        assertEquals("password-visible", VaadinTagName.passwordField().passwordVisibleAttr.name)
        assertEquals("reveal-button-hidden", VaadinTagName.passwordField().revealButtonHiddenAttr.name)
        assertEquals("value", VaadinTagName.passwordField().valueAttr.name)
    }

    @Test
    fun eventTypesAreExposed() {
        assertNotNull(PasswordFieldEvents.valueChanged)
        assertNotNull(PasswordFieldEvents.validated)
    }
}
