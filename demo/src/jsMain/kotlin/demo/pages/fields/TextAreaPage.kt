package demo.pages.fields

import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.demo.page.Row
import io.github.shijianjs.ktjs.demo.page.Col
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.demo.marker.dataTestAttr
import io.github.shijianjs.ktjs.vaadin.textarea.TextAreaSlots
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
import demo.ui.PageFrame
import demo.ui.PageMeta
import demo.ui.Readout
import demo.ui.listen
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.icons.registerVaadinIcons
import io.github.shijianjs.ktjs.vaadin.textarea.TextAreaElement
import io.github.shijianjs.ktjs.vaadin.textarea.TextAreaEvents
import web.dom.clickEvent
import web.events.addHandler
import io.github.shijianjs.ktjs.vaadin.textarea.TextAreaVariants

internal class TextAreaPage : DemoPage() {

    private val frame = PageFrame(ENTRY)

    private val messageField = VaadinTagName.textArea()

    private val counter = Readout("")

    private val sentence = VaadinTagName.textArea()

    private val sentenceResult = Readout("")

    private var sentenceCheck: String? = null

    private val requiredArea = VaadinTagName.textArea()

    private val result = Readout("")

    private var manualResult: Boolean? = null

    private var modes: ValueChangeSection? = null

    init {
        frame.mount(this)
        registerVaadinIcons()

        // --- Basic usage (text-area-basic.ts) -------------------------------------------------------
        val basic = SectionBlock.NAME { show() }
        textAreaTexts.bind(basic.heading) { textContent = it.basicHeading }
        textAreaTexts.bind(basic.hint) { textContent = it.basicHint }
        val initialComment = "Great job. This is excellent!"
        textAreaTexts.bind(messageField) { messageField.label = it.comment }
        messageField.value = initialComment
        messageField.maxlength = 200.0
        messageField.helperText = "${initialComment.length}/200"
        messageField.dataTestAttr.value = "text-area-basic"
        messageField.listen(TextAreaEvents.valueChanged) {
            val length = messageField.value.length
            messageField.helperText = "$length/200"
            showCounter()
        }
        basic.body.append(ExampleBox.NAME { add(Col.NAME { add(messageField, counter.root) }) })
        body.append(basic.root)

        // --- Automatic height (text-area-auto-height.ts, text-area-height.ts) -----------------------
        val height = SectionBlock.NAME { show() }
        textAreaTexts.bind(height.heading) { textContent = it.heightHeading }
        textAreaTexts.bind(height.hint) { textContent = it.heightHint }
        fun area(copy: (TextAreaTexts) -> String): TextAreaElement =
            VaadinTagName.textArea().also { node -> textAreaTexts.bind(node) { node.label = copy(it) } }
        val autoHeight = area { it.description }
        autoHeight.value = LOREM_IPSUM
        autoHeight.inlineStyle.width = 100.pct
        val boundedHeight = area { it.descriptionBounded }
        boundedHeight.value = LOREM_IPSUM
        boundedHeight.inlineStyle.width = 100.pct
        boundedHeight.inlineStyle.minHeight = 100.px
        boundedHeight.inlineStyle.maxHeight = 150.px
        val rowsHeight = area { it.threeToFiveRows }
        rowsHeight.minRows = 3.0
        rowsHeight.maxRows = 5.0
        textAreaTexts.bind(rowsHeight) { rowsHeight.value = it.threeLines }
        val singleRow = area { it.singleRow }
        singleRow.minRows = 1.0
        singleRow.maxRows = 1.0
        height.body.append(
            ExampleBox.NAME { add(newCaption { it.growCaption }, autoHeight) },
            ExampleBox.NAME { add(newCaption { it.boundedCaption }, boundedHeight) },
            ExampleBox.NAME { add(newCaption { it.rowsCaption }, Row.NAME { add(rowsHeight, singleRow) }) },
        )
        body.append(height.root)

        // --- Basic features (text-area-basic-features.ts) -------------------------------------------
        val features = SectionBlock.NAME { show() }
        textAreaTexts.bind(features.heading) { textContent = it.featuresHeading }
        textAreaTexts.bind(features.hint) { textContent = it.featuresHint }
        val featureField = VaadinTagName.textArea()
        textAreaTexts.bind(featureField) { featureField.label = it.label }
        textAreaTexts.bind(featureField) { featureField.helperText = it.helperText }
        textAreaTexts.bind(featureField) { featureField.placeholder = it.placeholder }
        featureField.clearButtonVisible = true
        featureField.inlineStyle.width = 100.pct
        val tooltip = VaadinTagName.tooltip().apply { slot = TextAreaSlots.tooltip }
        textAreaTexts.bind(tooltip) { tooltip.text = it.tooltipText }
        featureField.append(
            tooltip,
            VaadinTagName.icon { icon = "vaadin:vaadin-h" }.apply { slot = TextAreaSlots.prefix },
            HtmlTagName.span { textContent = ":)" }.apply { slot = TextAreaSlots.suffix },
        )
        features.body.append(ExampleBox.NAME { add(featureField) })
        body.append(features.root)

        // --- Validation (text-area-validation.ts) ---------------------------------------------------
        val validation = SectionBlock.NAME { show() }
        textAreaTexts.bind(validation.heading) { textContent = it.validationHeading }
        textAreaTexts.bind(validation.hint) { textContent = it.validationHint }
        textAreaTexts.bind(sentence) { sentence.label = it.sentence }
        textAreaTexts.bind(sentence) { sentence.helperText = it.sentenceHelper }
        sentence.required = true
        sentence.minlength = 5.0
        sentence.maxlength = 50.0
        sentence.pattern = SENTENCE_PATTERN
        sentence.allowedCharPattern = "[A-Za-z0-9,.\\-\\s]"
        sentence.inlineStyle.width = 100.pct
        sentence.listen(TextAreaEvents.validated) {
            val validity = validityOf(sentence)
            sentenceCheck =
                when {
                    validity.valueMissing -> "required"
                    validity.tooShort -> "tooShort"
                    validity.tooLong -> "tooLong"
                    hasPatternMismatch(sentence.pattern, sentence.value) -> "pattern"
                    else -> "ok"
                }
            showSentence()
        }
        textAreaTexts.bind(requiredArea) { requiredArea.label = it.requiredNote }
        textAreaTexts.bind(requiredArea) { requiredArea.errorMessage = it.requiredError }
        requiredArea.required = true
        requiredArea.dataTestAttr.value = "text-area-required"
        val validateButton = VaadinTagName.button()
        textAreaTexts.bind(validateButton) { textContent = it.validate }
        validateButton.clickEvent.addHandler {
            manualResult = requiredArea.validate()
            showManual()
        }
        validation.body.append(
            ExampleBox.NAME { add(newCaption { it.constraintsCaption }, Col.NAME { add(sentence, sentenceResult.root) }) },
            ExampleBox.NAME { add(newCaption { it.validateCaption }, Col.NAME { add(requiredArea, Row.NAME { add(validateButton, result.root) }) }) },
        )
        body.append(validation.root)

        // --- Read-only and disabled (text-area-readonly-and-disabled.ts) ----------------------------
        val states = SectionBlock.NAME { show() }
        textAreaTexts.bind(states.heading) { textContent = it.statesHeading }
        textAreaTexts.bind(states.hint) { textContent = it.statesHint }
        val readonlyArea = area { it.readonly }
        textAreaTexts.bind(readonlyArea) { readonlyArea.value = it.value }
        readonlyArea.readonly = true
        states.body.append(ExampleBox.NAME { add(Row.NAME { add(readonlyArea, area { it.disabled }) }) })
        body.append(states.root)

        // --- Character counter (text-area-helper.ts) ------------------------------------------------
        val counterSection = SectionBlock.NAME { show() }
        textAreaTexts.bind(counterSection.heading) { textContent = it.counterHeading }
        textAreaTexts.bind(counterSection.hint) { textContent = it.counterHint }
        val longArea = area { it.description }
        longArea.value = LOREM_IPSUM
        longArea.maxlength = 600.0
        longArea.helperText = "${LOREM_IPSUM.length}/600"
        longArea.inlineStyle.width = 100.pct
        longArea.listen(TextAreaEvents.valueChanged) { longArea.helperText = "${longArea.value.length}/600" }
        counterSection.body.append(ExampleBox.NAME { add(longArea) })
        body.append(counterSection.root)

        // --- Style variants (text-area-styles.ts) ---------------------------------------------------
        val styles = SectionBlock.NAME { show() }
        textAreaTexts.bind(styles.heading) { textContent = it.stylesHeading }
        textAreaTexts.bind(styles.hint) { textContent = it.stylesHint }
        val styledArea = area { it.label }
        textAreaTexts.bind(styledArea) { styledArea.helperText = it.helperText }
        textAreaTexts.bind(styledArea) { styledArea.value = it.value }
        styledArea.addTheme(TextAreaVariants.alignRight, TextAreaVariants.small, TextAreaVariants.helperAbove)
        styledArea.inlineStyle.width = 100.pct
        styles.body.append(ExampleBox.NAME { add(styledArea) })
        body.append(styles.root)

        // --- Value change modes (text-area-value-change-mode.ts, Flow-only example) -----------------
        val modeField = area { it.typeHere }
        modes =
            valueChangeModesSection(modeField, TextAreaEvents.valueChanged, TextAreaEvents.change) { modeField.value }
        body.append(modes!!.root)

        textAreaTexts.bind(this) { showCopy(it) }
    }

