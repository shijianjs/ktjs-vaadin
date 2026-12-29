package demo.pages.overlays

import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.demo.page.Row
import io.github.shijianjs.ktjs.demo.page.Col
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.vaadin.button.ButtonSlots
import io.github.shijianjs.ktjs.vaadin.textfield.TextFieldSlots
import web.cssom.Border
import web.cssom.None
import web.cssom.Padding
import web.cssom.functions.`var`
import web.cssom.constants.none
import web.cssom.none
import web.cssom.px
import web.html.HtmlTagName
import io.github.shijianjs.ktjs.dom.element.inlineStyle
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.vaadin.lumostyles.LumoCustomProperties
import io.github.shijianjs.ktjs.vaadin.themablemixin.addTheme
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import demo.CatalogEntry
import demo.Catalog
import demo.Groups
import demo.bi
import demo.ui.PageFrame
import demo.ui.PageMeta
import demo.ui.jsObject
import js.objects.Record
import kotlin.js.JsAny
import kotlin.js.JsString
import kotlin.js.js
import kotlin.js.unsafeCast
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import web.dom.ElementId
import web.dom.clickEvent
import web.events.addHandler
import web.html.HTMLElement
import web.cssom.ClassName
import io.github.shijianjs.ktjs.vaadin.button.ButtonVariants

internal class TooltipPage : DemoPage() {

    private val frame = PageFrame(ENTRY)

