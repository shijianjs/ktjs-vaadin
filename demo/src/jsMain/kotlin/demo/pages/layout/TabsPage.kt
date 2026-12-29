package demo.pages.layout

import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.demo.page.Col
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.demo.marker.dataTestAttr
import web.cssom.Margin
import web.cssom.functions.`var`
import web.cssom.pct
import web.cssom.px
import web.cssom.rem
import web.html.HTMLElement
import web.html.HtmlTagName
import io.github.shijianjs.ktjs.dom.element.inlineStyle
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.vaadin.lumostyles.LumoCustomProperties
import io.github.shijianjs.ktjs.vaadin.themablemixin.addTheme
import demo.CatalogEntry
import demo.Catalog
import demo.Groups
import demo.bi
import demo.ui.EventLog
import demo.ui.PageFrame
import demo.ui.PageMeta
import demo.ui.listen
import io.github.shijianjs.ktjs.vaadin.a11ybase.ListOrientations
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.icons.registerVaadinIcons
import io.github.shijianjs.ktjs.vaadin.tabs.TabElement
import io.github.shijianjs.ktjs.vaadin.tabs.TabsElement
import io.github.shijianjs.ktjs.vaadin.tabs.TabsEvents
import web.cssom.ClassName
import io.github.shijianjs.ktjs.vaadin.badge.BadgeVariants
import io.github.shijianjs.ktjs.vaadin.tabs.TabVariants
import io.github.shijianjs.ktjs.vaadin.tabs.TabsVariants
import io.github.shijianjs.ktjs.vaadin.theme.name

internal class TabsPage : DemoPage() {

    private val frame = PageFrame(ENTRY)

    private val log = EventLog(4)

    private val contentTabs = VaadinTagName.tabs()

    private val contentPages: MutableList<Pair<String, (TabsTexts) -> String>> = mutableListOf()

    private val content = HtmlTagName.p().apply { className = TABS_CONTENT_TEXT }

