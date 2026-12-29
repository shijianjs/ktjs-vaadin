package demo.pages.selection

import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.demo.page.Row
import io.github.shijianjs.ktjs.demo.page.Col
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.demo.marker.dataTestAttr
import io.github.shijianjs.ktjs.dom.element.invoke
import demo.CatalogEntry
import demo.Catalog
import demo.Groups
import demo.bi
import demo.pages.fixtures.people
import demo.ui.PageFrame
import demo.ui.PageMeta
import demo.ui.Readout
import demo.ui.joinValues
import demo.ui.listen
import io.github.shijianjs.ktjs.vaadin.a11ybase.ListOrientations
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.item.ItemElement
import io.github.shijianjs.ktjs.vaadin.listbox.ListBoxEvents
import web.cssom.px
import web.html.HTMLSpanElement
import web.html.HtmlTagName

internal class ListBoxPage : DemoPage() {

    private val frame = PageFrame(ENTRY)

    /** The five toggle items of the first example, in list order. */
    private val toggleItems: List<ItemElement> = List(5) { VaadinTagName.item() }

    /** The three status items of the second example, in list order. */
    private val statusItems: List<ItemElement> = List(3) { VaadinTagName.item() }

    /** The three status items of the third example, in list order. */
    private val singleItems: List<ItemElement> = List(3) { VaadinTagName.item() }

    /** The profession spans of the rich example: the only part of those items that is copy. */
    private val professionSpans: List<HTMLSpanElement> = List(5) { HtmlTagName.span() }

    private val horizontalItems: List<ItemElement> = List(3) { VaadinTagName.item() }

    private val disabledItems: List<ItemElement> = List(2) { VaadinTagName.item() }

