package demo.pages.fields

import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.demo.page.Row
import io.github.shijianjs.ktjs.demo.page.Col
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.demo.marker.dataTestAttr
import io.github.shijianjs.ktjs.vaadin.textfield.TextFieldSlots
import web.cssom.Margin
import web.cssom.functions.`var`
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
import demo.ui.RecordedLog
import demo.ui.listen
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.icons.registerVaadinIcons
import io.github.shijianjs.ktjs.vaadin.switch.SwitchEvents
import io.github.shijianjs.ktjs.vaadin.textfield.TextFieldElement
import io.github.shijianjs.ktjs.vaadin.textfield.TextFieldEvents
import web.dom.clickEvent
import web.events.addHandler
import io.github.shijianjs.ktjs.vaadin.button.ButtonVariants
import io.github.shijianjs.ktjs.vaadin.textfield.TextFieldVariants

internal class TextFieldPage : DemoPage() {

    private val frame = PageFrame(ENTRY)

    private val readout = Readout("")

    private val log = RecordedLog<String>(6)

    private val nameField = VaadinTagName.textField()

    private val phone = VaadinTagName.textField()

    private val phoneResult = Readout("")

    private var phoneKind: String? = null

    private val codeField = VaadinTagName.textField()

    private val result = Readout("")

    private var manualStatus: String? = null

    private var modes: ValueChangeSection? = null