    init {
        frame.mount(this)

        val slotted = SectionBlock.NAME { show() }
        tooltipTexts.bind(slotted.heading) { textContent = it.slottedHeading }
        tooltipTexts.bind(slotted.hint) { textContent = it.slottedHint }
        val buttonWithTooltip = VaadinTagName.button()
        tooltipTexts.bind(buttonWithTooltip) { textContent = it.hoverMe }
        val buttonTooltip = VaadinTagName.tooltip()
        tooltipTexts.bind(buttonTooltip) { buttonTooltip.text = it.buttonHint }
        buttonTooltip.slot = ButtonSlots.tooltip
        buttonWithTooltip.append(buttonTooltip)
        val fieldWithTooltip = VaadinTagName.textField()
        tooltipTexts.bind(fieldWithTooltip) { fieldWithTooltip.label = it.fieldLabel }
        tooltipTexts.bind(fieldWithTooltip) { fieldWithTooltip.placeholder = it.fieldPlaceholder }
        val fieldTooltip = VaadinTagName.tooltip()
        tooltipTexts.bind(fieldTooltip) { fieldTooltip.text = it.fieldHint }
        fieldTooltip.slot = TextFieldSlots.tooltip
        fieldWithTooltip.append(fieldTooltip)
        val searchField = VaadinTagName.textField()
        tooltipTexts.bind(searchField) { searchField.placeholder = it.search }
        val searchTooltip = VaadinTagName.tooltip()
        tooltipTexts.bind(searchTooltip) { searchTooltip.text = it.exactPhrase }
        searchTooltip.slot = TextFieldSlots.tooltip
        searchField.append(
            VaadinTagName.icon { icon = "lumo:search" }.also { it.slot = TextFieldSlots.prefix },
            searchTooltip,
        )
        slotted.body.append(ExampleBox.NAME { add(Row.NAME { add(buttonWithTooltip, fieldWithTooltip, searchField) }) })
        body.append(slotted.root)

        val linked = SectionBlock.NAME { show() }
        tooltipTexts.bind(linked.heading) { textContent = it.linkedHeading }
        tooltipTexts.bind(linked.hint) { textContent = it.linkedHint }
        val target = HtmlTagName.div { className = EXAMPLE }
        tooltipTexts.bind(target) { textContent = it.blockText }
        target.id = ElementId("tooltip-target")
        target.inlineStyle.padding = `var`(LumoCustomProperties.SPACE_M)
        val tooltip = VaadinTagName.tooltip()
        tooltipTexts.bind(tooltip) { tooltip.text = it.linkedHintText }
        tooltip.`for` = "tooltip-target"
        val headingTarget = HtmlTagName.h3()
        tooltipTexts.bind(headingTarget) { textContent = it.headingText }
        headingTarget.id = ElementId("tooltip-heading")
        val headingTooltip = VaadinTagName.tooltip()
        tooltipTexts.bind(headingTooltip) { headingTooltip.text = it.headingHintText }
        headingTooltip.`for` = "tooltip-heading"
        headingTooltip.position = "top-start"
        linked.body.append(ExampleBox.NAME { add(Col.NAME { add(target, headingTarget) }, tooltip, headingTooltip) })
        body.append(linked.root)

        val manualSection = SectionBlock.NAME { show() }
        tooltipTexts.bind(manualSection.heading) { textContent = it.manualHeading }
        tooltipTexts.bind(manualSection.hint) { textContent = it.manualHint }
        val manualField = VaadinTagName.textField()
        tooltipTexts.bind(manualField) { manualField.placeholder = it.search }
        val manualTooltip = VaadinTagName.tooltip { manual = true }
        tooltipTexts.bind(manualTooltip) { manualTooltip.text = it.exactPhrase }
        manualTooltip.slot = TextFieldSlots.tooltip
        val infoButton = VaadinTagName.button { textContent = "" }.addTheme(ButtonVariants.tertiary).apply {
            inlineStyle.padding = Padding(0.px, 0.px)
            inlineStyle.border = Border(0.px, none)
            inlineStyle.minWidth = 0.px
            append(VaadinTagName.icon { icon = "vaadin:info-circle" })
            clickEvent.addHandler { manualTooltip.opened = !manualTooltip.opened }
        }
        infoButton.slot = TextFieldSlots.suffix
        manualField.append(VaadinTagName.icon { icon = "lumo:search" }.also { it.slot = TextFieldSlots.prefix }, manualTooltip, infoButton)
        manualSection.body.append(ExampleBox.NAME { add(manualField) })
        body.append(manualSection.root)

        val delays = SectionBlock.NAME { show() }
        tooltipTexts.bind(delays.heading) { textContent = it.markdownHeading }
        tooltipTexts.bind(delays.hint) { textContent = it.markdownHint }
        val mdTarget = VaadinTagName.button()
        tooltipTexts.bind(mdTarget) { textContent = it.markdownButton }
        mdTarget.id = ElementId("tooltip-markdown")
        val mdTooltip =
            VaadinTagName.tooltip {
                markdown = true
                hoverDelay = 0.0
            }
        tooltipTexts.bind(mdTooltip) { mdTooltip.text = it.markdownText }
        mdTooltip.`for` = "tooltip-markdown"
        val slowTarget = VaadinTagName.button()
        tooltipTexts.bind(slowTarget) { textContent = it.slowButton }
        slowTarget.id = ElementId("tooltip-slow")
        val slowTooltip =
            VaadinTagName.tooltip {
                hoverDelay = 1000.0
                hideDelay = 500.0
            }
        tooltipTexts.bind(slowTooltip) { slowTooltip.text = it.slowText }
        slowTooltip.`for` = "tooltip-slow"
        delays.body.append(ExampleBox.NAME { add(Row.NAME { add(mdTarget, mdTooltip, slowTarget, slowTooltip) }) })
        body.append(delays.root)

        val generated = SectionBlock.NAME { show() }
        tooltipTexts.bind(generated.heading) { textContent = it.generatedHeading }
        tooltipTexts.bind(generated.hint) { textContent = it.generatedHint }
        val generatedTargets = mutableListOf<HTMLElement>()
        val chart = VaadinTagName.button { }.addTheme(ButtonVariants.tertiary)
        tooltipTexts.bind(chart) { textContent = it.chart }
        val table = VaadinTagName.button { }.addTheme(ButtonVariants.tertiary)
        tooltipTexts.bind(table) { textContent = it.table }
        val map = VaadinTagName.button { }.addTheme(ButtonVariants.tertiary)
        tooltipTexts.bind(map) { textContent = it.map }
        listOf(chart, table, map).forEachIndexed { index, element ->
            element.id = ElementId("tooltip-generated-$index")
            generatedTargets += element
        }
        val generatedTooltip = VaadinTagName.tooltip()
        generatedTooltip.`for` = "tooltip-generated-0"
        // The generator reads whatever `context` carries; the property is a plain record on the element.
        generatedTooltip.context =
            jsObject("""{"index": 0}""").unsafeCast<Record<JsString, JsAny>>()
        generatedTooltip.generator = { context ->
            val index: Int = js("(context) => context.index | 0")(context)
            tooltipTexts.current.generatedHintFor(index)
        }
        generated.body.append(ExampleBox.NAME { add(Row.NAME { add(*generatedTargets.toTypedArray(), generatedTooltip) }) })
        body.append(generated.root)

        val positions = SectionBlock.NAME { show() }
        tooltipTexts.bind(positions.heading) { textContent = it.positionsHeading }
        tooltipTexts.bind(positions.hint) { textContent = it.positionsHint }
        val positionedButtons = mutableListOf<HTMLElement>()
        listOf("top", "bottom", "start", "end").forEachIndexed { index, position ->
            val element = IconButton.NAME { show(position, "lumo:info-circle") }.apply { addTheme(ButtonVariants.tertiary) }
            element.id = ElementId("tooltip-position-$index")
            val positioned = VaadinTagName.tooltip { text = position }
            positioned.`for` = "tooltip-position-$index"
            positioned.position = position
            positionedButtons += element
            positionedButtons += positioned
        }
        positions.body.append(ExampleBox.NAME { add(Row.NAME { add(*positionedButtons.toTypedArray()) }) })
        body.append(positions.root)

        tooltipTexts.bind(this) { showCopy(it) }
    }

