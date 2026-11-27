package demo.pages.layout

import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Localized

/** Every string this page shows, in one language. */
internal class SplitLayoutTexts(
    override val i18nLang: Lang,
    val basicHeading: String,
    val basicHint: String,
    val positionHeading: String,
    val positionHint: String,
    val minMaxHeading: String,
    val minMaxHint: String,
    val orientationHeading: String,
    val orientationHint: String,
    val themesHeading: String,
    val themesHint: String,
    val toggleHeading: String,
    val toggleHint: String,
    val toggleAria: String,
) : Localized