    init {
        frame.mount(this)
        registerVaadinIcons()

        fun field(copy: (TextFieldTexts) -> String): TextFieldElement =
            VaadinTagName.textField().also { node -> textFieldTexts.bind(node) { node.label = copy(it) } }

        fun caption(copy: (TextFieldTexts) -> String): HTMLElement =
            HtmlTagName.p().apply {
                inlineStyle.margin = Margin(0.px, 0.px, 0.75.rem)
                inlineStyle.fontSize = 0.8125.rem
                inlineStyle.color = `var`(LumoCustomProperties.SECONDARY_TEXT_COLOR)
                textFieldTexts.bind(this) { textContent = copy(it) }
            }

        // --- Basic usage (text-field-basic.ts) ------------------------------------------------------
        val basic = SectionBlock.NAME { show() }
        textFieldTexts.bind(basic.heading) { textContent = it.basicHeading }
        textFieldTexts.bind(basic.hint) { textContent = it.basicHint }
        val address = field { it.streetAddress }
        address.value = "Ruukinkatu 2"
        address.clearButtonVisible = true
        address.append(VaadinTagName.icon { icon = "vaadin:map-map-marker" }.apply { slot = TextFieldSlots.prefix })
        textFieldTexts.bind(nameField) { nameField.label = it.name }
        textFieldTexts.bind(nameField) { nameField.placeholder = it.namePlaceholder }
        textFieldTexts.bind(nameField) { nameField.helperText = it.nameHelper }
        nameField.dataTestAttr.value = "text-field-basic"
        nameField.listen(TextFieldEvents.input) { showValue() }
        nameField.listen(TextFieldEvents.change) {
            log.add("change:${nameField.value}") { token ->
                val value = token.substringAfter(':')
                textFieldTexts.current.changeLine(value)
            }
        }
        nameField.listen(TextFieldEvents.valueChanged) {
            log.add("value:${nameField.value}") { token ->
                val value = token.substringAfter(':')
                textFieldTexts.current.valueChangedLine(value)
            }
        }
        basic.body.append(
            ExampleBox.NAME { add(caption { it.addressCaption }, address) },
            ExampleBox.NAME { add(caption { it.readoutCaption }, Col.NAME { add(nameField, readout.root) }) },
            ExampleBox.NAME { add(caption { it.logCaption }, log.root) },
        )
        body.append(basic.root)

        // --- Basic features (text-field-basic-features.ts) ------------------------------------------
        val features = SectionBlock.NAME { show() }
        textFieldTexts.bind(features.heading) { textContent = it.featuresHeading }
        textFieldTexts.bind(features.hint) { textContent = it.featuresHint }
        val featureField = VaadinTagName.textField()
        textFieldTexts.bind(featureField) { featureField.label = it.label }
        textFieldTexts.bind(featureField) { featureField.helperText = it.helperText }
        textFieldTexts.bind(featureField) { featureField.placeholder = it.placeholder }
        featureField.clearButtonVisible = true
        val featureTooltip = VaadinTagName.tooltip().apply { slot = TextFieldSlots.tooltip }
        textFieldTexts.bind(featureTooltip) { featureTooltip.text = it.tooltipText }
        featureField.append(
            featureTooltip,
            VaadinTagName.icon { icon = "vaadin:vaadin-h" }.apply { slot = TextFieldSlots.prefix },
            HtmlTagName.span { textContent = ":)" }.apply { slot = TextFieldSlots.suffix },
        )
        features.body.append(ExampleBox.NAME { add(featureField) })
        body.append(features.root)

        // --- Validation (text-field-validation.ts) --------------------------------------------------
        val validation = SectionBlock.NAME { show() }
        textFieldTexts.bind(validation.heading) { textContent = it.validationHeading }
        textFieldTexts.bind(validation.hint) { textContent = it.validationHint }
        textFieldTexts.bind(phone) { phone.label = it.phone }
        textFieldTexts.bind(phone) { phone.helperText = it.phoneHelper }
        phone.required = true
        phone.minlength = 5.0
        phone.maxlength = 18.0
        phone.pattern = PHONE_PATTERN
        phone.allowedCharPattern = "[0-9()+-]"
        phone.listen(TextFieldEvents.validated) {
            val validity = validityOf(phone)
            phoneKind =
                when {
                    validity.valueMissing -> "required"
                    validity.tooShort -> "tooShort"
                    validity.tooLong -> "tooLong"
                    validity.patternMismatch -> "pattern"
                    else -> "ok"
                }
            showPhone()
        }
        textFieldTexts.bind(codeField) { codeField.label = it.code }
        textFieldTexts.bind(codeField) { codeField.helperText = it.codeHelper }
        codeField.required = true
        codeField.pattern = "[a-z]{3,6}"
        textFieldTexts.bind(codeField) { codeField.errorMessage = it.codeError }
        codeField.dataTestAttr.value = "text-field-validated"
        val validateButton = VaadinTagName.button()
        textFieldTexts.bind(validateButton) { textContent = it.validate }
        validateButton.clickEvent.addHandler {
            manualStatus = if (codeField.validate()) "valid" else "invalid"
            showManual()
        }
        val resetButton = VaadinTagName.button().addTheme(ButtonVariants.tertiary)
        textFieldTexts.bind(resetButton) { textContent = it.reset }
        resetButton.clickEvent.addHandler {
            codeField.clear()
            codeField.invalid = false
            manualStatus = "reset"
            showManual()
        }
        validation.body.append(
            ExampleBox.NAME { add(caption { it.constraintsCaption }, Col.NAME { add(phone, phoneResult.root) }) },
            ExampleBox.NAME { add(caption { it.manualCaption }, Col.NAME { add(codeField, Row.NAME { add(validateButton, resetButton) }, result.root) }) },
        )
        body.append(validation.root)

        // --- Read-only and disabled (text-field-readonly-and-disabled.ts) ---------------------------
        val states = SectionBlock.NAME { show() }
        textFieldTexts.bind(states.heading) { textContent = it.statesHeading }
        textFieldTexts.bind(states.hint) { textContent = it.statesHint }
        val readonlyField = field { it.readonly }
        textFieldTexts.bind(readonlyField) { readonlyField.value = it.value }
        readonlyField.readonly = true
        states.body.append(ExampleBox.NAME { add(Row.NAME { add(readonlyField, field { it.disabled }) }) })
        body.append(states.root)

        // --- Autoselect -----------------------------------------------------------------------------
        val autoselectSection = SectionBlock.NAME { show() }
        textFieldTexts.bind(autoselectSection.heading) { textContent = it.autoselectHeading }
        textFieldTexts.bind(autoselectSection.hint) { textContent = it.autoselectHint }
        val autoselectField = field { it.value }
        autoselectField.value = "Ruukinkatu 2"
        autoselectField.autoselect = true
        val autoselectSwitch = VaadinTagName.switch { checked = true }
        textFieldTexts.bind(autoselectSwitch) { autoselectSwitch.label = it.autoselect }
        autoselectSwitch.listen(SwitchEvents.checkedChanged) {
            autoselectField.autoselect = autoselectSwitch.checked
        }
        autoselectSection.body.append(ExampleBox.NAME { add(Col.NAME { add(autoselectSwitch, autoselectField) }) })
        body.append(autoselectSection.root)

        // --- Input mode -----------------------------------------------------------------------------
        val inputMode = SectionBlock.NAME { show() }
        textFieldTexts.bind(inputMode.heading) { textContent = it.inputModeHeading }
        textFieldTexts.bind(inputMode.hint) { textContent = it.inputModeHint }
        inputMode.body.append(
            ExampleBox.NAME { add(Row.NAME { add(VaadinTagName.textField {
                        inputModeProperty = "url"
                        helperText = "inputmode=\"url\""
                    }.also { node -> textFieldTexts.bind(node) { node.label = it.url } }, VaadinTagName.textField {
                        inputModeProperty = "email"
                        helperText = "inputmode=\"email\""
                    }.also { node -> textFieldTexts.bind(node) { node.label = it.email } }, VaadinTagName.textField {
                        inputModeProperty = "search"
                        helperText = "inputmode=\"search\""
                    }.also { node -> textFieldTexts.bind(node) { node.label = it.search } }) }) },
        )
        body.append(inputMode.root)

        // --- Style variants (text-field-styles.ts) --------------------------------------------------
        val styles = SectionBlock.NAME { show() }
        textFieldTexts.bind(styles.heading) { textContent = it.stylesHeading }
        textFieldTexts.bind(styles.hint) { textContent = it.stylesHint }
        val styledField = field { it.label }
        textFieldTexts.bind(styledField) { styledField.helperText = it.helperText }
        textFieldTexts.bind(styledField) { styledField.value = it.value }
        styledField.addTheme(TextFieldVariants.alignRight, TextFieldVariants.small, TextFieldVariants.helperAbove)
        styles.body.append(
            ExampleBox.NAME { add(caption { it.stylesCaption }, styledField) },
            ExampleBox.NAME { add(caption { it.alignmentCaption }, Row.NAME { add(VaadinTagName.textField { label = "align-left"; value = "1234" }.addTheme(TextFieldVariants.alignLeft), VaadinTagName.textField { label = "align-center"; value = "1234" }.addTheme(TextFieldVariants.alignCenter), VaadinTagName.textField { label = "align-right"; value = "1234" }.addTheme(TextFieldVariants.alignRight)) }) },
        )
        body.append(styles.root)

        // --- Value change modes (text-field-value-change-mode.ts, Flow-only example) ----------------
        val modeField = field { it.typeHere }
        textFieldTexts.bind(modeField) { modeField.placeholder = it.typeHerePlaceholder }
        modes =
            valueChangeModesSection(modeField, TextFieldEvents.valueChanged, TextFieldEvents.change) { modeField.value }
        body.append(modes!!.root)

        textFieldTexts.bind(this) { showCopy(it) }
    }

