package demo.pages.selection

import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Localized

/** Every string this page shows, in one language. */
internal class SelectTexts(
    override val i18nLang: Lang,
    val basicHeading: String,
    val basicHint: String,
    val city: String,
    val chooseOne: String,
    val none: String,
    val featuresHeading: String,
    val featuresHint: String,
    val sortBy: String,
    val helper: String,
    val placeholder: String,
    val tooltipText: String,
    val dividersHeading: String,
    val dividersHint: String,
    val size: String,
    val overlayHeading: String,
    val overlayHint: String,
    val employee: String,
    val placeholderHeading: String,
    val placeholderHint: String,
    val team: String,
    val nothingSelected: String,
    val currentPrefix: String,
    val empty: String,
    val clear: String,
    val emptySelectionHeading: String,
    val emptySelectionHint: String,
    val customLabelHeading: String,
    val customLabelHint: String,
    val assignee: String,
    val presentationHeading: String,
    val presentationHint: String,
    val chooseDoctor: String,
    val statesHeading: String,
    val readonly: String,
    val disabled: String,
    val stylesHeading: String,
    val stylesHint: String,
    val label: String,
    val helperText: String,
) : Localized
