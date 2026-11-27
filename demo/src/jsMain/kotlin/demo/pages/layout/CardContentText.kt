package demo.pages.layout

import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.webcomponent.CustomElementAdapter
import io.github.shijianjs.ktjs.dom.webcomponent.attachShadowRoot
import web.html.HtmlTagName

/** `<demo-card-content-text>`: the short Lapland paragraph the card example puts in its content slot. */
internal class CardContentText : CustomElementAdapter() {
    private val text = HtmlTagName.div()

    init {
        CardTexts.translations.bind(text) { text.textContent = it.shortText }
        attachShadowRoot().append(text)
    }

    companion object : CardContentTextDefaultReference(name = "demo-card-content-text")
}
