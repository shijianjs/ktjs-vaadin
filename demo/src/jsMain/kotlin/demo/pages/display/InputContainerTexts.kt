package demo.pages.display

import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Localized
import web.cssom.rem

/** Every string this page shows, in one language. */
internal class InputContainerTexts(
    override val i18nLang: Lang,
    val docsLink: String,
    val sourceLink: String,
    val apiLink: String,
    val basicTitle: String,
    val basicHint: String,
    val statesTitle: String,
    val statesHint: String,
    val readOnly: String,
    val invalid: String,
    val disabled: String,
) : Localized
