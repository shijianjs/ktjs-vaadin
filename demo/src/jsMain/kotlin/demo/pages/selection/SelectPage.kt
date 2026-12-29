package demo.pages.selection

import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.demo.page.Row
import io.github.shijianjs.ktjs.demo.page.Col
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.demo.marker.dataTestAttr
import io.github.shijianjs.ktjs.vaadin.select.SelectSlots
import web.cssom.em
import web.html.HtmlTagName
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.element.setCustomProperty
import io.github.shijianjs.ktjs.vaadin.themablemixin.addTheme
import demo.CatalogEntry
import demo.Catalog
import demo.Groups
import demo.bi
import demo.pages.fixtures.CITIES_JSON
import demo.pages.fixtures.SORT_ITEMS_JSON
import demo.pages.fixtures.people
import demo.ui.PageFrame
import demo.ui.PageMeta
import demo.ui.Readout
import demo.ui.jsArray
import demo.ui.listen
import kotlin.js.JsAny
import kotlin.js.unsafeCast
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.select.SelectCustomProperties
import io.github.shijianjs.ktjs.vaadin.select.SelectElement
import io.github.shijianjs.ktjs.vaadin.select.SelectEvents
import io.github.shijianjs.ktjs.vaadin.select.SelectItemData
import web.dom.clickEvent
import web.cssom.px
import web.events.addHandler
import io.github.shijianjs.ktjs.vaadin.select.SelectVariants

internal class SelectPage : DemoPage() {

    private val frame = PageFrame(ENTRY)

    private val cities: SelectElement = VaadinTagName.select()

    private val readout = Readout("value = helsinki")

    private val team: SelectElement = VaadinTagName.select()

    private val teamReadout = Readout("")

