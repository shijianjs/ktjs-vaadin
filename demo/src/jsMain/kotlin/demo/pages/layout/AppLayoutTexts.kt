package demo.pages.layout

import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Localized

/** Every string this page shows, in one language. */
internal class AppLayoutTexts(
    override val i18nLang: Lang,
    val basicHeading: String,
    val basicHint: String,
    val myApp: String,
    val contentText: String,
    val navbarHeading: String,
    val navbarHint: String,
    val dashboard: String,
    val orders: String,
    val customers: String,
    val products: String,
    val contentArea: String,
    val placementHeading: String,
    val placementHint: String,
    val dashboardContent: String,
    val togglePrimary: String,
    val scrollingHeading: String,
    val scrollingHint: String,
    val autoHeight: String,
    val fixedHeight: String,
    val bottomHeading: String,
    val bottomHint: String,
    val viewTitleContent: String,
    val secondaryHeading: String,
    val secondaryHint: String,
    val all: String,
    val open: String,
    val completed: String,
    val cancelled: String,
    val orderList: String,
) : Localized
