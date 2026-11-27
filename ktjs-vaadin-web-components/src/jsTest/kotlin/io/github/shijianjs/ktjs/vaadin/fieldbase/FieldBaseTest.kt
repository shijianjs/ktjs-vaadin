package io.github.shijianjs.ktjs.vaadin.fieldbase

import io.github.shijianjs.ktjs.vaadin.query
import kotlin.js.Promise
import kotlin.js.js
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import io.github.shijianjs.ktjs.vaadin.attach
import io.github.shijianjs.ktjs.vaadin.checkbox.CheckboxElement
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.checkbox.registerCheckbox
import io.github.shijianjs.ktjs.vaadin.detachAll
import io.github.shijianjs.ktjs.vaadin.nextRender
import io.github.shijianjs.ktjs.vaadin.nextUpdate
import io.github.shijianjs.ktjs.vaadin.textfield.TextFieldElement
import io.github.shijianjs.ktjs.vaadin.textfield.registerTextField
import io.github.shijianjs.ktjs.vaadin.typeInto
import kotlin.js.unsafeCast
import web.html.HTMLInputElement
import web.html.HTMLElement

/**
 * Translated from `packages/field-base/test suites`.
 *
 * The upstream package tests each mixin against a minimal field. The wrapper exposes the mixins as
 * interfaces, so they are exercised through the wrapped fields: `FieldMixin`, `ValidateMixin`,
 * `LabelMixin` and `PatternMixin` through `<vaadin-text-field>`, `CheckedMixin` through
 * `<vaadin-checkbox>`, and `ClearButtonMixin` through both.
 */
class FieldBaseTest {
    private val attached = mutableListOf<HTMLElement>()

    private fun <T : HTMLElement> attach(element: T): T = io.github.shijianjs.ktjs.vaadin.attach(element).also { attached += it }

    @BeforeTest
    fun register() {
        registerTextField()
        registerCheckbox()
    }

    @AfterTest
    fun cleanup() {
        detachAll(attached)
        attached.clear()
    }

    private fun textField(): TextFieldElement = attach(VaadinTagName.textField())

    private fun checkbox(): CheckboxElement = attach(VaadinTagName.checkbox())

    // FieldMixin

    @Test
    fun fieldMixinExposesTheFieldState(): Promise<Unit> {
        val field = textField()

        return nextRender(field).then {
            field.label = "Name"
            field.required = true
            nextUpdate(field)
        }
            .then {
                assertEquals("Name", field.label)
                assertTrue(field.required)
                assertFalse(field.invalid)
            }
    }

    @Test
    fun fieldMixinReportsHelperTextAndErrorMessage(): Promise<Unit> {
        val field = textField()

        return nextRender(field).then {
            field.helperText = "Helper"
            field.errorMessage = "Error"
            nextUpdate(field)
        }
            .then {
                assertEquals("Helper", field.helperText)
                assertEquals("Error", field.errorMessage)
            }
    }

    // ValidateMixin

    @Test
    fun validateMixinValidatesOnDemand(): Promise<Unit> {
        val field = attach(VaadinTagName.textField { required = true })

        return nextRender(field).then {
            assertFalse(field.validate())
            assertTrue(field.invalid)
        }
    }

    @Test
    fun validateMixinClearsInvalidWhenValid(): Promise<Unit> {
        val field = attach(VaadinTagName.textField { required = true })

        return nextRender(field)
            .then {
                field.validate()
                typeInto(field, "Hello")
                nextUpdate(field)
            }
            .then {
                assertTrue(field.validate())
                assertFalse(field.invalid)
            }
    }

    // LabelMixin / PatternMixin

    @Test
    fun labelMixinRendersTheLabel(): Promise<Unit> {
        val field = attach(VaadinTagName.textField { label = "Name" })

        return nextRender(field).then {
            val slot = query(field, "[slot=label]")
            assertEquals(true, slot != null)
        }
    }

    @Test
    fun patternMixinValidatesTheValue(): Promise<Unit> {
        val field = attach(VaadinTagName.textField { pattern = "[0-9]+" })

        return nextRender(field)
            .then {
                typeInto(field, "abc")
                nextUpdate(field)
            }
            .then { assertFalse(field.checkValidity()) }
    }

    // CheckedMixin

    @Test
    fun checkedMixinExposesTheCheckedState(): Promise<Unit> {
        val checkbox = checkbox()

        return nextUpdate(checkbox)
            .then {
                checkbox.checked = true
                nextUpdate(checkbox)
            }
            .then {
                assertTrue(checkbox.checked)
                assertTrue(checkbox.hasAttribute("checked"))
            }
    }

    // ClearButtonMixin

    @Test
    fun clearButtonMixinClearsTheValue(): Promise<Unit> {
        val field = attach(VaadinTagName.textField { value = "Hello" })

        return nextRender(field).then {
            field.clear()
            assertEquals("", field.value)
        }
    }

    @Test
    fun clearButtonMixinExposesTheVisibilityFlag(): Promise<Unit> {
        val field = textField()

        return nextRender(field).then {
            assertFalse(field.clearButtonVisible)
            field.clearButtonVisible = true
            nextUpdate(field)
            assertTrue(field.clearButtonVisible)
        }
    }

    // InputMixin

    @Test
    fun inputMixinExposesTheControlledInput(): Promise<Unit> {
        val field = attach(VaadinTagName.textField { value = "Hello" })

        return nextRender(field).then {
            val input = field.inputElement.unsafeCast<HTMLInputElement>()
            assertEquals("INPUT", input.tagName)
            assertEquals("Hello", input.value)
            assertTrue(input === query(field, "input"), "inputElement is the light-DOM input")
        }
    }

    // InputConstraintsMixin

    @Test
    fun inputConstraintsMixinForwardsTheConstraints(): Promise<Unit> {
        val field = attach(
            VaadinTagName.textField {
                pattern = "[a-z]+"
                minlength = 2.0
                maxlength = 10.0
            },
        )

        return nextRender(field).then {
            val input = query(field, "input") as HTMLElement
            assertEquals("[a-z]+", input.getAttribute("pattern"))
            assertEquals("2", input.getAttribute("minlength"))
            assertEquals("10", input.getAttribute("maxlength"))
        }
    }
}
