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
import io.github.shijianjs.ktjs.vaadin.checkboxgroup.CheckboxGroupSlots
import io.github.shijianjs.ktjs.vaadin.themablemixin.addTheme
import demo.CatalogEntry
import demo.Catalog
import demo.Groups
import demo.bi
import demo.ui.PageFrame
import demo.ui.PageMeta
import demo.ui.Readout
import demo.ui.joinValues
import demo.ui.listen
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.checkboxgroup.CheckboxGroupElement
import io.github.shijianjs.ktjs.vaadin.checkboxgroup.CheckboxGroupEvents
import web.dom.clickEvent
import web.events.addHandler
import io.github.shijianjs.ktjs.vaadin.checkboxgroup.CheckboxGroupVariants

internal class CheckboxGroupPage : DemoPage() {

    private val frame = PageFrame(ENTRY)

    /** The last line put in the shared result readout, so a language switch rewrites it in place. */
    private var lastResult: ((CheckboxGroupTexts) -> Pair<String, String>)? = null

    private val skills: CheckboxGroupElement = VaadinTagName.checkboxGroup()

    private val result = Readout("value = css, html")

    init {
        frame.mount(this)

        val basic = SectionBlock.NAME { show() }
        checkboxGroupTexts.bind(basic.heading) { textContent = it.basicHeading }
        checkboxGroupTexts.bind(basic.hint) { textContent = it.basicHint }
        val group = VaadinTagName.checkboxGroup().addTheme(CheckboxGroupVariants.vertical)
        checkboxGroupTexts.bind(group) { group.label = it.groupLabel }
        checkboxGroupTexts.bind(group) { group.helperText = it.groupHelper }
        group.dataTestAttr.value = "checkbox-group"
        group.append(
            VaadinTagName.checkbox {
                value = "kotlin"
                textContent = "Kotlin"
            },
            VaadinTagName.checkbox {
                value = "java"
                textContent = "Java"
            },
            VaadinTagName.checkbox {
                value = "js"
                textContent = "JavaScript"
            },
        )
        val readout = Readout("value = []")
        group.listen(CheckboxGroupEvents.valueChanged) {
            readout.set("value = ", joinValues(group.value).ifEmpty { "[]" })
        }
        basic.body.append(ExampleBox.NAME { add(Col.NAME { add(group, readout.root) }) })
        body.append(basic.root)

        val preset = SectionBlock.NAME { show() }
        checkboxGroupTexts.bind(preset.heading) { textContent = it.presetHeading }
        checkboxGroupTexts.bind(preset.hint) { textContent = it.presetHint }
        skills.required = true
        checkboxGroupTexts.bind(skills) { skills.label = it.skillsLabel }
        checkboxGroupTexts.bind(skills) { skills.errorMessage = it.skillsError }
        skills.value = arrayOf("css", "html")
        skills.append(
            VaadinTagName.checkbox {
                value = "css"
                textContent = "CSS"
            },
            VaadinTagName.checkbox {
                value = "html"
                textContent = "HTML"
            },
            VaadinTagName.checkbox {
                value = "kotlin"
                textContent = "Kotlin"
            },
        )
        val validateButton = VaadinTagName.button()
        checkboxGroupTexts.bind(validateButton) { textContent = it.validate }
        validateButton.also {
            clickEvent.addHandler {
                val ok = skills.validate()
                lastResult = { copy -> copy.validationPrefix to if (ok) copy.passed else copy.failed }
                showResult()
            }
        }
        skills.listen(CheckboxGroupEvents.valueChanged) {
            val values = joinValues(skills.value).ifEmpty { "[]" }
            lastResult = { copy -> copy.selectedPrefix to values }
            showResult()
        }
        preset.body.append(ExampleBox.NAME { add(Col.NAME { add(skills, Row.NAME { add(validateButton, result.root) }) }) })
        body.append(preset.root)

        val features = SectionBlock.NAME { show() }
        checkboxGroupTexts.bind(features.heading) { textContent = it.featuresHeading }
        checkboxGroupTexts.bind(features.hint) { textContent = it.featuresHint }
        val plain = VaadinTagName.checkboxGroup()
        checkboxGroupTexts.bind(plain) { plain.label = it.label }
        checkboxGroupTexts.bind(plain) { plain.helperText = it.helper }
        val languages = VaadinTagName.checkboxGroup().addTheme(CheckboxGroupVariants.vertical)
        checkboxGroupTexts.bind(languages) { languages.label = it.label }
        checkboxGroupTexts.bind(languages) { languages.helperText = it.helper }
        val tooltip = VaadinTagName.tooltip().apply { slot = CheckboxGroupSlots.tooltip }
        checkboxGroupTexts.bind(tooltip) { tooltip.text = it.tooltipText }
        val item1 = VaadinTagName.checkbox { value = "1" }
        checkboxGroupTexts.bind(item1) { textContent = it.item1 }
        val item2 = VaadinTagName.checkbox { value = "2" }
        checkboxGroupTexts.bind(item2) { textContent = it.item2 }
        val item3 = VaadinTagName.checkbox { value = "3" }
        checkboxGroupTexts.bind(item3) { textContent = it.item3 }
        languages.append(tooltip, item1, item2, item3)
        features.body.append(ExampleBox.NAME { add(Col.NAME { add(plain, languages) }) })
        body.append(features.root)

        val states = SectionBlock.NAME { show() }
        checkboxGroupTexts.bind(states.heading) { textContent = it.statesHeading }
        val readonlyGroup = VaadinTagName.checkboxGroup().addTheme(CheckboxGroupVariants.vertical)
        checkboxGroupTexts.bind(readonlyGroup) { readonlyGroup.label = it.readonly }
        readonlyGroup.readonly = true
        readonlyGroup.value = arrayOf("a")
        val optionA = VaadinTagName.checkbox { value = "a" }
        checkboxGroupTexts.bind(optionA) { textContent = it.optionA }
        val optionB = VaadinTagName.checkbox { value = "b" }
        checkboxGroupTexts.bind(optionB) { textContent = it.optionB }
        readonlyGroup.append(optionA, optionB)
        val disabledGroup = VaadinTagName.checkboxGroup().addTheme(CheckboxGroupVariants.vertical)
        checkboxGroupTexts.bind(disabledGroup) { disabledGroup.label = it.disabled }
        disabledGroup.disabled = true
        val engineering = VaadinTagName.checkbox { value = "engineering" }
        checkboxGroupTexts.bind(engineering) { textContent = it.engineering }
        val humanResources = VaadinTagName.checkbox { value = "hr" }
        checkboxGroupTexts.bind(humanResources) { textContent = it.humanResources }
        val marketing = VaadinTagName.checkbox { value = "marketing" }
        checkboxGroupTexts.bind(marketing) { textContent = it.marketing }
        disabledGroup.append(engineering, humanResources, marketing)
        states.body.append(ExampleBox.NAME { add(Row.NAME { add(readonlyGroup, disabledGroup) }) })
        body.append(states.root)

        checkboxGroupTexts.bind(this) { showCopy(it) }
    }

