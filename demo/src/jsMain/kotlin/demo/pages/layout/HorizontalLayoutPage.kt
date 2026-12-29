package demo.pages.layout

import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.dom.element.inlineStyle
import io.github.shijianjs.ktjs.vaadin.horizontallayout.HorizontalLayoutSlots
import io.github.shijianjs.ktjs.vaadin.lumostyles.LumoCustomProperties
import io.github.shijianjs.ktjs.vaadin.themablemixin.addTheme
import web.cssom.AlignItems
import web.cssom.AlignSelf
import web.cssom.Border
import web.cssom.JustifyContent
import web.cssom.Length
import web.cssom.LineStyle
import web.cssom.Margin
import web.cssom.center
import web.cssom.dashed
import web.cssom.end
import web.cssom.number
import web.cssom.px
import web.cssom.rem
import web.cssom.functions.`var`
import web.cssom.start
import web.cssom.stretch
import web.html.HTMLElement
import web.html.HtmlTagName
import io.github.shijianjs.ktjs.dom.element.invoke
import demo.CatalogEntry
import demo.Catalog
import demo.Groups
import demo.bi
import demo.ui.PageFrame
import demo.ui.PageMeta
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.horizontallayout.HorizontalLayoutVariants

internal class HorizontalLayoutPage : DemoPage() {

    private val frame = PageFrame(ENTRY)

