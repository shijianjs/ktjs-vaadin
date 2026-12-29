package demo.pages.layout

import demo.ui.Images
import io.github.shijianjs.ktjs.dom.element.inlineStyle
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.webcomponent.CustomElementAdapter
import io.github.shijianjs.ktjs.dom.webcomponent.attachShadowRoot
import io.github.shijianjs.ktjs.vaadin.lumostyles.LumoCustomProperties
import web.cssom.functions.`var`
import web.cssom.pct
import web.html.HtmlTagName

/**
 * `<demo-card-content-image>`: the media-and-text variant of the card's content slot.
 *
 * The photo is the one the official card example ships; the caption under it is the same short Lapland
 * paragraph, so the two variants of the slot read alike.
 */
internal class CardContentImage : CustomElementAdapter() {
    private val caption = HtmlTagName.div()

    init {
        CardTexts.translations.bind(caption) { caption.textContent = it.shortText }
        attachShadowRoot().append(
            HtmlTagName.div().apply {
                append(
                    HtmlTagName.img().apply {
                        src = Images.lapland
                        alt = ""
                        inlineStyle.maxWidth = 100.pct
                        inlineStyle.borderRadius = `var`(LumoCustomProperties.BORDER_RADIUS_M)
                    },
                    caption,
                )
            },
        )
    }

    companion object : CardContentImageDefaultReference(name = "demo-card-content-image")
}
