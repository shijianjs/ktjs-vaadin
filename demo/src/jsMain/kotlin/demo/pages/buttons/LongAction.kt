package demo.pages.buttons

import io.github.shijianjs.ktjs.demo.page.PAGE_SHEET
import io.github.shijianjs.ktjs.dom.element.inlineStyle
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.demo.page.Row
import io.github.shijianjs.ktjs.demo.style.RESET
import io.github.shijianjs.ktjs.dom.webcomponent.CustomElementAdapter
import io.github.shijianjs.ktjs.dom.webcomponent.attachStyledShadow
import io.github.shijianjs.ktjs.vaadin.button.createButton
import io.github.shijianjs.ktjs.vaadin.progressbar.createProgressBar
import io.github.shijianjs.ktjs.vaadin.themablemixin.addTheme
import web.cssom.number
import web.dom.clickEvent
import web.events.addHandler
import io.github.shijianjs.ktjs.vaadin.button.ButtonVariants

/**
 * `<vaadin-demo-long-action>`: a primary action that disables itself while a simulated job runs.
 *
 * The interval and the progress value are the element's own; the page supplies only the label. A
 * second click cannot arrive because the button is disabled for exactly as long as the bar moves.
 */
class LongAction : CustomElementAdapter() {
    private val perform = createButton().addTheme(ButtonVariants.primary)

    private val progress = createProgressBar { value = 0.0 }.apply { inlineStyle.flex = number(1.0) }

    /** Text on the action button. */
    var performLabel: String = ""
        set(value) {
            field = value
            perform.textContent = value
        }

    init {
        perform.clickEvent.addHandler {
            perform.disabled = true
            progress.value = 0.0
            startTicking(40) {
                progress.value = (progress.value + 0.04).coerceAtMost(1.0)
                if (progress.value >= 1.0) {
                    stopTicking()
                    perform.disabled = false
                }
            }
        }
        attachStyledShadow(RESET, PAGE_SHEET).append(Row.NAME { add(perform, progress) })
    }

    companion object : LongActionDefaultReference() {

        private var tickHandle: Int? = null
        private fun startTicking(millis: Int, tick: () -> Unit) {
            stopTicking()
            tickHandle = js("(fn, ms) => window.setInterval(fn, ms)")(tick, millis) as Int
        }
        private fun stopTicking() {
            val handle = tickHandle ?: return
            js("(handle) => window.clearInterval(handle)")(handle)
            tickHandle = null
        }
    }
}