    init {
        frame.mount(this)

        fun item(number: Int, height: Length? = null): HTMLElement =
            Box.NAME { show("") }.also { node ->
                if (height != null) node.inlineStyle.height = height
                horizontalLayoutTexts.bind(node) { textContent = it.item(number) }
            }

        fun label(copy: (HorizontalLayoutTexts) -> String): HTMLElement =
            HtmlTagName.p().apply {
                inlineStyle.margin = Margin(0.px, 0.px, 0.75.rem)
                inlineStyle.fontSize = 0.8125.rem
                inlineStyle.color = `var`(LumoCustomProperties.SECONDARY_TEXT_COLOR)
                horizontalLayoutTexts.bind(this) { textContent = copy(it) }
            }

        val basic = SectionBlock.NAME { show() }
        horizontalLayoutTexts.bind(basic.heading) { textContent = it.basicHeading }
        horizontalLayoutTexts.bind(basic.hint) { textContent = it.basicHint }
        basic.body.append(
            ExampleBox.NAME { show("theme=\"spacing padding\""); add(VaadinTagName.horizontalLayout().apply {
                    addTheme(HorizontalLayoutVariants.spacing, HorizontalLayoutVariants.padding)
                    append(item(1), item(2), item(3))
                }) },
        )
        body.append(basic.root)

        val verticalAlignment = SectionBlock.NAME { show() }
        horizontalLayoutTexts.bind(verticalAlignment.heading) { textContent = it.verticalHeading }
        horizontalLayoutTexts.bind(verticalAlignment.hint) { textContent = it.verticalHint }
        verticalAlignment.body.append(
            ExampleBox.NAME { show("align-items: center"); add(VaadinTagName.horizontalLayout().apply {
                    addTheme(HorizontalLayoutVariants.spacing, HorizontalLayoutVariants.padding)
                    inlineStyle.height = 7.rem
                    inlineStyle.alignItems = AlignItems.center
                    append(item(1, 2.5.rem), item(2), item(3, 4.rem))
                }) },
            ExampleBox.NAME { show("align-items: end"); add(VaadinTagName.horizontalLayout().apply {
                    addTheme(HorizontalLayoutVariants.spacing, HorizontalLayoutVariants.padding)
                    inlineStyle.height = 7.rem
                    inlineStyle.alignItems = AlignItems.end
                    append(item(1, 2.5.rem), item(2), item(3, 4.rem))
                }) },
        )
        body.append(verticalAlignment.root)

        val individual = SectionBlock.NAME { show() }
        horizontalLayoutTexts.bind(individual.heading) { textContent = it.individualHeading }
        horizontalLayoutTexts.bind(individual.hint) { textContent = it.individualHint }
        individual.body.append(
            ExampleBox.NAME { add(VaadinTagName.horizontalLayout().apply {
                    addTheme(HorizontalLayoutVariants.spacing, HorizontalLayoutVariants.padding)
                    inlineStyle.height = 8.rem
                    inlineStyle.alignItems = AlignItems.stretch
                    append(
                        item(1).apply { inlineStyle.alignSelf = AlignSelf.start },
                        item(2),
                        item(3).apply { inlineStyle.alignSelf = AlignSelf.end },
                    )
                }) },
        )
        body.append(individual.root)

        val horizontalAlignment = SectionBlock.NAME { show() }
        horizontalLayoutTexts.bind(horizontalAlignment.heading) { textContent = it.horizontalHeading }
        horizontalLayoutTexts.bind(horizontalAlignment.hint) { textContent = it.horizontalHint }
        val startBox = Box.NAME { show("") }.also { horizontalLayoutTexts.bind(it) { textContent = it.start } }
        val middleBox = Box.NAME { show("") }.also { node ->
            node.slot = HorizontalLayoutSlots.middle
            horizontalLayoutTexts.bind(node) { textContent = it.middle }
        }
        val endBox = Box.NAME { show("") }.also { node ->
            node.slot = HorizontalLayoutSlots.end
            horizontalLayoutTexts.bind(node) { textContent = it.middle }
        }
        horizontalAlignment.body.append(
            ExampleBox.NAME { show("slot=\"middle\" / slot=\"end\""); add(VaadinTagName.horizontalLayout().apply {
                    addTheme(HorizontalLayoutVariants.spacing, HorizontalLayoutVariants.padding)
                    append(startBox, middleBox, endBox)
                }) },
            ExampleBox.NAME { show("justify-content: center"); add(VaadinTagName.horizontalLayout().apply {
                    addTheme(HorizontalLayoutVariants.spacing, HorizontalLayoutVariants.padding)
                    inlineStyle.justifyContent = JustifyContent.center
                    append(item(1), item(2), item(3))
                }) },
        )
        body.append(horizontalAlignment.root)

        val spacing = SectionBlock.NAME { show() }
        horizontalLayoutTexts.bind(spacing.heading) { textContent = it.spacingHeading }
        horizontalLayoutTexts.bind(spacing.hint) { textContent = it.spacingHint }
        spacing.body.append(
            ExampleBox.NAME { add(label { it.withoutSpacing }, VaadinTagName.horizontalLayout().apply {
                    addTheme(HorizontalLayoutVariants.padding)
                    append(item(1), item(2), item(3))
                }) },
            ExampleBox.NAME { add(label { it.withSpacing }, VaadinTagName.horizontalLayout().apply {
                    addTheme(HorizontalLayoutVariants.spacing, HorizontalLayoutVariants.padding)
                    append(item(1), item(2), item(3))
                }) },
        )
        body.append(spacing.root)

        val padding = SectionBlock.NAME { show() }
        horizontalLayoutTexts.bind(padding.heading) { textContent = it.paddingHeading }
        horizontalLayoutTexts.bind(padding.hint) { textContent = it.paddingHint }
        padding.body.append(
            ExampleBox.NAME { add(label { it.withoutPadding }, VaadinTagName.horizontalLayout().apply {
                    addTheme(HorizontalLayoutVariants.spacing)
                    append(item(1), item(2), item(3))
                }) },
            ExampleBox.NAME { add(label { it.withPadding }, VaadinTagName.horizontalLayout().apply {
                    addTheme(HorizontalLayoutVariants.padding, HorizontalLayoutVariants.spacing)
                    append(item(1), item(2), item(3))
                }) },
        )
        body.append(padding.root)

        val margin = SectionBlock.NAME { show() }
        horizontalLayoutTexts.bind(margin.heading) { textContent = it.marginHeading }
        horizontalLayoutTexts.bind(margin.hint) { textContent = it.marginHint }
        margin.body.append(
            ExampleBox.NAME { add(label { it.withoutMargin }, HtmlTagName.div().apply {
                    inlineStyle.border = Border(1.px, LineStyle.dashed, `var`(LumoCustomProperties.CONTRAST_30PCT))
                    append(
                        VaadinTagName.horizontalLayout().apply {
                            addTheme(HorizontalLayoutVariants.spacing, HorizontalLayoutVariants.padding)
                            append(item(1), item(2), item(3))
                        },
                    )
                }) },
            ExampleBox.NAME { add(label { it.withMargin }, HtmlTagName.div().apply {
                    inlineStyle.border = Border(1.px, LineStyle.dashed, `var`(LumoCustomProperties.CONTRAST_30PCT))
                    append(
                        VaadinTagName.horizontalLayout().apply {
                            addTheme(HorizontalLayoutVariants.margin, HorizontalLayoutVariants.spacing, HorizontalLayoutVariants.padding)
                            append(item(1), item(2), item(3))
                        },
                    )
                }) },
        )
        body.append(margin.root)

        val wrapping = SectionBlock.NAME { show() }
        horizontalLayoutTexts.bind(wrapping.heading) { textContent = it.wrappingHeading }
        horizontalLayoutTexts.bind(wrapping.hint) { textContent = it.wrappingHint }
        wrapping.body.append(
            ExampleBox.NAME { add(label { it.withoutWrap }, VaadinTagName.horizontalLayout().apply {
                    addTheme(HorizontalLayoutVariants.spacing, HorizontalLayoutVariants.margin, HorizontalLayoutVariants.padding)
                    inlineStyle.width = 22.rem
                    append(item(1), item(2), item(3), item(4), item(5))
                }) },
            ExampleBox.NAME { add(label { it.withWrap }, VaadinTagName.horizontalLayout().apply {
                    addTheme(HorizontalLayoutVariants.wrap, HorizontalLayoutVariants.spacing, HorizontalLayoutVariants.margin, HorizontalLayoutVariants.padding)
                    inlineStyle.width = 22.rem
                    append(item(1), item(2), item(3), item(4), item(5))
                }) },
        )
        body.append(wrapping.root)

        val wrappingSlots = SectionBlock.NAME { show() }
        horizontalLayoutTexts.bind(wrappingSlots.heading) { textContent = it.wrappingSlotsHeading }
        horizontalLayoutTexts.bind(wrappingSlots.hint) { textContent = it.wrappingSlotsHint }
        fun group(slot: String?, copy: (HorizontalLayoutTexts) -> String, count: Int): HTMLElement =
            VaadinTagName.horizontalLayout().apply {
                if (slot != null) this.slot = slot
                addTheme(HorizontalLayoutVariants.spacing, HorizontalLayoutVariants.padding)
                repeat(count) {
                    val node = Box.NAME { show("") }
                    horizontalLayoutTexts.bind(node) { node.textContent = copy(it) }
                    append(node)
                }
            }
        wrappingSlots.body.append(
            ExampleBox.NAME { add(VaadinTagName.horizontalLayout().apply {
                    addTheme(HorizontalLayoutVariants.spacing, HorizontalLayoutVariants.padding, HorizontalLayoutVariants.wrap)
                    append(
                        group(null, { it.start }, 2),
                        group("middle", { it.middle }, 3),
                        group("end", { it.end }, 2),
                    )
                }) },
        )
        body.append(wrappingSlots.root)

        val expanding = SectionBlock.NAME { show() }
        horizontalLayoutTexts.bind(expanding.heading) { textContent = it.expandingHeading }
        horizontalLayoutTexts.bind(expanding.hint) { textContent = it.expandingHint }
        expanding.body.append(
            ExampleBox.NAME { show("flex-grow: 1"); add(VaadinTagName.horizontalLayout().apply {
                    addTheme(HorizontalLayoutVariants.padding, HorizontalLayoutVariants.spacing)
                    append(
                        item(1).apply { inlineStyle.flexGrow = number(1.0) },
                        item(2),
                        item(3),
                    )
                }) },
        )
        body.append(expanding.root)

        horizontalLayoutTexts.bind(this) { showCopy(it) }
    }