    init {
        frame.mount(this)
        registerVaadinIcons()

        fun tab(copy: (TabsTexts) -> String): TabElement =
            VaadinTagName.tab().also { node -> tabsTexts.bind(node) { node.textContent = copy(it) } }

        fun tabsOf(
            vararg copy: (TabsTexts) -> String,
            configure: TabsElement.() -> Unit = {},
        ): TabsElement =
            VaadinTagName.tabs(configure).apply { copy.forEach { append(tab(it)) } }

        fun labelledTabs(
            vararg copy: (TabsTexts) -> String,
            configure: TabsElement.() -> Unit = {},
        ): TabsElement = tabsOf(*copy, configure = configure)

        val basic = SectionBlock.NAME { show() }
        tabsTexts.bind(basic.heading) { textContent = it.basicHeading }
        tabsTexts.bind(basic.hint) { textContent = it.basicHint }
        val tabs = tabsOf({ it.details }, { it.payment }, { it.shipping })
        tabs.dataTestAttr.value = "tabs"
        log.placeholder("")
        tabs.listen(TabsEvents.selectedChanged) {
            log.add(tabsTexts.current.selectedChanged(tabs.selected.toInt()))
        }
        basic.body.append(ExampleBox.NAME { add(Col.NAME { add(tabs, log.root) }) })
        body.append(basic.root)

        val states = SectionBlock.NAME { show() }
        tabsTexts.bind(states.heading) { textContent = it.statesHeading }
        tabsTexts.bind(states.hint) { textContent = it.statesHint }
        val stateTabs = tabsOf({ it.selected }, { it.unselected })
        stateTabs.dataTestAttr.value = "tabs-states"
        stateTabs.append(tab { it.disabled }.also { it.disabled = true })
        states.body.append(ExampleBox.NAME { add(stateTabs) })
        body.append(states.root)

        val orientationSection = SectionBlock.NAME { show() }
        tabsTexts.bind(orientationSection.heading) { textContent = it.orientationHeading }
        tabsTexts.bind(orientationSection.hint) { textContent = it.orientationHint }
        val horizontalTabs =
            tabsOf({ it.analytics }, { it.customers }, { it.dashboards }, { it.documents }, { it.orders }).apply {
                dataTestAttr.value = "tabs-horizontal"
                inlineStyle.maxWidth = 100.pct
                inlineStyle.width = 400.px
            }
        val hiddenScrollTabs =
            labelledTabs(
                { it.analytics },
                { it.customers },
                { it.dashboards },
                { it.documents },
                { it.orders },
                { it.products },
                { it.tasks },
            ).apply {
                addTheme(TabsVariants.hideScrollButtons)
                dataTestAttr.value = "tabs-hide-scroll-buttons"
                inlineStyle.maxWidth = 100.pct
                inlineStyle.width = 400.px
            }
        val verticalTabs =
            labelledTabs(
                { it.analytics },
                { it.customers },
                { it.dashboards },
                { it.documents },
                { it.orders },
                { it.products },
                { it.tasks },
                configure = { this.orientation = ListOrientations.vertical },
            ).apply {
                dataTestAttr.value = "tabs-vertical"
                inlineStyle.height = 240.px
                inlineStyle.width = 240.px
            }
        orientationSection.body.append(
            ExampleBox.NAME { add(newCaption { it.horizontalCaption }, horizontalTabs) },
            ExampleBox.NAME { add(newCaption { it.hiddenCaptions }, hiddenScrollTabs) },
            ExampleBox.NAME { add(newCaption { it.verticalCaption }, verticalTabs) },
        )
        body.append(orientationSection.root)

        val icons = SectionBlock.NAME { show() }
        tabsTexts.bind(icons.heading) { textContent = it.iconsHeading }
        tabsTexts.bind(icons.hint) { textContent = it.iconsHint }
        fun iconTab(icon: String, copy: (TabsTexts) -> String, onTop: Boolean): TabElement =
            VaadinTagName.tab().apply {
                if (onTop) addTheme(TabVariants.iconOnTop)
                val span = HtmlTagName.span()
                tabsTexts.bind(span) { span.textContent = copy(it) }
                append(VaadinTagName.icon { this.icon = icon }, span)
            }
        val iconEntries: List<Pair<String, (TabsTexts) -> String>> =
            listOf(
                "vaadin:user" to { copy: TabsTexts -> copy.profile },
                "vaadin:cog" to { copy: TabsTexts -> copy.settings },
                "vaadin:bell" to { copy: TabsTexts -> copy.notifications },
            )
        val iconTabs = VaadinTagName.tabs()
        iconTabs.dataTestAttr.value = "tabs-icons"
        val verticalIconTabs = VaadinTagName.tabs { orientation = ListOrientations.vertical }
        verticalIconTabs.dataTestAttr.value = "tabs-icons-vertical"
        iconEntries.forEach { (icon, copy) ->
            iconTabs.append(iconTab(icon, copy, onTop = true))
            verticalIconTabs.append(iconTab(icon, copy, onTop = false))
        }
        val badgeTabs = VaadinTagName.tabs()
        badgeTabs.dataTestAttr.value = "tabs-badges"
        listOf(
            ({ copy: TabsTexts -> copy.open }) to 24.0,
            ({ copy: TabsTexts -> copy.completed }) to 49.0,
            ({ copy: TabsTexts -> copy.cancelled }) to 5.0,
        ).forEach { (copy, count) ->
            val span = HtmlTagName.span()
            tabsTexts.bind(span) { span.textContent = copy(it) }
            badgeTabs.append(
                VaadinTagName.tab {
                    append(span, VaadinTagName.badge { number = count }.addTheme(BadgeVariants.filled))
                },
            )
        }
        icons.body.append(
            ExampleBox.NAME { add(newCaption { it.iconsHorizontalCaption }, iconTabs) },
            ExampleBox.NAME { add(newCaption { it.iconsVerticalCaption }, verticalIconTabs) },
            ExampleBox.NAME { add(newCaption { it.badgesCaption }, badgeTabs) },
        )
        body.append(icons.root)

        val themes = SectionBlock.NAME { show() }
        tabsTexts.bind(themes.heading) { textContent = it.themesHeading }
        tabsTexts.bind(themes.hint) { textContent = it.themesHint }
        listOf(TabsVariants.centered, TabsVariants.equalWidthTabs, TabsVariants.minimal, TabsVariants.small)
            .forEach { variant ->
            themes.body.append(
                ExampleBox.NAME { show(variant.name); add(tabsOf({ it.details }, { it.payment }, { it.shipping }).apply {
                        addTheme(variant)
                        dataTestAttr.value = "tabs-theme-${variant.name}"
                    }) },
            )
        }
        body.append(themes.root)

        val focus = SectionBlock.NAME { show() }
        tabsTexts.bind(focus.heading) { textContent = it.focusHeading }
        tabsTexts.bind(focus.hint) { textContent = it.focusHint }
        val focusTabs = tabsOf({ it.details }, { it.payment }, { it.shipping })
        focusTabs.dataTestAttr.value = "tabs-focus-ring"
        focusTabs.firstElementChild?.setAttribute("focus-ring", "")
        focus.body.append(ExampleBox.NAME { add(focusTabs) })
        body.append(focus.root)

        val switching = SectionBlock.NAME { show() }
        tabsTexts.bind(switching.heading) { textContent = it.switchingHeading }
        tabsTexts.bind(switching.hint) { textContent = it.switchingHint }
        contentTabs.dataTestAttr.value = "tabs-content"
        contentPages += "dashboard" to { copy: TabsTexts -> copy.dashboard }
        contentPages += "payment" to { copy: TabsTexts -> copy.payment }
        contentPages += "shipping" to { copy: TabsTexts -> copy.shipping }
        contentPages.forEach { (_, copy) -> contentTabs.append(tab(copy)) }
        contentTabs.listen(TabsEvents.selectedChanged) { showContent() }
        switching.body.append(ExampleBox.NAME { add(Col.NAME { add(contentTabs, content) }) })
        body.append(switching.root)

        tabsTexts.bind(this) { showCopy(it) }
    }

