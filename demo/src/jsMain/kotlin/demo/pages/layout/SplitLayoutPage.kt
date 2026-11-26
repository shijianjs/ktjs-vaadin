package demo.pages.layout

import io.github.shijianjs.ktjs.demo.i18n.Binder
import io.github.shijianjs.ktjs.demo.i18n.Lang
import io.github.shijianjs.ktjs.demo.i18n.Langs
import io.github.shijianjs.ktjs.demo.i18n.Translations
import io.github.shijianjs.ktjs.demo.i18n.texts
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.dom.element.inlineStyle
import io.github.shijianjs.ktjs.vaadin.themablemixin.addTheme
import web.cssom.Clear
import web.cssom.Float
import web.cssom.Overflow
import web.cssom.pct
import web.cssom.rem
import web.html.HtmlTagName
import io.github.shijianjs.ktjs.dom.element.invoke
import demo.CatalogEntry
import demo.Catalog
import demo.Groups
import demo.bi
import demo.ui.PageFrame
import demo.ui.PageMeta
import io.github.shijianjs.ktjs.vaadin.button.createButton
import io.github.shijianjs.ktjs.vaadin.icon.createIcon
import io.github.shijianjs.ktjs.vaadin.splitlayout.SplitLayoutOrientations
import io.github.shijianjs.ktjs.vaadin.splitlayout.createSplitLayout
import web.dom.clickEvent
import web.events.addHandler
import io.github.shijianjs.ktjs.vaadin.button.ButtonVariants
import io.github.shijianjs.ktjs.vaadin.splitlayout.SplitLayoutVariants

internal class SplitLayoutPage : DemoPage() {
    private val texts = Binder(splitLayoutTexts)

    private val frame = PageFrame(ENTRY)

    /** The sidebar toggle: its label is an attribute, so it is written here rather than bound. */
    private val collapseButton = createButton()

    init {
        frame.mount(this)

        val basic = SectionBlock.NAME { show() }
        texts.bind(basic.heading) { it.basicHeading }
        texts.bind(basic.hint) { it.basicHint }
        val horizontal = createSplitLayout()
        horizontal.inlineStyle.maxHeight = 17.rem
        horizontal.append(SplitMaster.NAME(), SplitDetail.NAME())
        basic.body.append(ExampleBox.NAME { add(horizontal) })
        body.append(basic.root)

        val position = SectionBlock.NAME { show() }
        texts.bind(position.heading) { it.positionHeading }
        texts.bind(position.hint) { it.positionHint }
        val positioned = createSplitLayout()
        positioned.inlineStyle.maxHeight = 17.rem
        positioned.append(
            SplitMaster.NAME().apply { inlineStyle.width = 70.pct },
            SplitDetail.NAME().apply { inlineStyle.width = 30.pct },
        )
        position.body.append(ExampleBox.NAME { add(positioned) })
        body.append(position.root)

        val minMax = SectionBlock.NAME { show() }
        texts.bind(minMax.heading) { it.minMaxHeading }
        texts.bind(minMax.hint) { it.minMaxHint }
        val bounded = createSplitLayout()
        bounded.inlineStyle.maxHeight = 17.rem
        bounded.append(
            SplitMaster.NAME().apply {
                inlineStyle.minWidth = 12.rem
                inlineStyle.maxWidth = 24.rem
            },
            SplitDetail.NAME(),
        )
        minMax.body.append(ExampleBox.NAME { add(bounded) })
        body.append(minMax.root)

        val orientation = SectionBlock.NAME { show() }
        texts.bind(orientation.heading) { it.orientationHeading }
        texts.bind(orientation.hint) { it.orientationHint }
        val vertical = createSplitLayout { this.orientation = SplitLayoutOrientations.vertical }
        vertical.inlineStyle.maxHeight = 22.rem
        vertical.append(SplitMaster.NAME(), SplitDetail.NAME())
        orientation.body.append(ExampleBox.NAME { add(vertical) })
        body.append(orientation.root)

        val themes = SectionBlock.NAME { show() }
        texts.bind(themes.heading) { it.themesHeading }
        texts.bind(themes.hint) { it.themesHint }
        val minimal = createSplitLayout().apply {
            addTheme(SplitLayoutVariants.minimal)
            inlineStyle.maxHeight = 17.rem
            append(SplitMaster.NAME(), SplitDetail.NAME())
        }
        val small = createSplitLayout().apply {
            addTheme(SplitLayoutVariants.small)
            inlineStyle.maxHeight = 17.rem
            append(SplitMaster.NAME(), SplitDetail.NAME())
        }
        themes.body.append(ExampleBox.NAME { show("minimal"); add(minimal) }, ExampleBox.NAME { show("small"); add(small) })
        body.append(themes.root)

        val toggle = SectionBlock.NAME { show() }
        texts.bind(toggle.heading) { it.toggleHeading }
        texts.bind(toggle.hint) { it.toggleHint }
        val layout = createSplitLayout()
        layout.dataset["test"] = "split-collapse"
        layout.inlineStyle.maxHeight = 17.rem
        val sidebar = HtmlTagName.div().apply {
            dataset["test"] = "split-sidebar"
            inlineStyle.overflow = Overflow.hidden
            inlineStyle.width = 40.pct
        }
        val detail = SplitDetail.NAME()
        collapseButton.dataset["test"] = "split-collapse-button"
        collapseButton.addTheme(ButtonVariants.icon, ButtonVariants.tertiary)
        collapseButton.inlineStyle.float = Float.right
        var collapsed = false
        fun applyCollapsed() {
            val sidebarWidth = if (collapsed) 13 else 40
            sidebar.inlineStyle.width = sidebarWidth.pct
            detail.inlineStyle.width = (100 - sidebarWidth).pct
            collapseButton.replaceChildren(
                createIcon { icon = if (collapsed) "vaadin:arrow-right" else "vaadin:arrow-left" },
            )
        }
        collapseButton.clickEvent.addHandler {
            collapsed = !collapsed
            applyCollapsed()
        }
        applyCollapsed()
        sidebar.append(collapseButton, SplitMaster.NAME().apply { inlineStyle.clear = Clear.right })
        layout.append(sidebar, detail)
        toggle.body.append(ExampleBox.NAME { add(layout) })
        body.append(toggle.root)

        applyTranslation(Langs.EN)
    }

