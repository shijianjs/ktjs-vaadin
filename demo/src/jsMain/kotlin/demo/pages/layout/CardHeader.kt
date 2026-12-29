package demo.pages.layout

import io.github.shijianjs.ktjs.dom.element.inlineStyle
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.webcomponent.CustomElementAdapter
import io.github.shijianjs.ktjs.dom.webcomponent.attachShadowRoot
import io.github.shijianjs.ktjs.vaadin.card.CardSlots
import web.cssom.TextTransform
import web.cssom.number
import web.cssom.rem
import web.cssom.uppercase
import web.html.HtmlTagName

/**
 * `<demo-card-header>`: the custom header of the official header example — a kicker above the title.
 *
 * The kicker is the small uppercase line, and the title is the same `<h2>` the kit's heading block draws,
 * so the header reads like the rest of the demo pages. Both lines come from the shared card text table.
 */

internal class CardHeader : CustomElementAdapter() {
    private val kicker = HtmlTagName.div().apply {
        inlineStyle.fontSize = 0.8125.rem
        inlineStyle.textTransform = TextTransform.uppercase
    }

    private val headingNode = HtmlTagName.h2()

    init {
        CardTexts.translations.bind(kicker) { kicker.textContent = it.exoticNorth }
        CardTexts.translations.bind(headingNode) { headingNode.textContent = it.lapland }
        attachShadowRoot().append(
            HtmlTagName.div().apply {
                inlineStyle.lineHeight = number(1.25)
                append(kicker, headingNode)
            },
        )
    }

    override fun connectedCallback() {
        slot = CardSlots.header
    }

    companion object : CardHeaderDefaultReference(name = "demo-card-header")
}
