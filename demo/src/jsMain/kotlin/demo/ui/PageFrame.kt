package demo.ui

import demo.CatalogEntry
import demo.Catalog
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.demo.page.opensInNewTab
import io.github.shijianjs.ktjs.dom.element.invoke
import web.html.HTMLAnchorElement
import web.html.HTMLElement
import web.html.HtmlTagName
import demo.FrameTexts

internal const val REPO_SOURCE_ROOT = "https://github.com/shijianjs/ktjs-vaadin/blob/main/demo/src/jsMain/kotlin/demo"

/**
 * The frame of a catalog page: the three links every page carries and, when the entry says so, the
 * note explaining the documentation link.
 *
 * The links are built once and bound to [FrameTexts.translations], so a language switch rewrites the labels in place
 * and re-reads the language of the documentation URL — the page never passes a language down, and a
 * switch does not build a second frame next to the first.
 *
 * The title and the summary are not here: they are the page's own copy, taken from its text table.
 */
internal class PageFrame(private val entry: CatalogEntry) {
    private val meta: PageMeta get() = entry.meta

    private val docsLink: HTMLAnchorElement = HtmlTagName.a { opensInNewTab() }

    private val sourceLink: HTMLAnchorElement =
        HtmlTagName.a {
            href = "$REPO_SOURCE_ROOT/${meta.sourcePath}"
            opensInNewTab()
        }

    private val apiLink: HTMLAnchorElement = HtmlTagName.a { href = Catalog.componentApiUrl(entry.id) }

    /**
     * The note explains the docs link rather than being one, so it belongs to the body; the link row
     * accepts anchors only and gives every node it takes the link class.
     */
    private val note: HTMLElement? = if (meta.docsNoteFor(Langs.EN) == null) null else HtmlTagName.p()

    init {
        FrameTexts.translations.bind(docsLink) {
            textContent = it.docsLink
            href = meta.docsUrlFor(it.i18nLang)
        }
        FrameTexts.translations.bind(sourceLink) { textContent = it.sourceLink }
        FrameTexts.translations.bind(apiLink) { textContent = it.apiLink }
        note?.let { line -> FrameTexts.translations.bind(line) { textContent = meta.docsNoteFor(it.i18nLang) ?: "" } }
    }

    /** Adds the frame to [page]; its copy is already bound, so mounting is the only step. */
    fun mount(page: DemoPage) {
        page.addSheet(TEXT_SHEET)
        page.addLink(docsLink)
        page.addLink(sourceLink)
        page.addLink(apiLink)
        note?.let { page.body.append(it) }
    }
}
