package demo.pages.layout

import io.github.shijianjs.ktjs.dom.element.inlineStyle
import io.github.shijianjs.ktjs.dom.webcomponent.CustomElementAdapter
import io.github.shijianjs.ktjs.dom.webcomponent.attachShadowRoot
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.vaadin.applayout.AppLayoutSlots
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.lumostyles.LumoCustomProperties
import web.cssom.AlignItems
import web.cssom.Margin
import web.cssom.WhiteSpace
import web.cssom.functions.`var`
import web.cssom.center
import web.cssom.nowrap
import web.cssom.px
import web.html.HTMLElement
import web.html.HtmlTagName

/**
 * `<vaadin-demo-app-navbar>`: the navbar of the app layout examples — drawer toggle plus the
 * application title. The host carries the slot, the nodes sit in its shadow root.
 */

internal class AppNavbar : CustomElementAdapter() {
    private val toggle = VaadinTagName.drawerToggle().apply { inlineStyle.color = `var`(LumoCustomProperties.BODY_TEXT_COLOR) }

    private val caption = HtmlTagName.h3().apply {
        inlineStyle.margin = Margin(0.px, 0.px)
        inlineStyle.whiteSpace = WhiteSpace.nowrap
    }

    /** The heading a page binds its title to; the caption lives in the shadow root. */
    val captionNode: HTMLElement get() = caption

    init {
        attachShadowRoot().append(
            VaadinTagName.horizontalLayout().apply {
                inlineStyle.alignItems = AlignItems.center
                inlineStyle.gap = `var`(LumoCustomProperties.SPACE_S)
                append(toggle, caption)
            },
        )
    }

    /** Sets the application title next to the drawer toggle. */
    fun show(title: String) {
        caption.textContent = title
    }

    override fun connectedCallback() {
        slot = AppLayoutSlots.navbar
    }

    companion object : AppNavbarDefaultReference()
}