    /** A paragraph above an example, used where the caption is copy rather than a CSS snippet. */
    private fun newCaption(copy: (TabsTexts) -> String): HTMLElement =
        HtmlTagName.p().apply {
            inlineStyle.margin = Margin(0.px, 0.px, 0.75.rem)
            inlineStyle.fontSize = 0.8125.rem
            inlineStyle.color = `var`(LumoCustomProperties.SECONDARY_TEXT_COLOR)
            tabsTexts.bind(this) { textContent = copy(it) }
        }

    /** Writes the page's copy into the nodes that are not bound one by one. */
    private fun showCopy(copy: TabsTexts) {
        val meta = ENTRY.meta
        setTitle(meta.titleFor(copy.i18nLang))
        setSummary(meta.summaryFor(copy.i18nLang))

        showContent()
    }

    private fun showContent() {
        val copy = tabsTexts.current
        val index = contentTabs.selected.toInt()
        val name = contentPages.getOrNull(index)?.let { it.second(copy) }
        content.textContent = if (name == null) copy.dashboardContent else copy.contentFor(name)
    }

    companion object : TabsPageDefaultReference() {
        val ENTRY: CatalogEntry =
            CatalogEntry(
                id = "tabs",
                group = Groups.LAYOUT,
                meta =
                    PageMeta(
                        title = bi("Tabs", "Tabs"),
                        summary =
                            bi(
                                "标签栏：selected 是下标，支持横向 / 纵向与 equal-width 变体。",
                                "Tab bar: selected is the index; horizontal / vertical and equal-width variants are " +
                                    "supported.",
                            ),
                        docsUrl = "${Catalog.DOCS_BASE}/tabs",
                        sourcePath = "pages/layout/TabsPage.kt",
                    ),
                kitPage = { TabsPage.NAME() },
            )

        private val english: TabsTexts =
            TabsTexts(
                i18nLang = Langs.EN,
                basicHeading = "Basic usage",
                basicHint = "Tabs group content into sections the user can switch between in place, without " +
                    "loading another page. selected holds the active index and selected-changed fires on every " +
                    "switch.",
                details = "Details",
                payment = "Payment",
                shipping = "Shipping",
                selectedChanged = { "selected-changed · $it" },
                statesHeading = "States",
                statesHint = "A tab is selected, unselected or disabled. Disabled tabs cannot be focused and " +
                    "keyboard navigation skips them; disabling instead of hiding keeps the layout stable and still " +
                    "tells users that the item exists.",
                selected = "Selected",
                unselected = "Unselected",
                disabled = "Disabled",
                orientationHeading = "Orientation and overflow",
                orientationHint = "Horizontal tabs suit a small number of items; on overflow they scroll and show " +
                    "scroll buttons on both ends by default, while hide-scroll-buttons removes them (not recommended " +
                    "on non-touch devices). Vertical tabs have no scroll buttons and are easier to scan when there " +
                    "are many items, but Tab Sheets do not support them.",
                analytics = "Analytics",
                customers = "Customers",
                dashboards = "Dashboards",
                documents = "Documents",
                orders = "Orders",
                products = "Products",
                tasks = "Tasks",
                horizontalCaption = "Horizontal: scroll buttons appear on overflow",
                hiddenCaptions = "Scroll buttons hidden (hide-scroll-buttons)",
                verticalCaption = "Vertical: no scroll buttons",
                iconsHeading = "Icons and other content",
                iconsHint = "A tab can hold icons, badges and almost any other element. Horizontal tabs work best " +
                    "with the icon above the label (icon-on-top, Lumo only), vertical tabs with the icon beside it; " +
                    "icon-only labels need a tooltip or an aria-label.",
                profile = "Profile",
                settings = "Settings",
                notifications = "Notifications",
                iconsHorizontalCaption = "Horizontal tabs: icon above the label",
                iconsVerticalCaption = "Vertical tabs: icon beside the label",
                badgesCaption = "Other elements: badges",
                open = "Open",
                completed = "Completed",
                cancelled = "Cancelled",
                themesHeading = "Theme variants",
                themesHint = "centered arranges the tabs in the middle, equal-width-tabs gives every tab the same " +
                    "width, minimal drops the tab bar background and small reduces the size.",
                focusHeading = "Focus and keyboard",
                focusHint = "Keyboard focus draws the focus ring (focus-ring). Arrow keys move the focus between " +
                    "tabs and Enter or Space selects the focused tab; disabled tabs are skipped.",
                switchingHeading = "Content switching without Tab Sheet",
                switchingHint = "When the tabs must be structurally separated from their content, switch the " +
                    "content on selected-changed yourself; when they can stay together, a Tab Sheet owns that logic.",
                dashboard = "Dashboard",
                dashboardContent = "This is the Dashboard content.",
                contentFor = { "This is the $it content." },
            )
        private val chinese: TabsTexts =
            TabsTexts(
                i18nLang = Langs.ZH_HANS,
                basicHeading = "基本用法",
                basicHint = "标签页把内容分组到几个可切换的小节里，适合在同一块界面里就地切换、而不必加载新页面。" +
                    "selected 是当前下标，切换时触发 selected-changed。",
                details = "明细",
                payment = "支付",
                shipping = "配送",
                selectedChanged = { "selected-changed · $it" },
                statesHeading = "状态",
                statesHint = "tab 可以是选中、未选中或禁用。禁用的 tab 无法聚焦，键盘导航会跳过它；用禁用代替隐藏" +
                    "既能避免布局跳动，也让用户知道该项存在。",
                selected = "已选中",
                unselected = "未选中",
                disabled = "已禁用",
                orientationHeading = "方向与溢出",
                orientationHint = "横向标签适合少量条目，溢出时可以横向滚动，默认在两端显示滚动按钮；" +
                    "hide-scroll-buttons 去掉这些按钮（非触屏设备上不建议）。纵向标签没有滚动按钮，条目多时更容易" +
                    "扫视，但 Tab Sheet 不支持纵向。",
                analytics = "分析",
                customers = "客户",
                dashboards = "仪表盘",
                documents = "文档",
                orders = "订单",
                products = "产品",
                tasks = "任务",
                horizontalCaption = "横向：溢出时显示滚动按钮",
                hiddenCaptions = "隐藏滚动按钮（hide-scroll-buttons）",
                verticalCaption = "纵向：没有滚动按钮",
                iconsHeading = "图标与其他内容",
                iconsHint = "tab 里可以放图标、徽标等几乎任意元素。横向标签通常把图标放在文字上方（icon-on-top，" +
                    "仅 Lumo），纵向标签则图标与文字并排；只有图标时要用 Tooltip 或 aria-label 补上文字说明。",
                profile = "个人资料",
                settings = "设置",
                notifications = "通知",
                iconsHorizontalCaption = "横向标签：图标在文字上方",
                iconsVerticalCaption = "纵向标签：图标与文字并排",
                badgesCaption = "其他元素：徽标",
                open = "待处理",
                completed = "已完成",
                cancelled = "已取消",
                themesHeading = "主题变体",
                themesHint = "centered 让标签居中排列，equal-width-tabs 让各标签等宽，minimal 去掉标签栏背景，" +
                    "small 缩小尺寸。",
                focusHeading = "焦点与键盘",
                focusHint = "键盘聚焦时 tab 显示焦点环（focus-ring）。聚焦后左右方向键在 tab 之间移动焦点，" +
                    "Enter 或空格选中当前聚焦的 tab；禁用的 tab 会被跳过。",
                switchingHeading = "不使用 Tab Sheet 切换内容",
                switchingHint = "结构上必须把标签与内容分开时，用 selected-changed 自己切换内容；能放在一起时" +
                    "优先用 Tab Sheet，切换逻辑由组件负责。",
                dashboard = "仪表盘",
                dashboardContent = "这是仪表盘的内容。",
                contentFor = { "这是「$it」的内容。" },
            )
        private val TABS_CONTENT_TEXT: ClassName = ClassName("tabs-content__text")
        private val tabsTexts: Translations<TabsTexts> = Translations(
            english,
            chinese,
        )
    }
}
