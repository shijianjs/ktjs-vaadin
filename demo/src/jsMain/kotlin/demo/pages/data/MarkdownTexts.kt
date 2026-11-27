package demo.pages.data

import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Localized

/** Every string this page shows, in one language. */
internal class MarkdownTexts(
    override val i18nLang: Lang,
    val docsLink: String,
    val sourceLink: String,
    val apiLink: String,
    val basicTitle: String,
    val basicHint: String,
    val richContent: String,
    val lineTitle: String,
    val lineHint: String,
    val letterContent: String,
    val lineCaption: String,
) : Localized
