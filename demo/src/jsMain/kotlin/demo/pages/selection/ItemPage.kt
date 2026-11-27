package demo.pages.selection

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
import io.github.shijianjs.ktjs.demo.page.Col
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.demo.page.Readout
import io.github.shijianjs.ktjs.demo.marker.dataTestAttr
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import web.dom.clickEvent
import web.events.addHandler
import web.html.HTMLAnchorElement
import web.html.HtmlTagName

/**
 * The same page on kit blocks.
 *
 * The nodes are created once and the switch only rewrites their text, so a language change keeps the
 * examples' state — the item someone toggled stays toggled.
 */
internal class ItemPage : DemoPage() {
    private val meta: PageMeta = ENTRY.meta

    private val readout = Readout.NAME { show("selected = true") }

    private val itemOne = VaadinTagName.item { value = "one" }.apply {
        dataTestAttr.value = "item-one"
        itemTexts.bind(this) { textContent = it.itemLabel }
    }

    private val itemTwo = VaadinTagName.item()

    private val itemThree = VaadinTagName.item { disabled = true }

    private val selectedItem = VaadinTagName.item { selected = true }

    private val links = mutableListOf<HTMLAnchorElement>()

    init {
        val docs = HtmlTagName.a { textContent = ""; href = meta.docsUrlFor(Langs.EN) }
        val source = HtmlTagName.a { textContent = ""; href = "$REPO_SOURCE_ROOT/${meta.sourcePath}" }
        val api = HtmlTagName.a { textContent = ""; href = Catalog.componentApiUrl(ENTRY.id) }
        links += docs
        links += source
        links += api
        addLink(itemTexts.bind(docs) { textContent = it.docsLink })
        addLink(itemTexts.bind(source) { textContent = it.sourceLink })
        addLink(itemTexts.bind(api) { textContent = it.apiLink })

        val basic = SectionBlock.NAME { show() }
        itemTexts.bind(basic.heading) { textContent = it.basicTitle }
        itemTexts.bind(basic.hint) { textContent = it.basicHint }
        itemTexts.bind(itemTwo) { textContent = it.itemSlot }
        itemTexts.bind(itemThree) { textContent = it.itemDisabled }
        basic.body.append(ExampleBox.NAME { add(Row.NAME { add(itemOne, itemTwo, itemThree) }) })
        body.append(basic.root)

        val selection = SectionBlock.NAME { show() }
        itemTexts.bind(selection.heading) { textContent = it.selectedTitle }
        itemTexts.bind(selection.hint) { textContent = it.selectedHint }
        itemTexts.bind(selectedItem) { textContent = it.selectedItem }
        val toggle = VaadinTagName.button()
        itemTexts.bind(toggle) { textContent = it.toggle }
        toggle.clickEvent.addHandler {
            selectedItem.selected = !selectedItem.selected
            readout.set("selected = ${selectedItem.selected}")
        }
        selection.body.append(
            ExampleBox.NAME { add(Col.NAME { add(selectedItem, toggle) }) },
            readout.root,
        )
        body.append(selection.root)

        itemTexts.bind(this) { showCopy(it) }
    }

    /** Writes the page's copy into the nodes that are not bound one by one. */
    private fun showCopy(copy: ItemTexts) {
        setTitle(meta.titleFor(copy.i18nLang))
        setSummary(meta.summaryFor(copy.i18nLang))
        // The docs URL itself follows the language (`/latest/zh/` vs `/latest/`).
        links.first().href = meta.docsUrlFor(copy.i18nLang)
    }

    companion object : ItemPageDefaultReference() {
        val ENTRY: CatalogEntry =
            CatalogEntry(
                id = "item",
                group = Groups.SELECTION,
                meta =
                    PageMeta(
                        title = bi("Item", "Item"),
                        summary =
                            bi(
                                "List Box / Select / Context Menu 使用的条目元素，也可以单独使用。",
                                "Item element used by List Box / Select / Context Menu; it also works on its own.",
                            ),
                        docsUrl = "${Catalog.DOCS_BASE}/list-box",
                        docsNote =
                            bi(
                                "vaadin-item 没有独立文档页面，用法见 List Box。",
                                "vaadin-item has no dedicated documentation page; see List Box.",
                            ),
                        sourcePath = "pages/selection/ItemPage.kt",
                    ),
                kitPage = { ItemPage.NAME() },
            )

        private val itemEnglish: ItemTexts = ItemTexts(
            i18nLang = Langs.EN,
            docsLink = "Vaadin documentation",
            sourceLink = "Kotlin source",
            apiLink = "Kotlin API reference",
            basicTitle = "Standalone use",
            basicHint = "vaadin-item is usually created inside List Box / Select / Context Menu; this page shows " +
                "its properties on its own.",
            itemLabel = "Item with a label",
            itemSlot = "Default slot text",
            itemDisabled = "Disabled",
            selectedTitle = "Selected state",
            selectedHint = "selected is purely visual; the item does not maintain selection logic itself.",
            selectedItem = "Selected item",
            toggle = "Toggle selected",
        )
        private val itemChinese: ItemTexts = ItemTexts(
            i18nLang = Langs.ZH_HANS,
            docsLink = "Vaadin 官方文档",
            sourceLink = "查看 Kotlin 源码",
            apiLink = "Kotlin API 文档",
            basicTitle = "独立使用",
            basicHint = "vaadin-item 通常由 List Box / Select / Context Menu 内部创建；这里单独展示它的属性。",
            itemLabel = "带 label 的条目",
            itemSlot = "默认插槽文本",
            itemDisabled = "已禁用",
            selectedTitle = "选中状态",
            selectedHint = "selected 只是视觉状态，条目本身不维护选中逻辑。",
            selectedItem = "被选中的条目",
            toggle = "切换 selected",
        )
        private val itemTexts: Translations<ItemTexts> = Translations(
            itemEnglish,
            itemChinese,
        )
    }
}
