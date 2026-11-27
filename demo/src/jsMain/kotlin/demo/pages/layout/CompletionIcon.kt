package demo.pages.layout

import io.github.shijianjs.ktjs.dom.element.hiddenAttr
import io.github.shijianjs.ktjs.dom.webcomponent.CustomElementAdapter
import io.github.shijianjs.ktjs.dom.webcomponent.attachShadowRoot
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.element.setCustomProperty
import io.github.shijianjs.ktjs.vaadin.icon.IconCustomProperties
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import web.cssom.rem

/**
 * `<vaadin-demo-completion-icon>`: the check that marks a completed wizard step in its summary.
 *
 * The icon is hidden until the step's button opens the next panel, and the step toggles `hidden` on
 * the host, so the host is the icon's wrapper rather than something the page has to reach into.
 */

internal class CompletionIcon : CustomElementAdapter() {
    private val icon = VaadinTagName.icon {
        icon = "vaadin:check"
        setCustomProperty(IconCustomProperties.SIZE, 1.rem)
    }

    private var startedHidden = false

    init {
        attachShadowRoot().append(icon)
    }

    /** The step's button clears `hidden`; a reconnect must not put it back. */
    override fun connectedCallback() {
        if (startedHidden) return
        startedHidden = true
        hiddenAttr.value = true
    }

    companion object : CompletionIconDefaultReference()
}