    /** Writes the page's copy into the nodes that are not bound one by one. */
    private fun showCopy(copy: HorizontalLayoutTexts) {
        val meta = ENTRY.meta
        setTitle(meta.titleFor(copy.i18nLang))
        setSummary(meta.summaryFor(copy.i18nLang))
    }

    companion object : HorizontalLayoutPageDefaultReference() {
        val ENTRY: CatalogEntry =
            CatalogEntry(
                id = "horizontal-layout",
                group = Groups.LAYOUT,
                meta =
                    PageMeta(
                        title = bi("Horizontal Layout", "Horizontal Layout"),
                        summary =
                            bi(
                                "横向排列子元素的容器，通过 theme 控制间距、内边距与换行。",
                                "Container that arranges its children horizontally; theme controls spacing, padding " +
                                    "and wrapping.",
                            ),
                        docsUrl = "${Catalog.DOCS_BASE}/horizontal-layout",
                        sourcePath = "pages/layout/HorizontalLayoutPage.kt",
                    ),
                kitPage = { HorizontalLayoutPage.NAME() },
            )

        private val english: HorizontalLayoutTexts =
            HorizontalLayoutTexts(
                i18nLang = Langs.EN,
                basicHeading = "Basic usage",
                basicHint = "spacing and padding are the most common theme variants and can be combined.",
                verticalHeading = "Vertical alignment",
                verticalHint = "align-items positions the children vertically: stretch (default), start, center, " +
                    "end or baseline.",
                individualHeading = "Aligning individual items",
                individualHint = "align-self on a child overrides the container's align-items for that item only.",
                horizontalHeading = "Horizontal alignment",
                horizontalHint = "Children can be grouped into start / middle / end with slots, or distributed as " +
                    "a whole with justify-content. Do not use both at the same time.",
                spacingHeading = "Spacing",
                spacingHint = "spacing adds a uniform gap between the children.",
                paddingHeading = "Padding",
                paddingHint = "padding adds space inside the container.",
                marginHeading = "Margin",
                marginHint = "margin adds space around the container.",
                wrappingHeading = "Wrapping",
                wrappingHint = "By default children shrink or overflow when space runs out; wrap lets them flow " +
                    "onto a new line.",
                wrappingSlotsHeading = "Wrapping aligned items",
                wrappingSlotsHint = "When combined with horizontal alignment, group the children that should wrap " +
                    "together into sub-layouts and give those the slot.",
                expandingHeading = "Expanding items",
                expandingHint = "flex-grow makes a child take the excess space; several children share it " +
                    "proportionally.",
                item = { "Item $it" },
                start = "Start",
                middle = "Middle",
                end = "End",
                withoutSpacing = "Without spacing",
                withSpacing = "With spacing",
                withoutPadding = "Without padding",
                withPadding = "With padding",
                withoutMargin = "Without margin",
                withMargin = "With margin",
                withoutWrap = "Without wrap",
                withWrap = "With wrap",
            )
        private val chinese: HorizontalLayoutTexts =
            HorizontalLayoutTexts(
                i18nLang = Langs.ZH_HANS,
                basicHeading = "基本用法",
                basicHint = "spacing 和 padding 是最常用的两个主题，可以叠加使用。",
                verticalHeading = "纵向对齐",
                verticalHint = "用 align-items 控制子项在纵向上的位置：stretch（默认）、start、center、end、baseline。",
                individualHeading = "单项纵向对齐",
                individualHint = "子项的 align-self 覆盖容器的 align-items，只影响它自己。",
                horizontalHeading = "水平对齐",
                horizontalHint = "子项可以用 slot 分成 start / middle / end 三组，也可以用 justify-content 统一分布。" +
                    "两种方式不要同时使用。",
                spacingHeading = "间距",
                spacingHint = "spacing 在子项之间加入统一间隔。",
                paddingHeading = "内边距",
                paddingHint = "padding 在容器内部四周留出空间。",
                marginHeading = "外边距",
                marginHint = "margin 在容器外部留出空间，与相邻元素拉开距离。",
                wrappingHeading = "换行",
                wrappingHint = "默认情况下空间不足时子项会收缩或溢出；wrap 让它们换到下一行。",
                wrappingSlotsHeading = "分组后换行",
                wrappingSlotsHint = "与水平对齐组合时，把应该一起换行的子项放进子布局，再给子布局加 slot。",
                expandingHeading = "扩展子项",
                expandingHint = "给子项设置 flex-grow 让它占据多余空间；多个子项按比例分配。",
                item = { "项目 $it" },
                start = "开始",
                middle = "中间",
                end = "末尾",
                withoutSpacing = "没有 spacing",
                withSpacing = "有 spacing",
                withoutPadding = "没有 padding",
                withPadding = "有 padding",
                withoutMargin = "没有 margin",
                withMargin = "有 margin",
                withoutWrap = "没有 wrap",
                withWrap = "有 wrap",
            )
        private val horizontalLayoutTexts: Translations<HorizontalLayoutTexts> = Translations(
            english,
            chinese,
        )
    }
}