    init {
        frame.mount(this)

        val dividers = SectionBlock.NAME { show() }
        listBoxTexts.bind(dividers.heading) { textContent = it.dividersHeading }
        listBoxTexts.bind(dividers.hint) { textContent = it.dividersHint }
        val separated = VaadinTagName.listBox { multiple = true }
        separated.selectedValues = arrayOf(0.0, 2.0, 3.0)
        listBoxTexts.bind(toggleItems[0]) { textContent = it.assignee }
        listBoxTexts.bind(toggleItems[1]) { textContent = it.dueDate }
        listBoxTexts.bind(toggleItems[2]) { textContent = it.status }
        listBoxTexts.bind(toggleItems[3]) { textContent = it.thumbnail }
        listBoxTexts.bind(toggleItems[4]) { textContent = it.preview }
        separated.append(
            toggleItems[0],
            toggleItems[1],
            toggleItems[2],
            HtmlTagName.hr(),
            toggleItems[3],
            toggleItems[4],
        )
        val separatedReadout = Readout("selectedValues = 0, 2, 3")
        separated.listen(ListBoxEvents.selectedValuesChanged) {
            separatedReadout.set("selectedValues = ", joinValues(separated.selectedValues).ifEmpty { "[]" })
        }
        dividers.body.append(ExampleBox.NAME { add(Col.NAME { add(separated, separatedReadout.root) }) })
        body.append(dividers.root)

        val disabledItemsSection = SectionBlock.NAME { show() }
        listBoxTexts.bind(disabledItemsSection.heading) { textContent = it.disabledHeading }
        listBoxTexts.bind(disabledItemsSection.hint) { textContent = it.disabledHint }
        val withDisabled = VaadinTagName.listBox()
        withDisabled.selected = 0.0
        listBoxTexts.bind(statusItems[0]) { textContent = it.inProgressWithCount }
        listBoxTexts.bind(statusItems[1]) { textContent = it.doneWithCount }
        listBoxTexts.bind(statusItems[2]) { textContent = it.cancelledWithCount }
        statusItems[2].disabled = true
        withDisabled.append(*statusItems.toTypedArray())
        disabledItemsSection.body.append(ExampleBox.NAME { add(withDisabled) })
        body.append(disabledItemsSection.root)

        val single = SectionBlock.NAME { show() }
        listBoxTexts.bind(single.heading) { textContent = it.singleHeading }
        listBoxTexts.bind(single.hint) { textContent = it.singleHint }
        val singleBox = VaadinTagName.listBox()
        singleBox.dataTestAttr.value = "list-box-single"
        singleBox.selected = 0.0
        listBoxTexts.bind(singleItems[0]) { textContent = it.inProgress }
        listBoxTexts.bind(singleItems[1]) { textContent = it.done }
        listBoxTexts.bind(singleItems[2]) { textContent = it.cancelled }
        singleBox.append(*singleItems.toTypedArray())
        val readout = Readout("selected = 0")
        singleBox.listen(ListBoxEvents.selectedChanged) {
            readout.set("selected = ", singleBox.selected.toString())
        }
        single.body.append(ExampleBox.NAME { add(Row.NAME { add(singleBox, readout.root) }) })
        body.append(single.root)

        val multipleSection = SectionBlock.NAME { show() }
        listBoxTexts.bind(multipleSection.heading) { textContent = it.multipleHeading }
        listBoxTexts.bind(multipleSection.hint) { textContent = it.multipleHint }
        val multiBox = VaadinTagName.listBox { multiple = true }
        multiBox.selectedValues = arrayOf(0.0, 3.0)
        multiBox.style.height = 200.px
        multiBox.append(
            *people(20).map { person -> VaadinTagName.item { textContent = person.displayName } }.toTypedArray(),
        )
        val multiReadout = Readout("selectedValues = 0, 3")
        multiBox.listen(ListBoxEvents.selectedValuesChanged) {
            multiReadout.set("selectedValues = ", joinValues(multiBox.selectedValues).ifEmpty { "[]" })
        }
        multipleSection.body.append(ExampleBox.NAME { add(Col.NAME { add(multiBox, multiReadout.root) }) })
        body.append(multipleSection.root)

        val presentation = SectionBlock.NAME { show() }
        listBoxTexts.bind(presentation.heading) { textContent = it.presentationHeading }
        listBoxTexts.bind(presentation.hint) { textContent = it.presentationHint }
        val rich = VaadinTagName.listBox { multiple = true }
        rich.selectedValues = arrayOf(0.0, 2.0)
        val people = people(5)
        rich.append(
            *people.mapIndexed { index, person ->
                VaadinTagName.item {
                    append(
                        Row.NAME { add(VaadinTagName.avatar {
                                name = person.displayName
                                img = person.pictureUrl
                            }, Col.NAME { add(HtmlTagName.span { textContent = person.displayName }, professionSpans[index]) }) },
                    )
                }
            }.toTypedArray(),
        )
        professionSpans.forEachIndexed { index, span ->
            listBoxTexts.bind(span) { textContent = it.professions[index % it.professions.size] }
        }
        presentation.body.append(ExampleBox.NAME { add(rich) })
        body.append(presentation.root)

        val orientationSection = SectionBlock.NAME { show() }
        listBoxTexts.bind(orientationSection.heading) { textContent = it.orientationHeading }
        listBoxTexts.bind(orientationSection.hint) { textContent = it.orientationHint }
        val horizontal = VaadinTagName.listBox { orientation = ListOrientations.horizontal }
        listBoxTexts.bind(horizontalItems[0]) { textContent = it.one }
        listBoxTexts.bind(horizontalItems[1]) { textContent = it.two }
        listBoxTexts.bind(horizontalItems[2]) { textContent = it.three }
        horizontal.append(*horizontalItems.toTypedArray())
        val disabledBox = VaadinTagName.listBox()
        disabledBox.disabled = true
        listBoxTexts.bind(disabledItems[0]) { textContent = it.disabledItemOne }
        listBoxTexts.bind(disabledItems[1]) { textContent = it.disabledItemTwo }
        disabledBox.append(*disabledItems.toTypedArray())
        orientationSection.body.append(ExampleBox.NAME { add(Row.NAME { add(horizontal, disabledBox) }) })
        body.append(orientationSection.root)

        listBoxTexts.bind(this) { showCopy(it) }
    }

    /** Writes the page's copy into the nodes that are not bound one by one. */
    private fun showCopy(copy: ListBoxTexts) {
        val meta = ENTRY.meta
        setTitle(meta.titleFor(copy.i18nLang))
        setSummary(meta.summaryFor(copy.i18nLang))
    }