    override fun applyTranslation(lang: Lang) {
        val meta = ENTRY.meta
        setTitle(meta.titleFor(lang))
        setSummary(meta.summaryFor(lang))
        texts.apply(lang)
        frame.show(lang)
        // The button carries an icon, its copy is the accessible name: an attribute, not text content.
        collapseButton.ariaLabel = texts.current.toggleAria
    }

    companion object : SplitLayoutPageDefaultReference() {
        val ENTRY: CatalogEntry =
            CatalogEntry(
                id = "split-layout",
                group = Groups.LAYOUT,
                meta =
                    PageMeta(
                        title = bi("Split Layout", "Split Layout"),
                        summary =
                            bi(
                                "可拖动的分栏容器，orientation 决定水平或垂直分割。",
                                "Resizable split container; orientation switches between a horizontal and a " +
                                    "vertical split.",
                            ),
                        docsUrl = "${Catalog.DOCS_BASE}/split-layout",
                        sourcePath = "pages/layout/SplitLayoutPage.kt",
                    ),
                kitPage = { SplitLayoutPage.NAME() },
            )

        private val english: SplitLayoutTexts = SplitLayoutTexts(
            basicHeading = "Basic usage",
            basicHint = "A draggable divider sits between the two children; they share the space evenly unless a width " +
                "is set.",
            positionHeading = "Splitter position",
            positionHint = "Set a width or flex on the children to control where the splitter starts.",
            minMaxHeading = "Minimum and maximum size",
            minMaxHint = "min-width / max-width limit how far the splitter can be dragged.",
            orientationHeading = "Orientation",
            orientationHint = "With orientation set to vertical the divider is horizontal and the two areas stack.",
            themesHeading = "Theme variants",
            themesHint = "minimal hides the divider background and small narrows the divider.",
            toggleHeading = "Collapsing a sidebar",
            toggleHint = "Put a button into the sidebar and change the widths of the sidebar and the detail area when " +
                "it is clicked, simulating an expanding and collapsing sidebar.",
            toggleAria = "Expand/collapse sidebar",
        )
        private val chinese: SplitLayoutTexts = SplitLayoutTexts(
            basicHeading = "基本用法",
            basicHint = "两个子元素之间有一条可拖动的分隔条；不指定宽度时两者平分。",
            positionHeading = "分隔条位置",
            positionHint = "给两个子元素设置宽度或 flex，就能决定初始的分隔位置。",
            minMaxHeading = "最小与最大尺寸",
            minMaxHint = "min-width / max-width 限制拖动能到达的范围。",
            orientationHeading = "方向",
            orientationHint = "orientation 设为 vertical 后分隔条水平放置，两侧变成上下两个区域。",
            themesHeading = "主题",
            themesHint = "minimal 隐藏分隔条的底色，small 缩窄分隔条。",
            toggleHeading = "折叠侧栏",
            toggleHint = "把按钮放进侧栏，点击时只改侧栏与详情区的宽度，模拟侧栏的展开与折叠。",
            toggleAria = "展开或折叠侧栏",
        )
        private val splitLayoutTexts: Translations<SplitLayoutTexts> = texts(
            Langs.EN to english,
            Langs.ZH_HANS to chinese,
        )
    }
}
