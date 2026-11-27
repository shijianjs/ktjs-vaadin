package demo.pages.fields

import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Localized

/** Every string this page shows, in one language. */
internal class FieldHighlighterTexts(
    override val i18nLang: Lang,
    val docsLink: String,
    val sourceLink: String,
    val apiLink: String,
    val collabTitle: String,
    val collabHint: String,
    val fieldLabel: String,
    val fieldValue: String,
    val fieldHelper: String,
    val idle: String,
    val editingPrefix: String,
    val namesAlice: String,
    val namesBoth: String,
    val addAlice: String,
    val addBob: String,
    val removeAll: String,
    val aiTitle: String,
    val aiHint: String,
    val aiFieldLabel: String,
    val aiFieldValue: String,
    val finishGeneration: String,
    val restartGeneration: String,
) : Localized
