package demo.pages.layout

import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.demo.page.Col
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.demo.marker.dataTestAttr
import io.github.shijianjs.ktjs.vaadin.tabsheet.TabSheetSlots
import web.html.HtmlTagName
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.vaadin.themablemixin.addTheme
import demo.CatalogEntry
import demo.Catalog
import demo.Groups
import demo.bi
import demo.ui.PageFrame
import demo.ui.PageMeta
import demo.ui.Readout
import demo.ui.listen
import io.github.shijianjs.ktjs.vaadin.button.ButtonElement
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.icons.registerVaadinIcons
import io.github.shijianjs.ktjs.vaadin.tabsheet.TabSheetEvents
import web.dom.ElementId
import io.github.shijianjs.ktjs.vaadin.button.ButtonVariants
import io.github.shijianjs.ktjs.vaadin.theme.ThemeVariant
import io.github.shijianjs.ktjs.vaadin.tabsheet.TabSheetVariants

internal class TabSheetPage : DemoPage() {

    private val frame = PageFrame(ENTRY)

    /** The basic, prefixed and bordered examples share the same three tabs and panels. */
    private val basicParts = demoTabSheet("tabsheet-basic")
    private val lazyParts = demoTabSheet("tabsheet-lazy", mountPanels = false)
    private val adornedParts = demoTabSheet("tabsheet-adorned")
    private val borderedParts = demoTabSheet("tabsheet-bordered", theme = TabSheetVariants.bordered)

    private val closeAll: ButtonElement = VaadinTagName.button()

    /** The icon-only suffix button: its `aria-label` is an attribute, not text. */
    private val addTab: ButtonElement = VaadinTagName.button()

    init {
        frame.mount(this)
        registerVaadinIcons()

        basicParts.sheet.dataTestAttr.value = "tab-sheet"
        lazyParts.sheet.dataTestAttr.value = "tab-sheet-lazy"

        val basic = SectionBlock.NAME { show() }
        tabSheetTexts.bind(basic.heading) { textContent = it.basicHeading }
        tabSheetTexts.bind(basic.hint) { textContent = it.basicHint }
        val selected = Readout("selected = 0")
        basicParts.sheet.listen(TabSheetEvents.selectedChanged) {
            selected.set("selected = ${basicParts.sheet.selected}")
        }
        basic.body.append(ExampleBox.NAME { add(Col.NAME { add(basicParts.sheet, selected.root) }) })
        body.append(basic.root)

        val lazy = SectionBlock.NAME { show() }
        tabSheetTexts.bind(lazy.heading) { textContent = it.lazyHeading }
        tabSheetTexts.bind(lazy.hint) { textContent = it.lazyHint }
        val visited = mutableSetOf(0)
        val visitedReadout = Readout("visited = [0]")
        lazyParts.sheet.listen(TabSheetEvents.selectedChanged) {
            val index = lazyParts.sheet.selected.toInt()
            val panel = lazyParts.panels.getOrNull(index)
            if (panel != null && visited.add(index)) lazyParts.sheet.append(panel)
            visitedReadout.set("visited = ${visited.sorted().joinToString(", ", "[", "]")}")
        }
        // The initially selected tab counts as visited; the others materialize on first selection.
        lazyParts.sheet.append(lazyParts.panels[0])
        lazy.body.append(ExampleBox.NAME { add(Col.NAME { add(lazyParts.sheet, visitedReadout.root) }) })
        body.append(lazy.root)

        val prefixSuffix = SectionBlock.NAME { show() }
        tabSheetTexts.bind(prefixSuffix.heading) { textContent = it.prefixHeading }
        tabSheetTexts.bind(prefixSuffix.hint) { textContent = it.prefixHint }
        closeAll.slot = TabSheetSlots.prefix
        adornedParts.sheet.append(closeAll)
        addTab.slot = TabSheetSlots.suffix
        addTab.addTheme(ButtonVariants.icon)
        addTab.append(VaadinTagName.icon { icon = "vaadin:plus" })
        adornedParts.sheet.append(addTab)
        prefixSuffix.body.append(ExampleBox.NAME { add(adornedParts.sheet) })
        body.append(prefixSuffix.root)

        val bordered = SectionBlock.NAME { show() }
        tabSheetTexts.bind(bordered.heading) { textContent = it.themeHeading }
        tabSheetTexts.bind(bordered.hint) { textContent = it.themeHint }
        bordered.body.append(ExampleBox.NAME { add(borderedParts.sheet) })
        body.append(bordered.root)

        listOf(basicParts, lazyParts, adornedParts, borderedParts).forEach { parts ->
            parts.tabs.forEachIndexed { index, tab ->
                tabSheetTexts.bind(tab) { textContent = it.tabLabels[index] }
            }
            parts.panels.forEachIndexed { index, panel ->
                tabSheetTexts.bind(panel) { textContent = it.panelContents[index] }
            }
        }

        tabSheetTexts.bind(this) { showCopy(it) }
    }

