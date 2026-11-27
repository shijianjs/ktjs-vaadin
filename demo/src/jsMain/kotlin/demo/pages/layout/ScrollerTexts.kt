package demo.pages.layout

import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Localized

/** Every string this page shows, in one language. */
internal class ScrollerTexts(
    override val i18nLang: Lang,
    val basicHeading: String,
    val basicHint: String,
    val eventContent: String,
    val cardTitle: String,
    val addToCalendar: String,
    val bothHeading: String,
    val bothHint: String,
    val illustrationAlt: String,
    val mobileHeading: String,
    val mobileHint: String,
    val createNew: String,
    val actions: List<String>,
) : Localized
