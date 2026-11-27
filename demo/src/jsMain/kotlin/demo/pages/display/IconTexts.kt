package demo.pages.display

import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Localized

/** Every string this page shows, in one language. */
internal class IconTexts(
    override val i18nLang: Lang,
    val basicHeading: String,
    val basicHint: String,
    val nextIcon: String,
    val sizingHeading: String,
    val sizingHint: String,
    val colourHeading: String,
    val colourHint: String,
    val fontsHeading: String,
    val fontsHint: String,
    val literalsHeading: String,
    val literalsHint: String,
) : Localized