    /** Writes the page's copy into the nodes that are not bound one by one. */
    private fun showCopy(copy: CheckboxGroupTexts) {
        val meta = ENTRY.meta
        setTitle(meta.titleFor(copy.i18nLang))
        setSummary(meta.summaryFor(copy.i18nLang))

        showResult()
    }

    /** Writes the shared result readout from whatever the last event asked it to say. */
    private fun showResult() {
        val copy = checkboxGroupTexts.current
        lastResult?.invoke(copy)?.let { (prefix, value) -> result.set(prefix, value) }
    }

    companion object : CheckboxGroupPageDefaultReference() {
        val ENTRY: CatalogEntry =
            CatalogEntry(
                id = "checkbox-group",
                group = Groups.SELECTION,
                meta =
                    PageMeta(
                        title = bi("Checkbox Group", "Checkbox Group"),
                        summary =
                            bi(
                                "多选组：value 是数组，支持必填校验与整体只读。",
                                "Multi-select group: value is an array, with required validation and a " +
                                    "group-wide read-only state.",
                            ),
                        docsUrl = "${Catalog.DOCS_BASE}/checkbox",
                        docsNote =
                            bi(
                                "Checkbox Group 与 Checkbox 共用一页官方文档。",
                                "Checkbox Group shares the Checkbox documentation page.",
                            ),
                        sourcePath = "pages/selection/CheckboxGroupPage.kt",
                    ),
                kitPage = { CheckboxGroupPage.NAME() },
            )

        private val english: CheckboxGroupTexts =
            CheckboxGroupTexts(
                i18nLang = Langs.EN,
                basicHeading = "Basic usage",
                basicHint = "The value of a checkbox-group is an array; the items are told apart by their value " +
                    "property.",
                groupLabel = "Languages used",
                groupHelper = "Multiple answers are allowed",
                presetHeading = "Preset values and validation",
                presetHint = "value can be preset; required makes validate() fail on an empty selection.",
                skillsLabel = "Skills (required)",
                skillsError = "Select at least one",
                validate = "Validate",
                validationPrefix = "Validation: ",
                passed = "passed",
                failed = "failed",
                selectedPrefix = "Selected: ",
                featuresHeading = "Label, helper text and tooltip",
                featuresHint = "label and helper-text live on the group; a tooltip is attached to the field " +
                    "through slot=\"tooltip\".",
                label = "Label",
                helper = "Helper text",
                tooltipText = "Tooltip text",
                item1 = "Item 1",
                item2 = "Item 2",
                item3 = "Item 3",
                optionA = "Option A",
                optionB = "Option B",
                statesHeading = "Read-only and disabled",
                readonly = "Read-only",
                disabled = "Disabled",
                engineering = "Engineering",
                humanResources = "Human Resources",
                marketing = "Marketing",
            )
        private val chinese: CheckboxGroupTexts =
            CheckboxGroupTexts(
                i18nLang = Langs.ZH_HANS,
                basicHeading = "基本用法",
                basicHint = "checkbox-group 的 value 是数组，子项通过 value 属性区分。",
                groupLabel = "使用的语言",
                groupHelper = "可以多选",
                presetHeading = "预设值与校验",
                presetHint = "value 可以预先赋值；required 在空选择时让 validate() 失败。",
                skillsLabel = "技能（必填）",
                skillsError = "至少选择一项",
                validate = "校验",
                validationPrefix = "校验：",
                passed = "通过",
                failed = "失败",
                selectedPrefix = "已选：",
                featuresHeading = "标签、辅助信息与提示",
                featuresHint = "label 与 helper-text 直接写在组上；tooltip 通过 slot=\"tooltip\" 挂到字段上。",
                label = "标签",
                helper = "辅助信息",
                tooltipText = "提示文本",
                item1 = "选项 1",
                item2 = "选项 2",
                item3 = "选项 3",
                optionA = "选项 A",
                optionB = "选项 B",
                statesHeading = "只读与禁用",
                readonly = "只读",
                disabled = "禁用",
                engineering = "工程",
                humanResources = "人力资源",
                marketing = "市场",
            )
        private val checkboxGroupTexts: Translations<CheckboxGroupTexts> = Translations(
            english,
            chinese,
        )
    }
}
