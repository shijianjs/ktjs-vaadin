package demo.pages.display

import io.github.shijianjs.ktjs.dom.element.invoke
import demo.CatalogEntry
import demo.Catalog
import demo.Groups
import demo.bi
import demo.ui.PageMeta
import demo.ui.REPO_SOURCE_ROOT
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.demo.page.Row
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.demo.marker.dataTestAttr
import io.github.shijianjs.ktjs.dom.element.inlineStyle
import io.github.shijianjs.ktjs.vaadin.inputcontainer.InputContainerSlots
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import web.cssom.Border
import web.cssom.Color
import web.cssom.Globals
import web.cssom.LineStyle
import web.cssom.Outline
import web.cssom.globals.inherit
import web.cssom.pct
import web.cssom.px
import web.cssom.rem
import web.cssom.solid
import web.html.HTMLAnchorElement
import web.html.HTMLElement
import web.html.HtmlTagName

// ---------------------------------------------------------------------------------------------
// Input container (internal element, documented under Text Field)
// ---------------------------------------------------------------------------------------------

/**
 * The input that sits inside a container: no frame of its own, so the container's border and its
 * state are the only chrome a reader sees.
 *
 * `font: inherit` cannot be written through `web.cssom` — the border/background/size longhands each
 * have a typed value, but `font` is a shorthand of seven properties and the generated factories all
 * take concrete sizes rather than the `inherit` keyword, so this one declaration stays a style
 * property. Everything else on this element is a typed value.
 *
 * `StateExample` builds the same input for its own box, so the helper is `internal`, not file-private.
 */
internal fun containerInput(value: String = "") =
    HtmlTagName.input().apply {
        this.value = value
        inlineStyle.apply {
            border = Border(0.px, LineStyle.solid)
            outline = Outline(0.px, LineStyle.solid)
            backgroundColor = Color("transparent")
            color = Color("inherit")
            width = 100.pct
        }
        inlineStyle.font = inherit
    }

/**
 * The page on kit blocks: nodes are built once and a language switch only rewrites their text.
 *
 * The three state containers carry no text of their own except what a reader typed; their labels are
 * the captions below them, and the input's value repeats the caption so the state is legible.
 */
internal class InputContainerPage : DemoPage() {
    private val meta: PageMeta = ENTRY.meta

    private val basicContainer: HTMLElement = VaadinTagName.inputContainer().apply {
        dataTestAttr.value = "input-container"
        append(VaadinTagName.icon { icon = "lumo:search" }.apply { slot = InputContainerSlots.prefix })
        append(containerInput())
        append(VaadinTagName.icon { icon = "lumo:checkmark" }.apply { slot = InputContainerSlots.suffix })
    }

    private val readOnly = StateExample(readOnly = true)

    private val invalid = StateExample(invalid = true)

    private val disabled = StateExample(disabled = true)

    private val links = mutableListOf<HTMLAnchorElement>()

    init {
        val docs = HtmlTagName.a { textContent = ""; href = meta.docsUrlFor(Langs.EN) }
        val source = HtmlTagName.a { textContent = ""; href = "$REPO_SOURCE_ROOT/${meta.sourcePath}" }
        val api = HtmlTagName.a { textContent = ""; href = Catalog.componentApiUrl(ENTRY.id) }
        links += docs
        links += source
        links += api
        addLink(inputContainerTexts.bind(docs) { textContent = it.docsLink })
        addLink(inputContainerTexts.bind(source) { textContent = it.sourceLink })
        addLink(inputContainerTexts.bind(api) { textContent = it.apiLink })

        val basic = SectionBlock.NAME { show() }
        inputContainerTexts.bind(basic.heading) { textContent = it.basicTitle }
        inputContainerTexts.bind(basic.hint) { textContent = it.basicHint }
        basic.body.append(ExampleBox.NAME { add(basicContainer) })
        body.append(basic.root)

        val states = SectionBlock.NAME { show() }
        inputContainerTexts.bind(states.heading) { textContent = it.statesTitle }
        inputContainerTexts.bind(states.hint) { textContent = it.statesHint }
        inputContainerTexts.bind(readOnly.caption) { textContent = it.readOnly }
        inputContainerTexts.bind(invalid.caption) { textContent = it.invalid }
        inputContainerTexts.bind(disabled.caption) { textContent = it.disabled }
        states.body.append(ExampleBox.NAME { add(Row.NAME { add(readOnly.root, invalid.root, disabled.root) }) })
        body.append(states.root)

        inputContainerTexts.bind(this) { showCopy(it) }
    }

    /** Writes the page's copy into the nodes that are not bound one by one. */
    private fun showCopy(copy: InputContainerTexts) {
        val copy = inputContainerTexts[copy.i18nLang]
        readOnly.input.value = copy.readOnly
        invalid.input.value = copy.invalid
        disabled.input.value = copy.disabled
        setTitle(meta.titleFor(copy.i18nLang))
        setSummary(meta.summaryFor(copy.i18nLang))
        links.first().href = meta.docsUrlFor(copy.i18nLang)
    }

    companion object : InputContainerPageDefaultReference() {
        val ENTRY: CatalogEntry =
            CatalogEntry(
                id = "input-container",
                group = Groups.DISPLAY,
                meta =
                    PageMeta(
                        title = bi("Input Container", "Input Container"),
                        summary =
                            bi(
                                "输入类字段的底层容器：前缀 / 后缀插槽、invalid 与 readonly 状态。",
                                "Low-level container for input fields: prefix/suffix slots plus invalid and readonly states.",
                            ),
                        docsUrl = "${Catalog.DOCS_BASE}/text-field",
                        docsNote =
                            bi(
                                "vaadin-input-container 是内部基础元素，官方文档见 Text Field。",
                                "vaadin-input-container is an internal building block; the official documentation is under Text Field.",
                            ),
                        sourcePath = "pages/display/InputContainerPage.kt",
                    ),
                kitPage = { InputContainerPage.NAME() },
            )

        // ---------------------------------------------------------------------------------------------
        // The same page on kit blocks
        // ---------------------------------------------------------------------------------------------

        private val inputContainerEnglish: InputContainerTexts = InputContainerTexts(
            i18nLang = Langs.EN,
            docsLink = "Vaadin documentation",
            sourceLink = "Kotlin source",
            apiLink = "Kotlin API reference",
            basicTitle = "Basic usage",
            basicHint = "The container only handles layout and state; the input element is supplied by the caller. " +
                "The prefix/suffix slots hold icons or buttons.",
            statesTitle = "States",
            statesHint = "The readonly / invalid / disabled properties map directly to visual states.",
            readOnly = "Read-only",
            invalid = "Invalid",
            disabled = "Disabled",
        )
        private val inputContainerChinese: InputContainerTexts = InputContainerTexts(
            i18nLang = Langs.ZH_HANS,
            docsLink = "Vaadin 官方文档",
            sourceLink = "查看 Kotlin 源码",
            apiLink = "Kotlin API 文档",
            basicTitle = "基本用法",
            basicHint = "容器只负责布局与状态，输入元素由使用方提供；prefix / suffix 插槽放图标或按钮。",
            statesTitle = "状态",
            statesHint = "readonly / invalid / disabled 三个属性直接对应视觉状态。",
            readOnly = "只读",
            invalid = "无效",
            disabled = "禁用",
        )
        private val inputContainerTexts: Translations<InputContainerTexts> = Translations(
            inputContainerEnglish,
            inputContainerChinese,
        )
    }
}
