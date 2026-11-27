package demo.pages.selection

import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Localized

/** Every string this page shows, in one language. */
internal class ItemTexts(
    override val i18nLang: Lang,
    val docsLink: String,
    val sourceLink: String,
    val apiLink: String,
    val basicTitle: String,
    val basicHint: String,
    val itemLabel: String,
    val itemSlot: String,
    val itemDisabled: String,
    val selectedTitle: String,
    val selectedHint: String,
    val selectedItem: String,
    val toggle: String,
) : Localized
