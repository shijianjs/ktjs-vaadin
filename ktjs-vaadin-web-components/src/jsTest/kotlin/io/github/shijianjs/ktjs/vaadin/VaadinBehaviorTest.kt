package io.github.shijianjs.ktjs.vaadin

import kotlin.js.js
import kotlin.js.unsafeCast
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import web.dom.document
import web.components.HTMLTemplateElement
import web.html.HTMLElement
import io.github.shijianjs.ktjs.vaadin.a11ybase.DisabledMixin
import io.github.shijianjs.ktjs.vaadin.aura.Aura
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.fieldbase.InputFieldMixin
import io.github.shijianjs.ktjs.vaadin.fieldhighlighter.AiFieldMarkerConfidences
import io.github.shijianjs.ktjs.vaadin.fieldhighlighter.FieldHighlighter
import io.github.shijianjs.ktjs.vaadin.fieldhighlighter.createAiFieldMarker
import io.github.shijianjs.ktjs.vaadin.fieldhighlighter.fieldHighlighterUser
import io.github.shijianjs.ktjs.vaadin.grid.Grid
import io.github.shijianjs.ktjs.vaadin.grid.GridMultiSortPriorities
import io.github.shijianjs.ktjs.vaadin.icon.Iconset
import io.github.shijianjs.ktjs.vaadin.icon.ensureSvgLiteral
import io.github.shijianjs.ktjs.vaadin.icon.isValidSvg
import io.github.shijianjs.ktjs.vaadin.icon.registerIconset
import io.github.shijianjs.ktjs.vaadin.icon.unsafeSvgLiteral
import io.github.shijianjs.ktjs.vaadin.lumostyles.LumoThemes
import io.github.shijianjs.ktjs.vaadin.notification.Notification
import io.github.shijianjs.ktjs.vaadin.overlay.OverlayMixin
import io.github.shijianjs.ktjs.vaadin.popover.Popover
import io.github.shijianjs.ktjs.vaadin.textfield.TextFieldMixin
import io.github.shijianjs.ktjs.vaadin.themablemixin.registerStyles
import io.github.shijianjs.ktjs.vaadin.themablemixin.unsafeCSS
import io.github.shijianjs.ktjs.vaadin.tooltip.Tooltip

/**
 * Exercises the wrapper API against real component behavior: property round-trips, event
 * listeners, DOM composition and the static entry points.
 */
class VaadinBehaviorTest {
    private val attached = mutableListOf<HTMLElement>()

    private fun <T : HTMLElement> attach(element: T): T {
        document.body!!.appendChild(element)
        attached += element
        return element
    }

    @AfterTest
    fun detachAll() {
        attached.forEach { it.remove() }
        attached.clear()
    }

    @Test
    fun textFieldRoundTripsProperties() {
        val field = VaadinTagName.textField {
            label = "Name"
            placeholder = "Type here"
            required = true
            value = "Ada"
        }
        attach(field)

        assertEquals("Name", field.label)
        assertEquals("Type here", field.placeholder)
        assertTrue(field.required)
        assertEquals("Ada", field.value)
        assertTrue(field.checkValidity())

        field.value = ""
        assertFalse(field.checkValidity())

        field.value = "Ada"
        field.clear()
        assertEquals("", field.value)
    }

    @Test
    fun checkboxRoundTripsChecked() {
        val checkbox = VaadinTagName.checkbox {
            label = "Remember me"
            checked = true
        }
        attach(checkbox)

        assertTrue(checkbox.checked)
        assertEquals("on", checkbox.value)

        checkbox.checked = false
        assertFalse(checkbox.checked)
    }

    @Test
    fun buttonDispatchesClick() {
        val button = attach(VaadinTagName.button { disabled = false })
        var clicks = 0
        js("(button, handler) => button.addEventListener('click', handler)")(button, { clicks++ })

        button.click()

        assertEquals(1, clicks)
    }

    @Test
    fun composedElementsKeepTheirChildren() {
        val grid = attach(VaadinTagName.grid())
        val column = VaadinTagName.gridColumn()
        grid.appendChild(column)

        assertEquals(1, grid.childElementCount)
        assertTrue(grid.firstElementChild === column)
    }

    @Test
    fun gridAcceptsItems() {
        val grid = attach(VaadinTagName.grid())
        grid.items = js("([{ name: 'a' }, { name: 'b' }])")

        assertEquals(2, js("(grid) => grid.items.length")(grid) as Int)
    }

    @Test
    fun dialogTogglesOpened() {
        val dialog = attach(VaadinTagName.dialog())
        dialog.opened = true

        assertTrue(dialog.opened)

        dialog.opened = false
        assertFalse(dialog.opened)
    }