    private fun showValue() {
        readout.set(textFieldTexts.current.valuePrefix, nameField.value.ifEmpty { textFieldTexts.current.empty })
    }

    private fun showPhone() {
        val copy = textFieldTexts.current
        val message =
            when (phoneKind) {
                "required" -> copy.required
                "tooShort" -> copy.tooShort(phone.minlength.toInt())
                "tooLong" -> copy.tooLong(phone.maxlength.toInt())
                "pattern" -> copy.phonePattern
                else -> ""
            }
        phone.errorMessage = message
        phoneResult.set(
            copy.checkPrefix,
            if (phoneKind == null) copy.notValidated else if (message.isEmpty()) copy.passed else copy.failed,
        )
    }

    private fun showManual() {
        val copy = textFieldTexts.current
        when (manualStatus) {
            null -> result.set(copy.notValidated)
            "valid" -> result.set(copy.resultPrefix, copy.valid)
            "reset" -> result.set(copy.resetPrefix, copy.empty)
            else -> result.set(copy.resultPrefix, copy.invalidWith(codeField.invalid))
        }
    }

    /** Writes the page's copy into the nodes that are not bound one by one. */
    private fun showCopy(copy: TextFieldTexts) {
        val meta = ENTRY.meta
        setTitle(meta.titleFor(copy.i18nLang))
        setSummary(meta.summaryFor(copy.i18nLang))

        showValue()
        showPhone()
        showManual()
        modes?.show(copy.i18nLang)
    }

