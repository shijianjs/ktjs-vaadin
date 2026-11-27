package demo.pages.selection

import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Localized

/** Every string this page shows, in one language. */
internal class SwitchTexts(
    override val i18nLang: Lang,
    val basicHeading: String,
    val basicHint: String,
    val notifications: String,
    val on: String,
    val off: String,
    val statePrefix: String,
    val featuresHeading: String,
    val featuresHint: String,
    val autosave: String,
    val autosaveHelper: String,
    val lastSaved: String,
    val validationHeading: String,
    val validationHint: String,
    val twoFactor: String,
    val twoFactorError: String,
    val notValidated: String,
    val validate: String,
    val validationPrefix: String,
    val passed: String,
    val failed: String,
    val statesHeading: String,
    val statesHint: String,
    val auditLog: String,
    val auditLogHelper: String,
    val dailyDigest: String,
) : Localized
