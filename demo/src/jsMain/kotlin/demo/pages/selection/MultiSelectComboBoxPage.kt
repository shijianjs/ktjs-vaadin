package demo.pages.selection

import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.demo.page.Row
import io.github.shijianjs.ktjs.demo.page.Col
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.demo.marker.dataTestAttr
import io.github.shijianjs.ktjs.dom.element.invoke
import demo.CatalogEntry
import demo.Catalog
import demo.Groups
import demo.bi
import demo.ui.PageFrame
import demo.ui.PageMeta
import demo.ui.Readout
import demo.ui.jsArray
import demo.ui.jsObject
import demo.ui.listen
import kotlin.js.JsAny
import kotlin.js.js
import kotlin.js.unsafeCast
import io.github.shijianjs.ktjs.vaadin.checkbox.CheckboxEvents
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.multiselectcombobox.MultiSelectComboBoxElement
import io.github.shijianjs.ktjs.vaadin.multiselectcombobox.MultiSelectComboBoxEvents
import web.cssom.px

internal class MultiSelectComboBoxPage : DemoPage() {

    private val frame = PageFrame(ENTRY)

    /** The field whose selection the readout follows, kept as a field so a switch can re-render it. */
    private val multi: MultiSelectComboBoxElement = VaadinTagName.multiSelectComboBox()

    private val readout = Readout("")

