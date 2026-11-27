package demo.pages.overlays

import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Localized

/** Every string this page shows, in one language. */
internal class LoginTexts(
    override val i18nLang: Lang,
    val formHeading: String,
    val formHint: String,
    val showError: String,
    val disableForm: String,
    val disableHeading: String,
    val disableHint: String,
    val ready: String,
    val submitting: String,
    val i18nHeading: String,
    val i18nHint: String,
    val overlayHeading: String,
    val overlayHint: String,
    val overlayDescription: String,
    val openOverlay: String,
    val partsHeading: String,
    val partsHint: String,
    val oneTimeCode: String,
    val privacyNote: String,
    val openCode: String,
    val openFooter: String,
    val headerHeading: String,
    val headerHint: String,
    val brandedDescription: String,
    val openBranded: String,
    val openLocalized: String,
    val statesHeading: String,
    val statesHint: String,
    val contact: String,
    val openError: String,
    val openExtra: String,
    val richHeading: String,
    val richHint: String,
) : Localized
