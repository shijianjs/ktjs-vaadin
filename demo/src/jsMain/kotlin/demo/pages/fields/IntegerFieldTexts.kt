package demo.pages.fields

import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Localized

/** Every string this page shows, in one language. */
internal class IntegerFieldTexts(
    override val i18nLang: Lang,
    val basicHeading: String,
    val basicHint: String,
    val valuePrefix: String,
    val empty: String,
    val itemCount: String,
    val eventLog: String,
    val unparsable: String,
    val variantsHeading: String,
    val variantsHint: String,
    val rangeHeading: String,
    val rangeHint: String,
    val age: String,
    val ageError: String,
    val notValidated: String,
    val validate: String,
    val resultPrefix: String,
    val valid: String,
    val failed: String,
    val stylesHeading: String,
    val stylesHint: String,
    val quantity: String,
    val helper: String,
) : Localized