    /** Writes the page's copy into the nodes that are not bound one by one. */
    private fun showCopy(copy: TabSheetTexts) {
        val meta = ENTRY.meta
        setTitle(meta.titleFor(copy.i18nLang))
        setSummary(meta.summaryFor(copy.i18nLang))

        closeAll.textContent = copy.closeAll
        addTab.ariaLabel = copy.addTab
    }

    companion object : TabSheetPageDefaultReference() {
        val ENTRY: CatalogEntry =
            CatalogEntry(
                id = "tabsheet",
                group = Groups.LAYOUT,
                meta =
                    PageMeta(
                        title = bi("Tab Sheet", "Tab Sheet"),
                        summary =
                            bi(
                                "把 Tabs 与内容面板组合起来，按 selected 下标切换内容。",
                                "Combines Tabs with content panels and switches panels by the selected index.",
                            ),
                        docsUrl = "${Catalog.DOCS_BASE}/tabs",
                        docsNote = bi("Tab Sheet 与 Tabs 共用一页官方文档。", "Tab Sheet shares the Tabs documentation page."),
                        sourcePath = "pages/layout/TabSheetPage.kt",
                    ),
                kitPage = { TabSheetPage.NAME() },
            )

        private val english: TabSheetTexts = TabSheetTexts(
            i18nLang = Langs.EN,
            basicHeading = "Basic usage",
            basicHint = "A Tab Sheet binds tabs to content panels: vaadin-tabs goes into slot=\"tabs\" and each panel points " +
                "at a tab id through its tab attribute; the component handles the switch. When the selected tab has no " +
                "matching panel the component enters a loading state.",
            lazyHeading = "Lazy initialization of tab contents",
            lazyHint = "Create a panel only when its tab is visited: prepare the tab ids up front and append the matching " +
                "panel the first time the tab is selected. The upstream example also shows a loading indicator; this demo " +
                "focuses on the on-demand creation.",
            prefixHeading = "Prefix and suffix",
            prefixHint = "A Tab Sheet exposes prefix / suffix slots for custom content at both ends of the tab bar.",
            themeHeading = "Theme",
            themeHint = "bordered is the Tab Sheet theme variant that draws a border around the tab bar and content.",
            tabLabels = listOf("Dashboard", "Payment", "Shipping"),
            panelContents = listOf(
                "This is the Dashboard tab content",
                "This is the Payment tab content",
                "This is the Shipping tab content",
            ),
            closeAll = "Close all",
            addTab = "Add tab",
        )
        private val chinese: TabSheetTexts = TabSheetTexts(
            i18nLang = Langs.ZH_HANS,
            basicHeading = "基本用法",
            basicHint = "Tab Sheet 把标签与内容面板绑在一起：vaadin-tabs 放进 slot=\"tabs\"，每个面板用 tab 属性指向" +
                "对应 tab 的 id，切换由组件完成。选中的 tab 找不到面板时组件进入 loading 状态。",
            lazyHeading = "内容懒初始化",
            lazyHint = "只为访问过的 tab 创建面板：先准备好 tab 的 id，第一次选中时才把对应面板加进 Tab Sheet。" +
                "上游示例还演示了加载指示器，这里只演示按需创建。",
            prefixHeading = "前缀与后缀",
            prefixHint = "Tab Sheet 提供 prefix / suffix 插槽，把按钮等自定义内容放在标签栏两端。",
            themeHeading = "主题",
            themeHint = "bordered 是 Tab Sheet 的主题变体，会在标签栏与内容区外画一圈边框。",
            tabLabels = listOf("仪表盘", "支付", "配送"),
            panelContents = listOf("这是仪表盘面板的内容。", "这是支付面板的内容。", "这是配送面板的内容。"),
            closeAll = "全部关闭",
            addTab = "新增标签",
        )
        private val tabSheetTexts: Translations<TabSheetTexts> = Translations(
            english,
            chinese,
        )
        /**
         * A three-tab Tab Sheet with one panel per tab; [key] keeps the tab ids unique per example.
         *
         * [mountPanels] is off for the lazy example: its panels exist but stay out of the sheet
         * until the tab is first visited, which is what the example is about.
         */
        private fun demoTabSheet(
            key: String,
            theme: ThemeVariant? = null,
            mountPanels: Boolean = true,
        ): SheetParts {
            val sheet = VaadinTagName.tabsheet()
            if (theme != null) sheet.addTheme(theme)
            val ids = listOf("$key-dashboard", "$key-payment", "$key-shipping")
            val tabs = ids.map { id -> VaadinTagName.tab().apply { this.id = ElementId(id) } }
            val tabsBar = VaadinTagName.tabs { slot = TabSheetSlots.tabs }
            tabs.forEach { tabsBar.append(it) }
            sheet.append(tabsBar)
            val panels =
                ids.map { id ->
                    HtmlTagName.div().apply { setAttribute("tab", id) }
                }
            if (mountPanels) panels.forEach { sheet.append(it) }
            return SheetParts(sheet, tabs, panels)
        }
    }
}