    @Test
    fun notificationShowCreatesAnOpenElement() {
        val notification = Notification.show("Saved")

        assertTrue(notification.opened)
        assertTrue(document.body!!.contains(notification))

        notification.opened = false
        notification.remove()
    }

    @Test
    fun tabsRoundTripsSelectedIndex() {
        val tabs = attach(VaadinTagName.tabs())
        tabs.selected = 1.0

        assertEquals(1.0, tabs.selected)
    }

    @Test
    fun selectRoundTripsValue() {
        val select = attach(VaadinTagName.select())
        select.value = "b"

        assertEquals("b", select.value)
    }

    @Test
    fun dateAndNumberFieldsRoundTripValues() {
        val datePicker = attach(VaadinTagName.datePicker())
        datePicker.value = "2026-10-24"
        assertEquals("2026-10-24", datePicker.value)

        val numberField = attach(VaadinTagName.numberField())
        numberField.value = "42"
        assertEquals("42", numberField.value)
    }

    @Test
    fun progressBarRoundTripsValue() {
        val progressBar = attach(VaadinTagName.progressBar())
        progressBar.value = 0.75

        assertEquals(0.75, progressBar.value)
    }

    @Test
    fun staticConfigurationSettersAcceptValues() {
        Grid.setDefaultMultiSortPriority(GridMultiSortPriorities.append)
        Popover.setDefaultHideDelay(250.0)
        Tooltip.setDefaultHoverDelay(250.0)
    }

    @Test
    fun elementInterfacesExposeMixinTyping() {
        val field = VaadinTagName.textField { label = "Name" }

        val disabled: DisabledMixin = field
        disabled.disabled = true
        assertTrue(field.disabled)

        val text: TextFieldMixin = field
        text.maxlength = 20.0
        assertEquals(20.0, field.maxlength)
    }

    @Test
    fun mixinMembersWithDomNameClashesMapToTheSameJsProperty() {
        val field = VaadinTagName.textField()
        val input: InputFieldMixin = field
        input.autocapitalizeProperty = "characters"
        assertEquals("characters", js("(element) => element.autocapitalize")(field) as String)

        val overlay = attach(VaadinTagName.overlay())
        val overlayMixin: OverlayMixin = overlay
        overlayMixin.hiddenProperty = true
        assertTrue(js("(element) => element.hidden")(overlay) as Boolean)
    }

    @Test
    fun fieldHighlighterTracksUsersOnAField() {
        val field = attach(VaadinTagName.textField())
        val ada = fieldHighlighterUser(1.0, "Ada", 2.0)
        val grace = fieldHighlighterUser(2.0, "Grace", 1.0)

        val controller = FieldHighlighter.init(field)
        controller.addUser(ada)
        controller.addUser(grace)

        assertEquals(2, controller.users.size)
        assertEquals("Grace", controller.user?.name)

        FieldHighlighter.removeUser(field, grace)

        assertEquals(1, controller.users.size)
        assertEquals("Ada", controller.user?.name)
    }

    @Test
    fun aiFieldMarkerRoundTripsItsState() {
        val marker = attach(createAiFieldMarker())
        marker.working = true
        marker.confidence = AiFieldMarkerConfidences.high

        assertTrue(marker.working)
        assertEquals("high", marker.confidence.unsafeCast<String>())
    }

    @Test
    fun iconSvgLiteralsAreTypedAndValidated() {
        val literal = unsafeSvgLiteral("""<path d="M12 2 2 22h20z"></path>""")
        assertTrue(isValidSvg(literal))
        assertFalse(isValidSvg("plain text"))
        assertTrue(isValidSvg(ensureSvgLiteral(literal)))

        val icon = VaadinTagName.icon()
        icon.svg = literal
    }

    @Test
    fun iconsetResolvesAnIconAsAnSvgLiteral() {
        registerIconset()
        val template = document.createElement("template").unsafeCast<HTMLTemplateElement>()
        val svg = document.createElementNS("http://www.w3.org/2000/svg", "svg")
        svg.setAttribute("id", "ktjs:triangle")
        svg.setAttribute("viewBox", "0 0 24 24")
        template.content.appendChild(svg)

        Iconset.register("ktjs", 24.0, template)

        val icon = Iconset.getIconSvg("ktjs:triangle", null)
        assertTrue(isValidSvg(icon.svg))
        assertEquals(24.0, icon.size)
        assertEquals("0 0 24 24", icon.viewBox)
    }

    @Test
    fun themesExposeStyleEntryPoints() {
        assertEquals("@vaadin/vaadin-lumo-styles/lumo.css", LumoThemes.CSS)
        assertEquals("@vaadin/aura/aura.css", Aura.CSS)

        val styles = unsafeCSS(":host { color: red; }")
        assertTrue(styles.cssText.contains("color: red"))

        registerStyles("vaadin-button", styles)
    }
}