    init {
        frame.mount(this)

        fun field(copy: (SelectTexts) -> String): SelectElement =
            VaadinTagName.select().also { node -> selectTexts.bind(node) { node.label = copy(it) } }

        val basic = SectionBlock.NAME { show() }
        selectTexts.bind(basic.heading) { textContent = it.basicHeading }
        selectTexts.bind(basic.hint) { textContent = it.basicHint }
        cities.value = "helsinki"
        cities.items = selectItems(CITIES_JSON)
        selectTexts.bind(cities) { cities.label = it.city }
        selectTexts.bind(cities) { cities.placeholder = it.chooseOne }
        cities.dataTestAttr.value = "select-basic"
        cities.listen(SelectEvents.valueChanged) { showValue() }
        basic.body.append(ExampleBox.NAME { add(Col.NAME { add(cities, readout.root) }) })
        body.append(basic.root)

        val features = SectionBlock.NAME { show() }
        selectTexts.bind(features.heading) { textContent = it.featuresHeading }
        selectTexts.bind(features.hint) { textContent = it.featuresHint }
        val sortBy = field { it.sortBy }
        sortBy.items = selectItems(SORT_ITEMS_JSON)
        selectTexts.bind(sortBy) { sortBy.helperText = it.helper }
        selectTexts.bind(sortBy) { sortBy.placeholder = it.placeholder }
        val tooltip = VaadinTagName.tooltip().apply { slot = SelectSlots.tooltip }
        selectTexts.bind(tooltip) { tooltip.text = it.tooltipText }
        sortBy.append(tooltip, VaadinTagName.icon { icon = "vaadin:vaadin-h" }.apply { slot = SelectSlots.prefix })
        features.body.append(ExampleBox.NAME { add(sortBy) })
        body.append(features.root)

        val dividersAndDisabled = SectionBlock.NAME { show() }
        selectTexts.bind(dividersAndDisabled.heading) { textContent = it.dividersHeading }
        selectTexts.bind(dividersAndDisabled.hint) { textContent = it.dividersHint }
        val divided = field { it.sortBy }
        divided.value = "recent"
        divided.items = selectItems(DIVIDED_SORT_ITEMS_JSON)
        val sizes = field { it.size }
        sizes.value = "xl"
        sizes.items = selectItems(SIZES_JSON)
        dividersAndDisabled.body.append(ExampleBox.NAME { add(Row.NAME { add(divided, sizes) }) })
        body.append(dividersAndDisabled.root)

        val overlay = SectionBlock.NAME { show() }
        selectTexts.bind(overlay.heading) { textContent = it.overlayHeading }
        selectTexts.bind(overlay.hint) { textContent = it.overlayHint }
        val noOverlap = field { it.sortBy }
        noOverlap.noVerticalOverlap = true
        noOverlap.items = selectItems(SORT_ITEMS_JSON)
        val employees = people(5)
        val wide = field { it.employee }
        wide.items =
            selectItems(
                employees
                    .map { person ->
                        "{\"label\": \"${person.profession} - ${person.displayName}\", " +
                            "\"value\": \"${person.displayName}\"}"
                    }
                    .joinToString(",", "[", "]"),
            )
        wide.setCustomProperty(SelectCustomProperties.OVERLAY_WIDTH, 350.px)
        overlay.body.append(ExampleBox.NAME { add(Row.NAME { add(noOverlap, wide) }) })
        body.append(overlay.root)

        val placeholderSection = SectionBlock.NAME { show() }
        selectTexts.bind(placeholderSection.heading) { textContent = it.placeholderHeading }
        selectTexts.bind(placeholderSection.hint) { textContent = it.placeholderHint }
        team.items =
            selectItems(
                """
                [
                  {"label": "Engineering", "value": "eng"},
                  {"label": "Design", "value": "design"}
                ]
                """,
            )
        selectTexts.bind(team) { team.label = it.team }
        selectTexts.bind(team) { team.placeholder = it.nothingSelected }
        team.listen(SelectEvents.valueChanged) { showTeam() }
        val clear = VaadinTagName.button().apply { clickEvent.addHandler { team.value = "" } }
        selectTexts.bind(clear) { textContent = it.clear }
        placeholderSection.body.append(ExampleBox.NAME { add(Col.NAME { add(team, Row.NAME { add(clear, teamReadout.root) }) }) })
        body.append(placeholderSection.root)

        val emptySelection = SectionBlock.NAME { show() }
        selectTexts.bind(emptySelection.heading) { textContent = it.emptySelectionHeading }
        selectTexts.bind(emptySelection.hint) { textContent = it.emptySelectionHint }
        body.append(emptySelection.root)

        val customLabel = SectionBlock.NAME { show() }
        selectTexts.bind(customLabel.heading) { textContent = it.customLabelHeading }
        selectTexts.bind(customLabel.hint) { textContent = it.customLabelHint }
        val assignee = field { it.assignee }
        val assigneeBox = VaadinTagName.selectListBox().apply { slot = SelectSlots.overlay }
        employees.forEach { person ->
            assigneeBox.append(
                VaadinTagName.selectItem {
                    value = "${person.id}"
                    label = person.displayName
                }.apply {
                    append(
                        Col.NAME { add(HtmlTagName.span { textContent = person.displayName }, HtmlTagName.span { textContent = person.profession }) },
                    )
                },
            )
        }
        assignee.append(assigneeBox)
        assignee.value = "${employees.first().id}"
        customLabel.body.append(ExampleBox.NAME { add(assignee) })
        body.append(customLabel.root)

        val presentation = SectionBlock.NAME { show() }
        selectTexts.bind(presentation.heading) { textContent = it.presentationHeading }
        selectTexts.bind(presentation.hint) { textContent = it.presentationHint }
        val doctors = field { it.chooseDoctor }
        doctors.style.width = 15.em
        val doctorBox = VaadinTagName.selectListBox().apply { slot = SelectSlots.overlay }
        employees.forEach { person ->
            doctorBox.append(
                VaadinTagName.selectItem { value = "${person.id}" }.apply {
                    append(
                        Row.NAME { add(VaadinTagName.avatar {
                                name = person.displayName
                                img = person.pictureUrl
                            }, Col.NAME { add(HtmlTagName.span { textContent = person.displayName }, HtmlTagName.span { textContent = person.profession }) }) },
                    )
                },
            )
        }
        doctors.append(doctorBox)
        doctors.value = "${employees.first().id}"
        presentation.body.append(ExampleBox.NAME { add(doctors) })
        body.append(presentation.root)

        val states = SectionBlock.NAME { show() }
        selectTexts.bind(states.heading) { textContent = it.statesHeading }
        val readonlySelect =
            VaadinTagName.select {
                value = "bravo"
                readonly = true
                items =
                    selectItems(
                        """
                        [
                          {"label": "Alpha", "value": "alpha"},
                          {"label": "Bravo", "value": "bravo"},
                          {"label": "Charlie", "value": "charlie"}
                        ]
                        """,
                    )
            }
        selectTexts.bind(readonlySelect) { readonlySelect.label = it.readonly }
        val disabledSelect =
            VaadinTagName.select {
                value = "alpha"
                disabled = true
                items =
                    selectItems(
                        """
                        [
                          {"label": "Alpha", "value": "alpha"},
                          {"label": "Bravo", "value": "bravo"}
                        ]
                        """,
                    )
            }
        selectTexts.bind(disabledSelect) { disabledSelect.label = it.disabled }
        states.body.append(ExampleBox.NAME { add(Row.NAME { add(readonlySelect, disabledSelect) }) })
        body.append(states.root)

        val styles = SectionBlock.NAME { show() }
        selectTexts.bind(styles.heading) { textContent = it.stylesHeading }
        selectTexts.bind(styles.hint) { textContent = it.stylesHint }
        val styled = VaadinTagName.select { value = "recent" }.addTheme(SelectVariants.alignRight, SelectVariants.small, SelectVariants.helperAbove)
        selectTexts.bind(styled) { styled.label = it.label }
        selectTexts.bind(styled) { styled.helperText = it.helperText }
        styled.items = selectItems(SORT_ITEMS_JSON)
        styles.body.append(ExampleBox.NAME { add(styled) })
        body.append(styles.root)

        selectTexts.bind(this) { showCopy(it) }
    }