    /** A paragraph above an example, used where the caption is copy rather than a CSS snippet. */
    private fun newCaption(copy: (TextAreaTexts) -> String): HTMLElement =
        HtmlTagName.p().apply {
            inlineStyle.margin = Margin(0.px, 0.px, 0.75.rem)
            inlineStyle.fontSize = 0.8125.rem
            inlineStyle.color = `var`(LumoCustomProperties.SECONDARY_TEXT_COLOR)
            textAreaTexts.bind(this) { textContent = copy(it) }
        }

    private fun showCounter() {
        counter.set(textAreaTexts.current.characters(messageField.value.length, 200))
    }

    private fun showSentence() {
        val copy = textAreaTexts.current
        val message =
            when (sentenceCheck) {
                "required" -> copy.required
                "tooShort" -> copy.tooShort(sentence.minlength.toInt())
                "tooLong" -> copy.tooLong(sentence.maxlength.toInt())
                "pattern" -> copy.pattern
                else -> ""
            }
        sentence.errorMessage = message
        sentenceResult.set(
            copy.checkPrefix,
            if (sentenceCheck == null) copy.notValidated else if (message.isEmpty()) copy.passed else copy.failed,
        )
    }

    private fun showManual() {
        val copy = textAreaTexts.current
        val result = manualResult
        this.result.set(
            if (result == null) copy.notValidated
            else copy.resultPrefix + (if (result) copy.valid else copy.invalid),
        )
    }

