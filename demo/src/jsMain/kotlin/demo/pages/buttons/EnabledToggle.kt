package demo.pages.buttons

import demo.ui.Readout
import io.github.shijianjs.ktjs.demo.page.PAGE_SHEET
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.demo.page.Row
import io.github.shijianjs.ktjs.demo.style.RESET
import io.github.shijianjs.ktjs.dom.webcomponent.CustomElementAdapter
import io.github.shijianjs.ktjs.dom.webcomponent.attachStyledShadow
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.themablemixin.addTheme
import web.dom.clickEvent
import web.events.addHandler
import io.github.shijianjs.ktjs.vaadin.button.ButtonVariants

/**
 * `<vaadin-demo-enabled-toggle>`: a button that can be disabled live, its switch, and the state readout.
 *
 * Both texts depend on the state — the switch offers "enable" exactly while the button is disabled —
 * so every label is a named setter that re-renders the two nodes it owns, never the whole tree.
 */
class EnabledToggle : CustomElementAdapter() {
    private val target = VaadinTagName.button().addTheme(ButtonVariants.primary)

    private val toggle = VaadinTagName.button()

    private val readout = Readout("")

    private var clicked = false

    /** Text on the button that gets disabled. */
    var targetLabel: String = ""
        set(value) {
            field = value
            target.textContent = value
        }

    /** Text of the switch while the button is disabled, i.e. the action it offers. */
    var enableLabel: String = ""
        set(value) {
            field = value
            render()
        }

    /** Text of the switch while the button is enabled. */
    var disableLabel: String = ""
        set(value) {
            field = value
            render()
        }

    /** Prefix of the state readout. */
    var statePrefix: String = ""
        set(value) {
            field = value
            render()
        }

    /** State word when the button is enabled. */
    var stateEnabled: String = ""
        set(value) {
            field = value
            render()
        }

    /** State word after a click on the enabled button. */
    var stateClicked: String = ""
        set(value) {
            field = value
            render()
        }

    /** State word when the button is disabled. */
    var stateDisabled: String = ""
        set(value) {
            field = value
            render()
        }

    init {
        target.clickEvent.addHandler {
            clicked = true
            render()
        }
        toggle.clickEvent.addHandler {
            target.disabled = !target.disabled
            clicked = false
            render()
        }
        attachStyledShadow(RESET, PAGE_SHEET).append(Row.NAME { add(target, toggle, readout.root) })
    }

    private fun render() {
        toggle.textContent = if (target.disabled) enableLabel else disableLabel
        val state = when {
            target.disabled -> stateDisabled
            clicked -> stateClicked
            else -> stateEnabled
        }
        readout.set(statePrefix + state)
    }

    companion object : EnabledToggleDefaultReference()
}
