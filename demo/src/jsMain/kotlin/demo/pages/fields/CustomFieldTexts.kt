package demo.pages.fields

import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Localized

/** Every string this page shows, in one language. */
internal class CustomFieldTexts(
    override val i18nLang: Lang,
    val basicHeading: String,
    val basicHint: String,
    val periodLabel: String,
    val periodHelper: String,
    val startDate: String,
    val endDate: String,
    val empty: String,
    val valuePrefix: String,
    val valueEmpty: String,
    val startBeforeEnd: String,
    val spanTooLong: String,
    val validate: String,
    val formatHeading: String,
    val formatHint: String,
    val firstName: String,
    val lastName: String,
    val fullName: String,
    val fullNameHelper: String,
    val nativeHeading: String,
    val nativeHint: String,
    val payment: String,
    val cardholder: String,
    val cardNumber: String,
    val securityCode: String,
    val paymentEmpty: String,
    val paymentPrefix: String,
    val stylesHeading: String,
    val stylesHint: String,
    val price: String,
    val priceHelper: String,
    val amount: String,
    val currency: String,
) : Localized
