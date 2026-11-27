package demo.pages.theming

import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.dom.webcomponent.CustomElementAdapter
import web.html.HtmlTagName
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.demo.page.Row
import demo.ui.SMALL
import io.github.shijianjs.ktjs.dom.css.dsl.className
import io.github.shijianjs.ktjs.dom.css.dsl.invoke

internal class DescribedEntryPoint : CustomElementAdapter() {
    private val description = HtmlTagName.p { className = SMALL }
    private var built = false

    /** Registers [field] with [binder] and builds the row once. */
    fun show(name: String, texts: Translations<ThemingTexts>, field: (ThemingTexts) -> String) {
        texts.bind(description) { textContent = field(it) }
        if (built) return
        built = true
        append(Row.NAME { add(HtmlTagName.p { className = SMALL; textContent = name }, description) })
    }

    companion object : DescribedEntryPointDefaultReference()
}
