package demo.pages.data

import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Localized

/** Every string this page shows, in one language. */
internal class MessageInputTexts(
    override val i18nLang: Lang,
    val basicHeading: String,
    val basicHint: String,
    val notSentYet: String,
    val sentPrefix: String,
    val receivedPrefix: String,
    val combinedHeading: String,
    val combinedHint: String,
    val saySomething: String,
    val rightNow: String,
    val milla: String,
    val disabledHeading: String,
    val disabledHint: String,
    val noEvents: String,
) : Localized
