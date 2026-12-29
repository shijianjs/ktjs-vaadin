package demo.pages.theming

import io.github.shijianjs.ktjs.dom.element.inlineStyle
import io.github.shijianjs.ktjs.dom.webcomponent.CustomElementAdapter
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.css.dsl.invoke
import io.github.shijianjs.ktjs.vaadin.lumostyles.LumoCustomProperties
import web.cssom.Background
import web.cssom.Border
import web.cssom.PropertyName
import web.cssom.Display
import web.cssom.LineStyle
import web.cssom.block
import web.cssom.px
import web.cssom.rem
import web.cssom.functions.`var`
import web.cssom.solid

        /**
         * `<vaadin-demo-swatch-chip>`: a colour chip bound to one Lumo custom property.
         *
         * The element itself is the chip, so the property lands on its own style instead of on a child.
         */

internal class SwatchChip : CustomElementAdapter() {
    private var cssVariable: String? = null

    /** Shows the colour held by [cssVariable]. */
    fun show(cssVariable: String) {
        this.cssVariable = cssVariable
        inlineStyle.display = Display.block
        inlineStyle.width = 3.rem
        inlineStyle.height = 3.rem
        inlineStyle.borderRadius = `var`(LumoCustomProperties.BORDER_RADIUS_M)
        inlineStyle.border = Border(1.px, LineStyle.solid, `var`(LumoCustomProperties.CONTRAST_20PCT))
        inlineStyle.background = `var`(PropertyName<Background>(cssVariable))
    }

    override fun connectedCallback() {
        cssVariable?.let { show(it) }
    }

    companion object : SwatchChipDefaultReference()
}