    /** Writes the page's copy into the nodes that are not bound one by one. */
    private fun showCopy(copy: SelectTexts) {
        val meta = ENTRY.meta
        setTitle(meta.titleFor(copy.i18nLang))
        setSummary(meta.summaryFor(copy.i18nLang))

        showValue()
        showTeam()
    }

    private fun showValue() {
        readout.set("value = ", cities.value.ifEmpty { selectTexts.current.none })
    }

    private fun showTeam() {
        val copy = selectTexts.current
        teamReadout.set(copy.currentPrefix, team.value.ifEmpty { copy.empty })
    }

    companion object : SelectPageDefaultReference() {
        val ENTRY: CatalogEntry =
            CatalogEntry(
                id = "select",
                group = Groups.SELECTION,
                meta =
                    PageMeta(
                        title = bi("Select", "Select"),
                        summary =
                            bi(
                                "下拉单选：items 提供选项，value 是选中的字符串。",
                                "Dropdown single select: items provides the options and value is the selected " +
                                    "string.",
                            ),
                        docsUrl = "${Catalog.DOCS_BASE}/select",
                        sourcePath = "pages/selection/SelectPage.kt",
                    ),
                kitPage = { SelectPage.NAME() },
            )

        private val english: SelectTexts =
            SelectTexts(
                i18nLang = Langs.EN,
                basicHeading = "Basic usage",
                basicHint = "items takes an array of { label, value }; the dropdown renders in an overlay and " +
                    "value is a string.",
                city = "City",
                chooseOne = "Choose one",
                none = "(none)",
                featuresHeading = "Basic features",
                featuresHint = "label, helper-text, placeholder and a prefix icon make up the complete field; " +
                    "the tooltip is attached through its slot.",
                sortBy = "Sort by",
                helper = "Helper text",
                placeholder = "Placeholder",
                tooltipText = "Tooltip text",
                dividersHeading = "Dividers and disabled items",
                dividersHint = "Use { component: \"hr\" } in items for a divider; individual items can be marked " +
                    "disabled.",
                size = "Size",
                overlayHeading = "Overlay position and width",
                overlayHint = "no-vertical-overlap keeps the overlay from covering the field itself; " +
                    "--vaadin-select-overlay-width widens the dropdown independently.",
                employee = "Employee",
                placeholderHeading = "Placeholder and clearing",
                placeholderHint = "placeholder only shows while nothing is selected; setting value to an empty " +
                    "string returns the field to it.",
                team = "Team",
                nothingSelected = "Nothing selected yet",
                currentPrefix = "Current value: ",
                empty = "(empty)",
                clear = "Clear",
                emptySelectionHeading = "Empty selection item",
                emptySelectionHint = "Adding an item that represents \"no selection\" with a custom caption " +
                    "requires the Flow setEmptySelectionCaption API; the web component has no equivalent property, " +
                    "so it is not shown here.",
                customLabelHeading = "Custom item label",
                customLabelHint = "Build the dropdown content in the default slot; the label attribute of each " +
                    "item is what the field shows once selected.",
                assignee = "Assignee",
                presentationHeading = "Custom item presentation",
                presentationHint = "Items can hold an avatar and secondary information; the selected value still " +
                    "comes from label.",
                chooseDoctor = "Choose doctor",
                statesHeading = "Read-only and disabled",
                readonly = "Read-only",
                disabled = "Disabled",
                stylesHeading = "Style variants",
                stylesHint = "align-right aligns the text to the end, small compresses the height and " +
                    "helper-above-field puts the helper text below the label.",
                label = "Label",
                helperText = "Helper text",
            )
        private val chinese: SelectTexts =
            SelectTexts(
                i18nLang = Langs.ZH_HANS,
                basicHeading = "基本用法",
                basicHint = "items 接受 { label, value } 数组；下拉在浮层中渲染，value 是字符串。",
                city = "所在城市",
                chooseOne = "请选择",
                none = "（未选择）",
                featuresHeading = "基本特性",
                featuresHint = "label、helper-text、placeholder 与 prefix 图标组合成完整字段；tooltip 通过 slot 挂载。",
                sortBy = "排序方式",
                helper = "辅助信息",
                placeholder = "占位提示",
                tooltipText = "提示文本",
                dividersHeading = "分隔线与禁用条目",
                dividersHint = "items 里用 { component: \"hr\" } 插入分隔线；单个条目可以用 disabled 标为不可选。",
                size = "尺码",
                overlayHeading = "浮层位置与宽度",
                overlayHint = "no-vertical-overlap 禁止浮层覆盖输入框本身；--vaadin-select-overlay-width 单独设置下拉宽度。",
                employee = "员工",
                placeholderHeading = "占位符与清空",
                placeholderHint = "placeholder 只在没有选中值时显示；把 value 置空即可回到占位状态。",
                team = "团队",
                nothingSelected = "尚未选择",
                currentPrefix = "当前选择：",
                empty = "（空）",
                clear = "清空",
                emptySelectionHeading = "空选择项",
                emptySelectionHint = "在下拉列表里放一个表示「不选择」的条目、并自定义它的文案，需要 Flow 侧的 " +
                    "setEmptySelectionCaption API，Web Component 没有对应属性，这里不演示。",
                customLabelHeading = "自定义条目标签",
                customLabelHint = "用默认插槽自行组装下拉内容；条目上的 label 属性决定选中后显示在输入框里的文本。",
                assignee = "负责人",
                presentationHeading = "自定义条目呈现",
                presentationHint = "条目内部可以放头像与次要信息；选中值仍由 label 决定。",
                chooseDoctor = "选择医生",
                statesHeading = "只读与禁用",
                readonly = "只读",
                disabled = "禁用",
                stylesHeading = "样式变体",
                stylesHint = "align-right 让文本右对齐，small 压缩高度，helper-above-field 把辅助信息放到标签下。",
                label = "标签",
                helperText = "辅助信息",
            )
        private const val SIZES_JSON =
            """
            [
              {"label": "XS (out of stock)", "value": "xs", "disabled": true},
              {"label": "S", "value": "s"},
              {"label": "M", "value": "m"},
              {"label": "L", "value": "l"},
              {"label": "XL", "value": "xl"}
            ]
            """
        private const val DIVIDED_SORT_ITEMS_JSON =
            """
            [
              {"label": "Most recent first", "value": "recent"},
              {"component": "hr"},
              {"label": "Rating: high to low", "value": "rating-desc"},
              {"label": "Rating: low to high", "value": "rating-asc"},
              {"component": "hr"},
              {"label": "Price: high to low", "value": "price-desc"},
              {"label": "Price: low to high", "value": "price-asc"}
            ]
            """
        private val selectTexts: Translations<SelectTexts> = Translations(
            english,
            chinese,
        )
        /** Parses a JSON array of `{label, value, ...}` entries into the type `<vaadin-select>` takes. */
        private fun selectItems(json: String): Array<SelectItemData> =
            jsArray<JsAny>(json).unsafeCast<Array<SelectItemData>>()
    }
}