    /** Writes the page's copy into the nodes that are not bound one by one. */
    private fun showCopy(copy: TextAreaTexts) {
        val meta = ENTRY.meta
        setTitle(meta.titleFor(copy.i18nLang))
        setSummary(meta.summaryFor(copy.i18nLang))

        showCounter()
        showSentence()
        showManual()
        modes?.show(copy.i18nLang)
    }

    companion object : TextAreaPageDefaultReference() {
        val ENTRY: CatalogEntry =
            CatalogEntry(
                id = "text-area",
                group = Groups.FIELDS,
                meta =
                    PageMeta(
                        title = bi("Text Area", "Text Area"),
                        summary =
                            bi(
                                "多行文本输入：行数范围、字数上限与约束校验。",
                                "Multi-line text input: row range, character limit and constraint validation.",
                            ),
                        docsUrl = "${Catalog.DOCS_BASE}/text-area",
                        sourcePath = "pages/fields/TextAreaPage.kt",
                    ),
                kitPage = { TextAreaPage.NAME() },
            )

        private val english: TextAreaTexts =
            TextAreaTexts(
                i18nLang = Langs.EN,
                basicHeading = "Basic usage",
                basicHint = "A text area starts at two rows and grows with its content; maxlength caps the " +
                    "number of characters and the helper text shows the current length against that cap.",
                comment = "Comment",
                characters = { length, cap -> "Characters: $length / $cap" },
                heightHeading = "Automatic height adjustment",
                heightHint = "Without a fixed height the text area grows with its content and defaults to a " +
                    "two-row minimum; min-height / max-height or minRows / maxRows bound how far it may grow.",
                description = "Description",
                descriptionBounded = "Description (100 - 150 px)",
                threeToFiveRows = "3 to 5 rows",
                threeLines = "First line\nSecond line\nThird line",
                singleRow = "Multi-line input at a single row",
                growCaption = "Growing automatically",
                boundedCaption = "Bounded height",
                rowsCaption = "Bounded row count",
                featuresHeading = "Basic features",
                featuresHint = "Besides the multi-line input, Text Area shares the label, helper text, " +
                    "placeholder, tooltip and prefix / suffix slots with Text Field.",
                label = "Label",
                helperText = "Helper text",
                placeholder = "Placeholder",
                tooltipText = "Tooltip text",
                validationHeading = "Validation",
                validationHint = "required, minlength / maxlength, pattern and allowedCharPattern combine. A " +
                    "textarea has no native pattern support, so the component checks it with a regular expression; " +
                    "the example applies the same rule when mapping the validated event to an error message.",
                sentence = "Sentence",
                sentenceHelper = "Must be one complete sentence ending in a period, between 5 and 50 " +
                    "characters long",
                notValidated = "Not validated yet",
                required = "Field is required",
                tooShort = { "Minimum length is $it characters" },
                tooLong = { "Maximum length is $it characters" },
                pattern = "Must be one complete sentence ending in a period",
                checkPrefix = "checked · ",
                passed = "valid",
                failed = "invalid",
                constraintsCaption = "Constraints and error messages",
                requiredNote = "Required note",
                requiredError = "This field is required",
                validate = "Validate",
                validateCaption = "Manual validation (validate())",
                resultPrefix = "Result: ",
                valid = "Valid",
                invalid = "Failed",
                statesHeading = "Read-only and disabled",
                statesHint = "readonly allows focus, selection and copying but no edits; disabled removes " +
                    "interaction entirely.",
                readonly = "Read-only",
                disabled = "Disabled",
                value = "Value",
                counterHeading = "Character counter",
                counterHint = "Longer free-form inputs are often capped with maxlength, and the helper text " +
                    "shows the current length against that cap.",
                stylesHeading = "Style variants",
                stylesHint = "The same align-right, small and helper-above-field variants apply; a text area " +
                    "usually fills the width of its container.",
                typeHere = "Type here",
            )
        private val chinese: TextAreaTexts =
            TextAreaTexts(
                i18nLang = Langs.ZH_HANS,
                basicHeading = "基本用法",
                basicHint = "多行输入默认两行高，并随内容自动增长；maxlength 限制字符数，辅助文本实时显示已输入" +
                    "的长度与上限。",
                comment = "评论",
                characters = { length, cap -> "字数：$length / $cap" },
                heightHeading = "高度自动调整",
                heightHint = "没有固定高度时，Text Area 随内容增长，默认最小高度是两行；也可以用 min-height / " +
                    "max-height 或 minRows / maxRows 约束增长范围。",
                description = "描述",
                descriptionBounded = "描述（100 - 150 px）",
                threeToFiveRows = "3 到 5 行",
                threeLines = "第一行\n第二行\n第三行",
                singleRow = "单行高度的多行输入",
                growCaption = "自动增长",
                boundedCaption = "限制高度",
                rowsCaption = "限制行数",
                featuresHeading = "基本特性",
                featuresHint = "除多行输入外，Text Area 与 Text Field 共享标签、辅助文本、占位符、提示与前后缀插槽。",
                label = "标签",
                helperText = "辅助文本",
                placeholder = "占位符",
                tooltipText = "提示文本",
                validationHeading = "校验",
                validationHint = "required、minlength / maxlength、pattern 与 allowedCharPattern 组合使用。" +
                    "textarea 不支持原生 pattern，组件的 checkValidity() 用正则自行检查，示例在 validated 事件里" +
                    "按同样的规则给出错误文案。",
                sentence = "句子",
                sentenceHelper = "必须是以句号结尾的完整句子，长度 5 到 50 个字符",
                notValidated = "尚未校验",
                required = "这一项必填",
                tooShort = { "最短 $it 个字符" },
                tooLong = { "最长 $it 个字符" },
                pattern = "必须是以句号结尾的完整句子",
                checkPrefix = "校验：",
                passed = "通过",
                failed = "未通过",
                constraintsCaption = "约束与错误文案",
                requiredNote = "必填说明",
                requiredError = "这一项不能为空",
                validate = "校验",
                validateCaption = "手动校验（validate）",
                resultPrefix = "校验结果：",
                valid = "通过",
                invalid = "失败",
                statesHeading = "只读与禁用",
                statesHint = "readonly 可以聚焦、选择和复制但不能修改；disabled 完全移除交互。",
                readonly = "只读",
                disabled = "禁用",
                value = "值",
                counterHeading = "字数统计",
                counterHint = "较长的自由文本常用 maxlength 限制上限，并借助辅助文本显示当前长度与上限。",
                stylesHeading = "样式变体",
                stylesHint = "theme 属性同样接受 align-right、small 与 helper-above-field；多行输入通常占满" +
                    "容器宽度。",
                typeHere = "输入内容",
            )
        /** Sentence pattern of `text-area-validation.ts`: one sentence, capitalised, ending with a period. */
        private const val SENTENCE_PATTERN = "^[A-Z]([A-Za-z0-9,-\\s])*\\.$"
        /** The `templates.json` lorem ipsum used by the text-area height and character-counter examples. */
        private const val LOREM_IPSUM =
            "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Donec vel semper libero. Vestibulum ante " +
                "ipsum primis in faucibus orci luctus et ultrices posuere cubilia curae.\n\n" +
                "Proin volutpat, sapien ut facilisis ultricies, eros purus blandit velit, at ultrices mi libero " +
                "quis ante. Curabitur scelerisque metus et libero convallis consequat. Pellentesque feugiat " +
                "pulvinar nisl sed pellentesque."
        /**
         * `TextArea` has no native `pattern` support; upstream checks it with a regular expression, and the
         * error mapping of the docs example does the same. Compile errors count as a match like upstream.
         */
        private fun hasPatternMismatch(pattern: String, value: String): Boolean {
            if (pattern.isEmpty() || value.isEmpty()) return false
            return runCatching { !Regex(pattern).matches(value) }.getOrDefault(false)
        }
        private val textAreaTexts: Translations<TextAreaTexts> = Translations(
            english,
            chinese,
        )
    }
}