    init {
        frame.mount(this)
        addSheet(FRUIT_SHEET)

        val countries = jsArray<JsAny>(COUNTRIES_JSON)

        val basic = SectionBlock.NAME { show() }
        multiSelectComboBoxTexts.bind(basic.heading) { textContent = it.basicHeading }
        multiSelectComboBoxTexts.bind(basic.hint) { textContent = it.basicHint }
        multi.itemLabelPath = "name"
        multi.itemIdPath = "id"
        multi.items = countries
        multiSelectComboBoxTexts.bind(multi) { multi.label = it.countries }
        multi.dataTestAttr.value = "multi-select-combo-box"
        multi.style.width = 300.px
        multi.listen(MultiSelectComboBoxEvents.selectedItemsChanged) { showSelection() }
        basic.body.append(ExampleBox.NAME { add(Col.NAME { add(multi, readout.root) }) })
        body.append(basic.root)

        val selection = SectionBlock.NAME { show() }
        multiSelectComboBoxTexts.bind(selection.heading) { textContent = it.presetHeading }
        multiSelectComboBoxTexts.bind(selection.hint) { textContent = it.presetHint }
        val preset =
            VaadinTagName.multiSelectComboBox {
                itemLabelPath = "name"
                itemIdPath = "id"
                items = countries
                selectedItems = countries.copyOfRange(0, 4)
            }
        multiSelectComboBoxTexts.bind(preset) { preset.label = it.countries }
        preset.style.width = 300.px
        selection.body.append(ExampleBox.NAME { add(preset) })
        body.append(selection.root)

        val selectionChange = SectionBlock.NAME { show() }
        multiSelectComboBoxTexts.bind(selectionChange.heading) { textContent = it.changeHeading }
        multiSelectComboBoxTexts.bind(selectionChange.hint) { textContent = it.changeHint }
        val summary = VaadinTagName.textArea { readonly = true }
        multiSelectComboBoxTexts.bind(summary) { summary.label = it.selectedCountries }
        val changing =
            VaadinTagName.multiSelectComboBox {
                itemLabelPath = "name"
                itemIdPath = "id"
                items = countries
            }
        multiSelectComboBoxTexts.bind(changing) { changing.label = it.countries }
        changing.listen(MultiSelectComboBoxEvents.selectedItemsChanged) {
            summary.value = itemNames(changing.selectedItems)
        }
        selectionChange.body.append(ExampleBox.NAME { add(Row.NAME { add(changing, summary) }) })
        body.append(selectionChange.root)

        val readonly = SectionBlock.NAME { show() }
        multiSelectComboBoxTexts.bind(readonly.heading) { textContent = it.readonlyHeading }
        multiSelectComboBoxTexts.bind(readonly.hint) { textContent = it.readonlyHint }
        val readonlyBox =
            VaadinTagName.multiSelectComboBox {
                itemLabelPath = "name"
                itemIdPath = "id"
                items = countries
                selectedItems = countries.copyOfRange(0, 4)
                this.readonly = true
            }
        multiSelectComboBoxTexts.bind(readonlyBox) { readonlyBox.label = it.countries }
        readonlyBox.style.width = 300.px
        readonly.body.append(ExampleBox.NAME { add(readonlyBox) })
        body.append(readonly.root)

        val autoExpand = SectionBlock.NAME { show() }
        multiSelectComboBoxTexts.bind(autoExpand.heading) { textContent = it.expandHeading }
        multiSelectComboBoxTexts.bind(autoExpand.hint) { textContent = it.expandHint }
        val expanding =
            VaadinTagName.multiSelectComboBox {
                itemLabelPath = "name"
                itemIdPath = "id"
                items = countries
                selectedItems = countries.copyOfRange(0, 4)
                autoExpandHorizontally = true
                autoExpandVertically = true
            }
        multiSelectComboBoxTexts.bind(expanding) { expanding.label = it.countries }
        autoExpand.body.append(ExampleBox.NAME { add(expanding) })
        body.append(autoExpand.root)

        val selectedOnTop = SectionBlock.NAME { show() }
        multiSelectComboBoxTexts.bind(selectedOnTop.heading) { textContent = it.onTopHeading }
        multiSelectComboBoxTexts.bind(selectedOnTop.hint) { textContent = it.onTopHint }
        val onTop =
            VaadinTagName.multiSelectComboBox {
                itemLabelPath = "name"
                itemIdPath = "id"
                items = countries
                selectedItems = countries.copyOfRange(4, 6)
                selectedItemsOnTop = true
            }
        multiSelectComboBoxTexts.bind(onTop) { onTop.label = it.countries }
        selectedOnTop.body.append(ExampleBox.NAME { add(onTop) })
        body.append(selectedOnTop.root)

        val collapseChipsSection = SectionBlock.NAME { show() }
        multiSelectComboBoxTexts.bind(collapseChipsSection.heading) { textContent = it.collapseHeading }
        multiSelectComboBoxTexts.bind(collapseChipsSection.hint) { textContent = it.collapseHint }
        val collapsing =
            VaadinTagName.multiSelectComboBox {
                itemLabelPath = "name"
                itemIdPath = "id"
                items = countries
                selectedItems = countries.copyOfRange(0, 3)
                collapseChips = true
            }
        multiSelectComboBoxTexts.bind(collapsing) { collapsing.label = it.countries }
        collapsing.style.width = 250.px
        val collapseToggle = VaadinTagName.checkbox()
        multiSelectComboBoxTexts.bind(collapseToggle) { collapseToggle.label = it.collapseChips }
        collapseToggle.checked = true
        collapseToggle.listen(CheckboxEvents.checkedChanged) { collapsing.collapseChips = collapseToggle.checked }
        collapseChipsSection.body.append(ExampleBox.NAME { add(Col.NAME { add(collapsing, collapseToggle) }) })
        body.append(collapseChipsSection.root)

        val classNames = SectionBlock.NAME { show() }
        multiSelectComboBoxTexts.bind(classNames.heading) { textContent = it.classNamesHeading }
        multiSelectComboBoxTexts.bind(classNames.hint) { textContent = it.classNamesHint }
        val fruits = jsArray<JsAny>(FRUITS_JSON)
        val fruit =
            VaadinTagName.multiSelectComboBox {
                items = fruits
                selectedItems = fruits.copyOfRange(0, 2)
                itemClassNameGenerator = { item -> fruitClass(item.unsafeCast<String>()) }
            }
        multiSelectComboBoxTexts.bind(fruit) { fruit.label = it.fruit }
        fruit.style.width = 300.px
        classNames.body.append(ExampleBox.NAME { add(fruit) })
        body.append(classNames.root)

        val i18nSection = SectionBlock.NAME { show() }
        multiSelectComboBoxTexts.bind(i18nSection.heading) { textContent = it.i18nHeading }
        multiSelectComboBoxTexts.bind(i18nSection.hint) { textContent = it.i18nHint }
        val localized =
            VaadinTagName.multiSelectComboBox {
                label = "Länder"
                itemLabelPath = "name"
                itemIdPath = "id"
                items = countries
                i18n =
                    jsObject(
                        """
                        {
                          "cleared": "Alle Einträge entfernt",
                          "focused": " ausgewählt. Drücke Rücktaste zum Entfernen",
                          "selected": " hinzugefügt",
                          "deselected": " entfernt",
                          "total": "{count} Einträge ausgewählt"
                        }
                        """,
                    )
            }
        localized.style.width = 300.px
        i18nSection.body.append(ExampleBox.NAME { add(localized) })
        body.append(i18nSection.root)

        multiSelectComboBoxTexts.bind(this) { showCopy(it) }
    }

    /** Writes the page's copy into the nodes that are not bound one by one. */
    private fun showCopy(copy: MultiSelectComboBoxTexts) {
        val meta = ENTRY.meta
        setTitle(meta.titleFor(copy.i18nLang))
        setSummary(meta.summaryFor(copy.i18nLang))

        showSelection()
    }

