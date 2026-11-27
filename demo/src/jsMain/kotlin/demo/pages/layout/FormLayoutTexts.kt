package demo.pages.layout

import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Localized

/** Every string this page shows, in one language. */
internal class FormLayoutTexts(
    override val i18nLang: Lang,
    val autoHeading: String,
    val autoHint: String,
    val firstName: String,
    val lastName: String,
    val emailAddress: String,
    val password: String,
    val confirmPassword: String,
    val labelsHeading: String,
    val labelsHint: String,
    val columnsHeading: String,
    val columnsHint: String,
    val colspanHeading: String,
    val colspanHint: String,
    val street: String,
    val postal: String,
    val city: String,
    val country: String,
    val stepsHeading: String,
    val stepsHint: String,
    val asideCaption: String,
) : Localized