    /** Writes the page's copy into the nodes that are not bound one by one. */
    private fun showCopy(copy: TooltipTexts) {
        val meta = ENTRY.meta
        setTitle(meta.titleFor(copy.i18nLang))
        setSummary(meta.summaryFor(copy.i18nLang))
    }

    companion object : TooltipPageDefaultReference() {
        val ENTRY: CatalogEntry =
            CatalogEntry(
                id = "tooltip",
                group = Groups.OVERLAYS,
                meta =
                    PageMeta(
                        title = bi("Tooltip", "Tooltip"),
                        summary =
                            bi(
                                "悬停提示：可以放进组件的 tooltip 插槽，也可以用 for 关联任意元素。",
                                "Hover hint: goes into a component's tooltip slot, or is linked to any element " +
                                    "with for.",
                            ),
                        docsUrl = "${Catalog.DOCS_BASE}/tooltip",
                        sourcePath = "pages/overlays/TooltipPage.kt",
                    ),
                kitPage = { TooltipPage.NAME() },
            )

        private val english: TooltipTexts =
            TooltipTexts(
                i18nLang = Langs.EN,
                slottedHeading = "Inside a slot",
                slottedHint = "Add the tooltip as a child with slot=\"tooltip\"; the component shows it on " +
                    "hover / focus.",
                hoverMe = "Hover me",
                buttonHint = "Hint on the button",
                fieldLabel = "Field hint",
                fieldPlaceholder = "Shown on focus",
                fieldHint = "Field-level hint text",
                search = "Search",
                exactPhrase = "Wrap in “quotes” for exact phrase",
                linkedHeading = "Linked with for",
                linkedHint = "Outside a component, point for at the id of the target element; position picks " +
                    "the side.",
                blockText = "This block has a hint",
                linkedHintText = "Hint linked to any element",
                headingText = "Heading with tooltip",
                headingHintText = "This is a tooltip",
                manualHeading = "Manual mode",
                manualHint = "manual turns off the automatic behaviour and leaves it to opened; the suffix " +
                    "icon button toggles it.",
                markdownHeading = "Delays and Markdown",
                markdownHint = "hoverDelay / focusDelay / hideDelay are in milliseconds; markdown parses the " +
                    "hint as Markdown.",
                markdownButton = "Markdown hint",
                markdownText = "**Bold** and *italic*, plus `code`",
                slowButton = "One second delay",
                slowText = "Shown after one second",
                generatedHeading = "Generated text",
                generatedHint = "generator receives context and returns the text; one tooltip can serve several " +
                    "elements.",
                chart = "Chart",
                table = "Table",
                map = "Map",
                generatedHintFor = { index -> "Hint for element ${index + 1}" },
                positionsHeading = "Position",
                positionsHint = "position picks the side the overlay opens on; four common values are shown here.",
            )
        private val chinese: TooltipTexts =
            TooltipTexts(
                i18nLang = Langs.ZH_HANS,
                slottedHeading = "放进插槽",
                slottedHint = "把 tooltip 作为子元素并设置 slot=\"tooltip\"，组件会在悬停 / 聚焦时显示它。",
                hoverMe = "悬停我",
                buttonHint = "这是按钮上的提示",
                fieldLabel = "字段的提示",
                fieldPlaceholder = "聚焦后显示",
                fieldHint = "字段级的提示文本",
                search = "搜索",
                exactPhrase = "用「引号」包裹可以精确匹配短语",
                linkedHeading = "用 for 关联",
                linkedHint = "不在组件内部时，用 for 指向目标元素的 id；position 决定浮层落在哪一侧。",
                blockText = "这个区块带有一个提示",
                linkedHintText = "关联到任意元素的提示",
                headingText = "带提示的标题",
                headingHintText = "这是标题上的提示",
                manualHeading = "手动打开",
                manualHint = "manual 关闭自动显示，由 opened 控制；这里用后缀图标按钮切换。",
                markdownHeading = "延迟与 Markdown",
                markdownHint = "hoverDelay / focusDelay / hideDelay 以毫秒为单位；markdown 让提示文本按 Markdown 解析。",
                markdownButton = "Markdown 提示",
                markdownText = "**粗体** 与 *斜体*，以及 `代码`",
                slowButton = "延迟 1 秒",
                slowText = "悬停一秒后出现",
                generatedHeading = "动态文本",
                generatedHint = "generator 接收 context，返回要显示的文本；同一个 tooltip 可以服务多个元素。",
                chart = "图表",
                table = "表格",
                map = "地图",
                generatedHintFor = { index -> "第 ${index + 1} 个元素的说明" },
                positionsHeading = "位置",
                positionsHint = "position 决定浮层相对触发元素的位置，这里演示四个常用值。",
            )
        private val EXAMPLE: ClassName = ClassName("example")
        private val tooltipTexts: Translations<TooltipTexts> = Translations(
            english,
            chinese,
        )
    }
}
