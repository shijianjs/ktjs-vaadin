package demo.pages.selection

import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Localized

/** Every string this page shows, in one language. */
internal class CheckboxGroupTexts(
    override val i18nLang: Lang,
    val basicHeading: String,
    val basicHint: String,
    val groupLabel: String,
    val groupHelper: String,
    val presetHeading: String,
    val presetHint: String,
    val skillsLabel: String,
    val skillsError: String,
    val validate: String,
    val validationPrefix: String,
    val passed: String,
    val failed: String,
    val selectedPrefix: String,
    val featuresHeading: String,
    val featuresHint: String,
    val label: String,
    val helper: String,
    val tooltipText: String,
    val item1: String,
    val item2: String,
    val item3: String,
    val optionA: String,
    val optionB: String,
    val statesHeading: String,
    val readonly: String,
    val disabled: String,
    val engineering: String,
    val humanResources: String,
    val marketing: String,
) : Localized
