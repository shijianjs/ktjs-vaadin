package demo.pages.display

import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Localized

/** Every string this page shows, in one language. */
internal class AvatarGroupTexts(
    override val i18nLang: Lang,
    val basicHeading: String,
    val basicHint: String,
    val limitHeading: String,
    val limitHint: String,
    val coloursHeading: String,
    val coloursHint: String,
    val i18nHeading: String,
    val i18nHint: String,
    val anonymous: String,
    val activeOne: String,
    val activeMany: String,
    val joined: String,
    val left: String,
    val addMember: String,
    val removeMember: String,
) : Localized