    companion object : ListBoxPageDefaultReference() {
        val ENTRY: CatalogEntry =
            CatalogEntry(
                id = "list-box",
                group = Groups.SELECTION,
                meta =
                    PageMeta(
                        title = bi("List Box", "List Box"),
                        summary =
                            bi(
                                "可滚动的选项列表，支持分隔线、禁用条目、单选与多选。",
                                "Scrollable list of options with dividers, disabled items, single and multiple " +
                                    "selection.",
                            ),
                        docsUrl = "${Catalog.DOCS_BASE}/list-box",
                        sourcePath = "pages/selection/ListBoxPage.kt",
                    ),
                kitPage = { ListBoxPage.NAME() },
            )

        private val english: ListBoxTexts = ListBoxTexts(
            i18nLang = Langs.EN,
            dividersHeading = "Dividers",
            dividersHint = "A list can mix in <hr> elements as group dividers; they take no part in selection.",
            assignee = "Show assignee",
            dueDate = "Show due date",
            status = "Show status",
            thumbnail = "Show thumbnail",
            preview = "Show preview",
            disabledHeading = "Disabled items",
            disabledHint = "Individual items can be disabled while the rest of the list stays interactive.",
            inProgressWithCount = "In progress (2)",
            doneWithCount = "Done (4)",
            cancelledWithCount = "Cancelled (0)",
            singleHeading = "Single selection",
            singleHint = "selected is the index of the selected item (Double); it is undefined when nothing is selected.",
            inProgress = "In progress",
            done = "Done",
            cancelled = "Cancelled",
            multipleHeading = "Multiple selection",
            multipleHint = "With multiple on, selectedValues reads and writes every selected index; the list scrolls " +
                "inside a fixed height.",
            presentationHeading = "Custom item presentation",
            presentationHint = "Item content is plain DOM: avatar, name and profession, highlighted together with the " +
                "selection state.",
            orientationHeading = "Orientation and disabled state",
            orientationHint = "orientation sets the layout direction; disabling blocks the whole group.",
            one = "One",
            two = "Two",
            three = "Three",
            disabledItemOne = "Disabled item 1",
            disabledItemTwo = "Disabled item 2",
            professions = listOf(
                "Software Engineer",
                "Product Designer",
                "Data Analyst",
                "Frontend Developer",
                "Architect",
                "Test Engineer",
            ),
        )
        private val chinese: ListBoxTexts = ListBoxTexts(
            i18nLang = Langs.ZH_HANS,
            dividersHeading = "分隔线",
            dividersHint = "列表里可以混入 <hr> 作为分组分隔线，它不参与选择。",
            assignee = "显示负责人",
            dueDate = "显示截止日期",
            status = "显示状态",
            thumbnail = "显示缩略图",
            preview = "显示预览",
            disabledHeading = "禁用条目",
            disabledHint = "单个条目可以单独禁用，列表其余部分仍可交互。",
            inProgressWithCount = "进行中 (2)",
            doneWithCount = "已完成 (4)",
            cancelledWithCount = "已取消 (0)",
            singleHeading = "单选",
            singleHint = "selected 是选中项的下标（Double），未选中时为 undefined。",
            inProgress = "进行中",
            done = "已完成",
            cancelled = "已取消",
            multipleHeading = "多选",
            multipleHint = "multiple 打开后用 selectedValues 读写所有选中下标；列表可滚动，固定高度即可。",
            presentationHeading = "自定义条目呈现",
            presentationHint = "条目内容是普通 DOM：头像 + 姓名 + 职业，随选中状态一并高亮。",
            orientationHeading = "方向与禁用",
            orientationHint = "orientation 控制排布方向，禁用后整组不可交互。",
            one = "一",
            two = "二",
            three = "三",
            disabledItemOne = "禁用项一",
            disabledItemTwo = "禁用项二",
            professions = listOf("软件工程师", "产品设计师", "数据分析师", "前端开发", "架构师", "测试工程师"),
        )
        private val listBoxTexts: Translations<ListBoxTexts> = Translations(
            english,
            chinese,
        )
    }
}