    /** The readout follows the chips: the count alone while empty, the count plus the names after. */
    private fun showSelection() {
        val copy = multiSelectComboBoxTexts.current
        val count = multi.selectedItems.size
        if (count == 0) {
            readout.set(copy.selectedCount(0))
        } else {
            readout.set(copy.selectedPrefix(count), itemNames(multi.selectedItems))
        }
    }

    companion object : MultiSelectComboBoxPageDefaultReference() {
        val ENTRY: CatalogEntry =
            CatalogEntry(
                id = "multi-select-combo-box",
                group = Groups.SELECTION,
                meta =
                    PageMeta(
                        title = bi("Multi-Select Combo Box", "Multi-Select Combo Box"),
                        summary =
                            bi(
                                "多选下拉：选中项显示为 chip，selectedItems 是选中的对象数组。",
                                "Multi-select dropdown: selections show as chips and selectedItems holds the " +
                                    "selected objects.",
                            ),
                        docsUrl = "${Catalog.DOCS_BASE}/multi-select-combo-box",
                        sourcePath = "pages/selection/MultiSelectComboBoxPage.kt",
                    ),
                kitPage = { MultiSelectComboBoxPage.NAME() },
            )

        private val english: MultiSelectComboBoxTexts =
            MultiSelectComboBoxTexts(
                i18nLang = Langs.EN,
                basicHeading = "Basic usage",
                basicHint = "item-id-path compares object identity; selectedItems holds the selected objects.",
                countries = "Countries",
                selectedCount = { count -> "$count selected" },
                selectedPrefix = { count -> "$count selected: " },
                presetHeading = "Preselected items",
                presetHint = "selectedItems can be assigned directly; the number of chips follows it.",
                changeHeading = "Selection change",
                changeHint = "The detail of selected-items-changed carries the current selection, which can " +
                    "drive another field.",
                selectedCountries = "Selected Countries",
                readonlyHeading = "Read-only",
                readonlyHint = "readonly keeps the chips visible but blocks adding and removing.",
                expandHeading = "Auto expand",
                expandHint = "auto-expand-horizontally / auto-expand-vertically let the field grow with the " +
                    "chips instead of scrolling.",
                onTopHeading = "Selected items on top",
                onTopHint = "selected-items-on-top moves the selected entries to the top of the dropdown, " +
                    "which helps in long lists.",
                collapseHeading = "Collapse chips",
                collapseHint = "collapseChips folds the overflowing chips into a counter and can be toggled live.",
                collapseChips = "Collapse chips",
                classNamesHeading = "Item class names",
                classNamesHint = "itemClassNameGenerator applies to both the chips and the dropdown items.",
                fruit = "Fruit",
                i18nHeading = "Internationalization",
                i18nHint = "i18n overrides the cleared / selected / deselected / counter messages; the example " +
                    "keeps the German strings of the official documentation.",
            )
        private val chinese: MultiSelectComboBoxTexts =
            MultiSelectComboBoxTexts(
                i18nLang = Langs.ZH_HANS,
                basicHeading = "基本用法",
                basicHint = "item-id-path 用来比较对象身份；selectedItems 是选中对象的数组。",
                countries = "国家",
                selectedCount = { count -> "已选 $count 项" },
                selectedPrefix = { count -> "已选 $count 项：" },
                presetHeading = "预设选中项",
                presetHint = "selectedItems 可以直接赋值，chip 数量随选中项变化。",
                changeHeading = "选择变更",
                changeHint = "selected-items-changed 的 detail 带当前选中数组，可以同步到其他字段。",
                selectedCountries = "已选国家",
                readonlyHeading = "只读",
                readonlyHint = "readonly 保留 chip 展示，但用户不能添加或移除。",
                expandHeading = "自动展开",
                expandHint = "auto-expand-horizontally / auto-expand-vertically 让字段随 chip 数量变大，而不是滚动。",
                onTopHeading = "选中项置顶",
                onTopHint = "selected-items-on-top 把已选项排到下拉列表最前面，长列表里更容易核对。",
                collapseHeading = "折叠 chip",
                collapseHint = "collapseChips 把溢出的 chip 折叠成计数，可以由页面上的开关实时切换。",
                collapseChips = "折叠 chip",
                classNamesHeading = "选项类名",
                classNamesHint = "itemClassNameGenerator 同时作用在 chip 与下拉条目上。",
                fruit = "水果",
                i18nHeading = "国际化",
                i18nHint = "i18n 覆盖清除、选中、取消与计数的提示文案；示例沿用官方文档的德语字符串。",
            )
        private val multiSelectComboBoxTexts: Translations<MultiSelectComboBoxTexts> = Translations(
            english,
            chinese,
        )
        /** Reads the `name` field of the selected country objects. */
        private fun itemNames(items: Array<JsAny>): String =
            items.joinToString(", ") { item -> js("(item) => String(item.name)")(item) as String }
    }
}
