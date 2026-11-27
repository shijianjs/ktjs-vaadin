package demo.pages.layout

import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Localized

/** Every string this page shows, in one language. */
internal class BreadcrumbsTexts(
    override val i18nLang: Lang,
    val basicHeading: String,
    val basicHint: String,
    val home: String,
    val components: String,
    val breadcrumbs: String,
    val itemsHeading: String,
    val itemsHint: String,
    val orders: String,
    val orderDetails: String,
    val overflowHeading: String,
    val overflowHint: String,
    val catalog: String,
    val electronics: String,
    val computers: String,
    val laptops: String,
    val i18nHeading: String,
    val i18nHint: String,
    val moreItems: String,
    val a11yHeading: String,
    val a11yHint: String,
    val a11yNavigation: String,
    val a11yCurrent: String,
    val a11yFocusable: String,
    val a11yOverflow: String,
) : Localized
