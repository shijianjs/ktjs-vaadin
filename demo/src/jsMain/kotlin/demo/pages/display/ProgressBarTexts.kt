package demo.pages.display

import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Localized

/** Every string this page shows, in one language. */
internal class ProgressBarTexts(
    override val i18nLang: Lang,
    val basicHeading: String,
    val basicHint: String,
    val determinateHeading: String,
    val determinateHint: String,
    val reset: String,
    val indeterminateHeading: String,
    val indeterminateHint: String,
    val rangeHeading: String,
    val rangeHint: String,
    val labelHeading: String,
    val labelHint: String,
    val processing: String,
    val completionHeading: String,
    val completionHint: String,
    val generating: String,
    val slowHint: String,
) : Localized