    companion object : TextFieldPageDefaultReference() {
        val ENTRY: CatalogEntry =
            CatalogEntry(
                id = "text-field",
                group = Groups.FIELDS,
                meta =
                    PageMeta(
                        title = bi("Text Field", "Text Field"),
                        summary =
                            bi(
                                "单行文本输入：标签、占位符、前缀/后缀插槽、清空按钮、只读、禁用与校验。",
                                "Single-line text input: label, placeholder, prefix/suffix slots, clear button, " +
                                    "read-only, disabled and validation.",
                            ),
                        docsUrl = "${Catalog.DOCS_BASE}/text-field",
                        sourcePath = "pages/fields/TextFieldPage.kt",
                    ),
                kitPage = { TextFieldPage.NAME() },
            )

        private val english: TextFieldTexts =
            TextFieldTexts(
                i18nLang = Langs.EN,
                basicHeading = "Basic usage",
                basicHint = "A text field supports a label, prefix / suffix slots and a built-in clear button; " +
                    "input fires after every keystroke and change on commit (Enter or blur).",
                streetAddress = "Street address",
                addressCaption = "Street address: prefix icon and clear button",
                valuePrefix = "Value: ",
                empty = "(empty)",
                readoutCaption = "Read-out",
                logCaption = "Event log",
                name = "Name",
                namePlaceholder = "e.g. Ada Lovelace",
                nameHelper = "Shown below the input",
                changeLine = { "change · $it" },
                valueChangedLine = { "value-changed · $it" },
                featuresHeading = "Basic features",
                featuresHint = "The label names the field, the helper text adds guidance and the placeholder " +
                    "shows an example; the tooltip slot explains the field, and the prefix / suffix slots hold " +
                    "icons or units.",
                label = "Label",
                helperText = "Helper text",
                placeholder = "Placeholder",
                tooltipText = "Tooltip text",
                validationHeading = "Validation",
                validationHint = "required, minlength / maxlength, pattern and allowedCharPattern constrain the " +
                    "input together. The example reads the native validity in the validated event and maps each " +
                    "failure to its own error message.",
                phone = "Phone number",
                phoneHelper = "Format: +(123)456-7890",
                notValidated = "Not validated yet",
                required = "Field is required",
                tooShort = { "Minimum length is $it characters" },
                tooLong = { "Maximum length is $it characters" },
                phonePattern = "Invalid phone number format",
                checkPrefix = "validated · valid = ",
                passed = "true",
                failed = "false",
                constraintsCaption = "Constraints and error messages",
                code = "Invitation code",
                codeHelper = "3-6 lowercase letters",
                codeError = "Enter 3-6 lowercase letters",
                validate = "Validate",
                valid = "Valid",
                invalidWith = { "Failed (invalid=$it)" },
                reset = "Reset",
                resetPrefix = "Reset, value: ",
                manualCaption = "Manual validation (validate())",
                resultPrefix = "Result: ",
                statesHeading = "Read-only and disabled",
                statesHint = "readonly allows focus, selection and copying but no edits; disabled removes " +
                    "interaction entirely.",
                readonly = "Read-only",
                disabled = "Disabled",
                value = "Value",
                autoselectHeading = "Autoselect",
                autoselectHint = "With autoselect enabled, focusing the field with either the pointer or the " +
                    "keyboard selects the whole value so it can be replaced; with it off, a click places the caret " +
                    "where you clicked.",
                autoselect = "autoselect",
                inputModeHeading = "Input mode",
                inputModeHint = "inputmode hints the browser which virtual keyboard to show on mobile devices; " +
                    "desktop browsers show no visible difference.",
                url = "URL",
                email = "Email",
                search = "Search",
                stylesHeading = "Style variants",
                stylesHint = "The theme property takes space-separated variants: align-right right-aligns the " +
                    "text (useful for numbers in vertical groups), small renders a compact field and " +
                    "helper-above-field moves the helper text above the field.",
                stylesCaption = "align-right + small + helper-above-field",
                alignmentCaption = "Text alignment",
                typeHere = "Type here",
                typeHerePlaceholder = "Type to watch the sync result",
            )
        private val chinese: TextFieldTexts =
            TextFieldTexts(
                i18nLang = Langs.ZH_HANS,
                basicHeading = "基本用法",
                basicHint = "文本输入支持标签、前缀 / 后缀插槽和内置清空按钮；input 在每次按键后触发，change 在" +
                    "提交（回车或失焦）后触发。",
                streetAddress = "街道地址",
                addressCaption = "街道地址：前缀图标与清空按钮",
                valuePrefix = "当前值：",
                empty = "（空）",
                readoutCaption = "读值",
                logCaption = "事件流",
                name = "姓名",
                namePlaceholder = "例如 Ada Lovelace",
                nameHelper = "显示在输入框下方",
                changeLine = { "change · $it" },
                valueChangedLine = { "value-changed · $it" },
                featuresHeading = "基本特性",
                featuresHint = "标签说明字段用途，辅助文本补充说明，占位符给出输入示例；tooltip 插槽在悬停与" +
                    "键盘聚焦时显示提示，前后缀插槽放置图标或单位。",
                label = "标签",
                helperText = "辅助文本",
                placeholder = "占位符",
                tooltipText = "提示文本",
                validationHeading = "校验",
                validationHint = "required、minlength / maxlength、pattern 与 allowedCharPattern 一起约束输入。" +
                    "示例在 validated 事件里读取原生 validity，为每种失败给出对应的错误文案。",
                phone = "电话号码",
                phoneHelper = "格式：+(123)456-7890",
                notValidated = "尚未校验",
                required = "这一项必填",
                tooShort = { "最短 $it 个字符" },
                tooLong = { "最长 $it 个字符" },
                phonePattern = "电话号码格式不正确",
                checkPrefix = "校验：",
                passed = "通过",
                failed = "未通过",
                constraintsCaption = "约束与错误文案",
                code = "邀请码",
                codeHelper = "3-6 位小写字母",
                codeError = "请输入 3-6 位小写字母",
                validate = "校验",
                valid = "通过",
                invalidWith = { "失败（invalid=$it）" },
                reset = "重置",
                resetPrefix = "已重置，值：",
                manualCaption = "手动校验（validate）",
                resultPrefix = "校验结果：",
                statesHeading = "只读与禁用",
                statesHint = "readonly 可以聚焦、选择和复制但不能修改；disabled 完全移除交互。",
                readonly = "只读",
                disabled = "禁用",
                value = "值",
                autoselectHeading = "自动全选",
                autoselectHint = "autoselect 打开时，用鼠标或键盘聚焦都会选中全部内容，便于直接替换；关闭时" +
                    "鼠标点击会把光标放在点击处。",
                autoselect = "autoselect",
                inputModeHeading = "输入模式",
                inputModeHint = "inputmode 是给移动端浏览器的提示，决定聚焦时弹出哪种虚拟键盘；桌面浏览器没有" +
                    "可见效果。",
                url = "网址",
                email = "邮箱",
                search = "搜索",
                stylesHeading = "样式变体",
                stylesHint = "theme 属性接受空格分隔的变体：align-right 右对齐文本（适合纵向排列的数值），" +
                    "small 更紧凑，helper-above-field 把辅助文本放在字段上方。",
                stylesCaption = "align-right + small + helper-above-field",
                alignmentCaption = "文本对齐",
                typeHere = "输入内容",
                typeHerePlaceholder = "边输入边观察同步结果",
            )
        /** Phone pattern of `text-field-validation.ts` (documents grouped digits with optional separators). */
        private const val PHONE_PATTERN = "^[+]?\\(?[0-9]{3}\\)?-?[0-9]{3}-?[0-9]{4,6}$"
        private val textFieldTexts: Translations<TextFieldTexts> = Translations(
            english,
            chinese,
        )
    }
}
