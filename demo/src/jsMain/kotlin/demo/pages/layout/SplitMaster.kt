package demo.pages.layout

import io.github.shijianjs.ktjs.dom.element.inlineStyle
import io.github.shijianjs.ktjs.dom.webcomponent.CustomElementAdapter
import io.github.shijianjs.ktjs.dom.webcomponent.attachShadowRoot
import web.cssom.Display
import web.cssom.functions.`var`
import web.cssom.block
import web.cssom.fr
import web.cssom.grid
import web.cssom.px
import web.cssom.functions.repeat
import web.html.HtmlTagName
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.vaadin.lumostyles.LumoCustomProperties
import web.html.HTMLElement

/**
 * `<vaadin-demo-split-master>`: the fake master list of the split layout examples — sixteen rows of
 * six grey cells, which is the shape the docs example uses.
 */

internal class SplitMaster : CustomElementAdapter() {
    init {
        attachShadowRoot().append(cells())
    }

    override fun connectedCallback() {
        inlineStyle.display = Display.block
        inlineStyle.padding = `var`(LumoCustomProperties.SPACE_S)
    }

    /** Six grey cells per row, sixteen rows. */
    private fun cells(): HTMLElement =
        HtmlTagName.div {
            repeat(16) {
                val row =
                    HtmlTagName.div {
                        inlineStyle.display = Display.grid
                        inlineStyle.gridTemplateColumns = repeat(6, 1.fr)
                        inlineStyle.gap = 4.px
                        inlineStyle.marginBottom = 4.px
                    }
                repeat(6) {
                    row.append(
                        HtmlTagName.div {
                            inlineStyle.height = 12.px
                            inlineStyle.borderRadius = 2.px
                            inlineStyle.background = `var`(LumoCustomProperties.CONTRAST_10PCT)
                        },
                    )
                }
                append(row)
            }
        }

    companion object : SplitMasterDefaultReference()
}
