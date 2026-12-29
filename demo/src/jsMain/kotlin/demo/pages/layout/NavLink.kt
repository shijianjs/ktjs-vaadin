package demo.pages.layout

import io.github.shijianjs.ktjs.dom.element.inlineStyle
import io.github.shijianjs.ktjs.dom.webcomponent.CustomElementAdapter
import io.github.shijianjs.ktjs.dom.webcomponent.attachShadowRoot
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import web.cssom.AlignItems
import web.cssom.Display
import web.cssom.Globals
import web.cssom.None
import web.cssom.Padding
import web.cssom.center
import web.cssom.constants.none
import web.cssom.flex
import web.cssom.globals.inherit
import web.cssom.integer
import web.cssom.none
import web.cssom.px
import web.cssom.rem
import web.html.HtmlTagName

/**
 * `<vaadin-demo-nav-link>`: a demo navigation link that stays on the current hash route. The host is
 * a wrapper around the anchor, because an element cannot take over the `a` tag itself.
 */

internal class NavLink : CustomElementAdapter() {
    private val anchor = HtmlTagName.a().apply {
        href = "#/app-layout"
        inlineStyle.display = Display.flex
        inlineStyle.alignItems = AlignItems.center
        inlineStyle.padding = Padding(0.px, 1.rem)
        inlineStyle.fontWeight = integer(500)
        inlineStyle.textDecoration = none
        inlineStyle.color = inherit
    }

    init {
        attachShadowRoot().append(anchor)
    }

    /** Sets the label; with an [icon] the label moves to `aria-label` and the icon stands in for it. */
    fun show(label: String, icon: String? = null) {
        anchor.textContent = ""
        if (icon == null) {
            anchor.textContent = label
        } else {
            anchor.ariaLabel = label
            anchor.append(VaadinTagName.icon { this.icon = icon })
        }
    }

    companion object : NavLinkDefaultReference()
}
