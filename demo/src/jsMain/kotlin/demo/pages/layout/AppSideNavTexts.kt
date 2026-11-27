package demo.pages.layout

import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Localized

/** The seven destinations of the shared side navigation, in one language. */
internal class AppSideNavTexts(
    override val i18nLang: Lang,
    val dashboard: String,
    val orders: String,
    val customers: String,
    val products: String,
    val documents: String,
    val tasks: String,
    val analytics: String,
) : Localized
