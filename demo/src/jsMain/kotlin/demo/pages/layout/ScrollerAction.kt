package demo.pages.layout

import io.github.shijianjs.ktjs.dom.element.inlineStyle
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.vaadin.button.ButtonSlots
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.dom.webcomponent.CustomElementAdapter
import io.github.shijianjs.ktjs.dom.webcomponent.attachShadowRoot
import web.cssom.rem

        /**
         * `<vaadin-demo-scroller-action>`: the tall icon-prefixed button of the horizontal mobile scroller
         * example. The host is the button's wrapper, so the icon's `prefix` slot survives the wrap.
         */

internal class ScrollerAction : CustomElementAdapter() {
    private val button = VaadinTagName.button { textContent = "" }

    init {
        button.inlineStyle.height = 6.25.rem
        attachShadowRoot().append(button)
    }

    /** Sets the label and the prefix icon. */
    fun show(label: String, icon: String) {
        updateLabel(label)
        button.append(VaadinTagName.icon { this.icon = icon }.apply { slot = ButtonSlots.prefix })
    }

    /** Rewrites the label; the icon stays. */
    fun updateLabel(label: String) {
        button.textContent = label
    }

    companion object : ScrollerActionDefaultReference()
}
