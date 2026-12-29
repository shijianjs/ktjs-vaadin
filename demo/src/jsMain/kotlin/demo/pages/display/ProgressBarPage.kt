package demo.pages.display

import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.demo.page.Row
import io.github.shijianjs.ktjs.demo.page.Col
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.dom.element.inlineStyle
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.vaadin.lumostyles.LumoCustomProperties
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
import io.github.shijianjs.ktjs.vaadin.switch.SwitchEvents
import web.cssom.JustifyContent
import web.cssom.functions.`var`
import web.cssom.Margin
import web.cssom.px
import web.cssom.spaceBetween
import web.dom.clickEvent
import web.events.addHandler
import web.dom.ElementId
import web.html.HtmlTagName
import demo.ui.MUTED_SMALL
import io.github.shijianjs.ktjs.vaadin.button.ButtonVariants

// ---------------------------------------------------------------------------------------------
// Progress bar
// ---------------------------------------------------------------------------------------------

internal class ProgressBarPage : DemoPage() {

    private val frame = PageFrame(ENTRY)

    /** The label and hint of the two labelled examples: external text, so the page owns them. */
    private val barLabel = HtmlTagName.label()
    private val titleLabel = HtmlTagName.label()
    private val slowHint = HtmlTagName.span()

    /** The reset button of the determinate example; the `+10` button needs no copy. */
    private val reset: ButtonElement = VaadinTagName.button()

    init {
        frame.mount(this)

        // --- Basic usage (progressbar/progress-bar-basic.ts) --------------------------------------
        val basic = SectionBlock.NAME { show() }
        progressBarTexts.bind(basic.heading) { textContent = it.basicHeading }
        progressBarTexts.bind(basic.hint) { textContent = it.basicHint }
        val half = VaadinTagName.progressBar { value = 0.5 }
        basic.body.append(ExampleBox.NAME { add(half) })
        body.append(basic.root)

        // --- Determinate (progressbar/progress-bar-determinate.ts) --------------------------------
        val determinate = SectionBlock.NAME { show() }
        progressBarTexts.bind(determinate.heading) { textContent = it.determinateHeading }
        progressBarTexts.bind(determinate.hint) { textContent = it.determinateHint }
        val progress =
            VaadinTagName.progressBar {
                min = 0.0
                max = 100.0
                value = 35.0
            }
        val readout = Readout("value = 35")
        val increase =
            VaadinTagName.button { textContent = "+10" }.addTheme(ButtonVariants.tertiary).apply {
                clickEvent.addHandler {
                    progress.value = (progress.value + 10.0).coerceAtMost(progress.max)
                    readout.set("value = ${progress.value}")
                }
            }
        reset.addTheme(ButtonVariants.tertiary)
        reset.clickEvent.addHandler {
            progress.value = 0.0
            readout.set("value = 0.0")
        }
        determinate.body.append(ExampleBox.NAME { add(Col.NAME { add(progress, Row.NAME { add(increase, reset, readout.root) }) }) })
        body.append(determinate.root)

        // --- Indeterminate (progressbar/progress-bar-indeterminate.ts) ---------------------------
        val indeterminateSection = SectionBlock.NAME { show() }
        progressBarTexts.bind(indeterminateSection.heading) { textContent = it.indeterminateHeading }
        progressBarTexts.bind(indeterminateSection.hint) { textContent = it.indeterminateHint }
        val indeterminateBar = VaadinTagName.progressBar { indeterminate = true }
        val toggle = VaadinTagName.switch { label = "indeterminate" }
        toggle.checked = true
        toggle.listen(SwitchEvents.checkedChanged) { indeterminateBar.indeterminate = toggle.checked }
        indeterminateSection.body.append(ExampleBox.NAME { add(Col.NAME { add(indeterminateBar, toggle) }) })
        body.append(indeterminateSection.root)

        // --- Bounds and initial value (progressbar/progress-bar-custom-range.ts) -----------------
        val range = SectionBlock.NAME { show() }
        progressBarTexts.bind(range.heading) { textContent = it.rangeHeading }
        progressBarTexts.bind(range.hint) { textContent = it.rangeHint }
        range.body.append(
            ExampleBox.NAME { add(VaadinTagName.progressBar {
                    min = 0.0
                    max = 100.0
                    value = 50.0
                }) },
        )
        body.append(range.root)

        // --- Provide a label (progressbar/progress-bar-label.ts) --------------------------------
        val labelSection = SectionBlock.NAME { show() }
        progressBarTexts.bind(labelSection.heading) { textContent = it.labelHeading }
        progressBarTexts.bind(labelSection.hint) { textContent = it.labelHint }
        val labelId = "progress-bar-label"
        progressBarTexts.bind(barLabel) { textContent = it.processing }
        barLabel.id = ElementId(labelId)
        val labelled = VaadinTagName.progressBar { value = 0.5 }
        labelled.setAttribute("aria-labelledby", labelId)
        val labelledHeader = Row.NAME { add(barLabel, HtmlTagName.span { textContent = "50%" }) }
        labelledHeader.inlineStyle.justifyContent = JustifyContent.spaceBetween
        labelledHeader.inlineStyle.marginBottom = `var`(LumoCustomProperties.SPACE_S)
        labelSection.body.append(ExampleBox.NAME { add(Col.NAME { add(labelledHeader, labelled) }) })
        body.append(labelSection.root)

        // --- Estimate completion time (progressbar/progress-bar-completion-time.ts) --------------
        val completion = SectionBlock.NAME { show() }
        progressBarTexts.bind(completion.heading) { textContent = it.completionHeading }
        progressBarTexts.bind(completion.hint) { textContent = it.completionHint }
        val titleId = "progress-bar-title"
        val hintId = "progress-bar-hint"
        progressBarTexts.bind(titleLabel) { textContent = it.generating }
        titleLabel.id = ElementId(titleId)
        val waiting = VaadinTagName.progressBar { indeterminate = true }
        waiting.setAttribute("aria-labelledby", titleId)
        waiting.setAttribute("aria-describedby", hintId)
        waiting.inlineStyle.margin = Margin(`var`(LumoCustomProperties.SPACE_S), 0.px)
        slowHint.className = MUTED_SMALL
        progressBarTexts.bind(slowHint) { textContent = it.slowHint }
        slowHint.id = ElementId(hintId)
        completion.body.append(ExampleBox.NAME { add(Col.NAME { add(titleLabel, waiting, slowHint) }) })
        body.append(completion.root)

        progressBarTexts.bind(this) { showCopy(it) }
    }

