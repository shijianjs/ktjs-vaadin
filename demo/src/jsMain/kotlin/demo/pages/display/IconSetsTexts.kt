package demo.pages.display

import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Localized

/** Every string this page shows, in one language. */
internal class IconSetsTexts(
    override val i18nLang: Lang,
    val vaadinHeading: String,
    val vaadinHint: String,
    val notifications: String,
    val lumoHeading: String,
    val lumoHint: String,
    val mixingHeading: String,
    val mixingHint: String,
    val a11yHeading: String,
    val a11yHint: String,
    val closeDialog: String,
    val favorite: String,
    val favoriteCaption: String,
    val favoriteNote: String,
    val standaloneHeading: String,
    val standaloneHint: String,
    val spritesHeading: String,
    val spritesHint: String,
    val paddingHeading: String,
    val paddingHint: String,
    val generatorHeading: String,
    val generatorHint: String,
    val generatorCaption: String,
) : Localized
