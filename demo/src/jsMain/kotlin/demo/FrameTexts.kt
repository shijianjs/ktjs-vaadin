package demo

import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Localized
import io.github.shijianjs.ktjs.dom.i18n.Translations

/**
 * The three links every page frame carries, in one language.
 *
 * The labels are the site's, not a page's: sixty pages show the same three links, so they cannot live
 * in sixty text tables. A page's [PageFrame][demo.ui.PageFrame] reads this table when it is shown.
 */
internal class FrameTexts(
    override val i18nLang: Lang,
    val docsLink: String,
    val sourceLink: String,
    val apiLink: String,
) : Localized {

    companion object {

    private val english: FrameTexts = FrameTexts(
        i18nLang = Langs.EN,
        docsLink = "Vaadin documentation",
        sourceLink = "Kotlin source",
        apiLink = "Kotlin API reference",
    )


    private val chinese: FrameTexts = FrameTexts(
        i18nLang = Langs.ZH_HANS,
        docsLink = "Vaadin 官方文档",
        sourceLink = "查看 Kotlin 源码",
        apiLink = "Kotlin API 文档",
    )

    /** The frame's copy per language. */

    val translations: Translations<FrameTexts> = Translations(
        english,
        chinese,
    )
    }
}
