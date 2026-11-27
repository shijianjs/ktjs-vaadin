package demo.pages.buttons

import demo.ui.EventLog
import io.github.shijianjs.ktjs.demo.page.PAGE_SHEET
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.demo.page.Row
import io.github.shijianjs.ktjs.demo.page.Col
import io.github.shijianjs.ktjs.demo.style.RESET
import io.github.shijianjs.ktjs.dom.webcomponent.CustomElementAdapter
import io.github.shijianjs.ktjs.dom.webcomponent.attachStyledShadow
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.themablemixin.addTheme
import web.dom.clickEvent
import web.events.addHandler
import io.github.shijianjs.ktjs.vaadin.button.ButtonVariants
import io.github.shijianjs.ktjs.vaadin.theme.name

/**
 * `<vaadin-demo-variant-log>`: one button per theme variant, and a log of which one was clicked.
 *
 * Variant names stay literal — they are the values the property accepts — while the variant-less
 * button is translated. The log keeps four lines, so the box never grows the page's height.
 */
class VariantLog : CustomElementAdapter() {
    private val log = EventLog(4)

    private val defaultButton = VaadinTagName.button()

    /** Text of the button that carries no variant. */
    var defaultLabel: String = ""
        set(value) {
            field = value
            defaultButton.textContent = value
        }

    init {
        defaultButton.clickEvent.addHandler { log.add("click · " + defaultButton.textContent) }
        val themed =
            listOf(
                ButtonVariants.primary,
                ButtonVariants.tertiary,
                ButtonVariants.tertiaryInline,
                ButtonVariants.contrast,
            ).map { variant ->
                VaadinTagName.button { textContent = variant.name }.addTheme(variant).apply {
                    clickEvent.addHandler { log.add("click · " + variant.name) }
                }
            }
        val buttons = Row.NAME { add(*listOf(defaultButton).plus(themed).toTypedArray()) }
        attachStyledShadow(RESET, PAGE_SHEET).append(Col.NAME { add(buttons, log.root) })
    }

    companion object : VariantLogDefaultReference()
}