    /** Writes the page's copy into the nodes that are not bound one by one. */
    private fun showCopy(copy: ProgressBarTexts) {
        val meta = ENTRY.meta
        setTitle(meta.titleFor(copy.i18nLang))
        setSummary(meta.summaryFor(copy.i18nLang))

        reset.textContent = progressBarTexts.current.reset
    }

    companion object : ProgressBarPageDefaultReference() {
        val ENTRY: CatalogEntry =
            CatalogEntry(
                id = "progress-bar",
                group = Groups.DISPLAY,
                meta =
                    PageMeta(
                        title = bi("Progress Bar", "Progress Bar"),
                        summary = bi("进度条：确定值与不确定状态，min / max 决定比例。", "Progress bar: determinate value and indeterminate state; min / max set the ratio."),
                        docsUrl = "${Catalog.DOCS_BASE}/progress-bar",
                        sourcePath = "pages/display/ProgressBarPage.kt",
                    ),
                kitPage = { ProgressBarPage.NAME() },
            )

        private val english: ProgressBarTexts = ProgressBarTexts(
            i18nLang = Langs.EN,
            basicHeading = "Basic usage",
            basicHint = "The default range is 0–1 and value is the current progress; the bar below sits at 50%.",
            determinateHeading = "Determinate",
            determinateHint = "In determinate mode the bar fills by (value - min) / (max - min); the official example " +
                "only shows a static 0.5, buttons make it interactive here.",
            reset = "Reset",
            indeterminateHeading = "Indeterminate",
            indeterminateHint = "indeterminate takes precedence over min / max / value: the value is ignored and a looping " +
                "animation is shown.",
            rangeHeading = "Bounds and initial value",
            rangeHint = "min / max do not have to be 0–1; 0–100 with value=\"50\" is the same as 0.5 in the default range, " +
                "only easier to read in code.",
            labelHeading = "Provide a label",
            labelHint = "The bar has no visible label: aria-labelledby associates an external label, and the percentage " +
                "sits at the trailing edge.",
            processing = "Processing Financials.xlsx",
            completionHeading = "Estimate completion time",
            completionHint = "Use an indeterminate bar when the time is unknown and aria-describedby to explain roughly how " +
                "long it takes; the hint is visible to everyone as well.",
            generating = "Generating report...",
            slowHint = "Process can take upwards of 10 minutes",
        )
        private val chinese: ProgressBarTexts = ProgressBarTexts(
            i18nLang = Langs.ZH_HANS,
            basicHeading = "基本用法",
            basicHint = "默认范围是 0–1，value 是当前进度；下面的进度条停在 50%。",
            determinateHeading = "确定进度",
            determinateHint = "确定模式下 value 按 (value - min) / (max - min) 的比例填充；官方示例只展示静态的 0.5，" +
                "这里用按钮把它变成可操作的例子。",
            reset = "重置",
            indeterminateHeading = "不确定进度",
            indeterminateHint = "indeterminate 优先于 min / max / value：打开后忽略数值，显示循环动画。",
            rangeHeading = "范围与初始值",
            rangeHint = "min / max 不必是 0–1；0–100 配 value=\"50\" 与默认范围的 0.5 等价，只是数值读起来更直观。",
            labelHeading = "提供标签",
            labelHint = "进度条没有可见标签：用 aria-labelledby 把外部的 label 关联起来，百分比放在行尾。",
            processing = "正在处理 Financials.xlsx",
            completionHeading = "估计完成时间",
            completionHint = "时间未知时用不确定进度，并用 aria-describedby 说明大概要多久；文字提示同时让所有人看到。",
            generating = "正在生成报表…",
            slowHint = "处理可能需要十分钟以上",
        )
        private val progressBarTexts: Translations<ProgressBarTexts> = Translations(
            english,
            chinese,
        )
    }
}
