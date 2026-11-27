package demo.pages.fields

import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.demo.page.Row
import io.github.shijianjs.ktjs.demo.page.Col
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.demo.marker.dataTestAttr
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.vaadin.textfield.TextFieldSlots
import io.github.shijianjs.ktjs.vaadin.themablemixin.addTheme
import demo.CatalogEntry
import demo.Catalog
import demo.Groups
import demo.bi
import demo.ui.PageFrame
import demo.ui.PageMeta
import demo.ui.Readout
import demo.ui.listen
import io.github.shijianjs.ktjs.vaadin.emailfield.EmailFieldElement
import io.github.shijianjs.ktjs.vaadin.emailfield.EmailFieldEvents
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.icons.registerVaadinIcons
import web.html.HTMLParagraphElement
import io.github.shijianjs.ktjs.vaadin.textfield.TextFieldVariants

internal class EmailFieldPage : DemoPage() {

    private val frame = PageFrame(ENTRY)

    /** The field whose value the validity readout follows, so a switch can rewrite that line. */
    private val emailField: EmailFieldElement = VaadinTagName.emailField()

    private val validityReadout = Readout("")

    /** The validation example: the error message and the verdict the last validated event left. */
    private val restricted: EmailFieldElement = VaadinTagName.emailField()

    private val restrictedResult = Readout("")

    private var restrictedMessage: ((EmailFieldTexts) -> String)? = null

    private var restrictedPassed: Boolean? = null

    private var modes: ValueChangeSection? = null

    init {
        frame.mount(this)
        registerVaadinIcons()

        // --- Basic usage (email-field-basic.ts) -----------------------------------------------------
        val basic = SectionBlock.NAME { show() }
        emailFieldTexts.bind(basic.heading) { textContent = it.basicHeading }
        emailFieldTexts.bind(basic.hint) { textContent = it.basicHint }
        val validEmail =
            VaadinTagName.emailField {
                name = "email"
                value = "julia.scheider@email.com"
                clearButtonVisible = true
            }
        emailFieldTexts.bind(validEmail) { validEmail.label = it.emailAddress }
        emailFieldTexts.bind(validEmail) { validEmail.errorMessage = it.invalidMessage }
        val invalidEmail =
            VaadinTagName.emailField {
                name = "email"
                value = "This is not an email"
                clearButtonVisible = true
                invalid = true
            }
        emailFieldTexts.bind(invalidEmail) { invalidEmail.label = it.emailAddress }
        emailFieldTexts.bind(invalidEmail) { invalidEmail.errorMessage = it.invalidMessage }
        emailField.placeholder = "ada@example.com"
        emailField.required = true
        emailField.clearButtonVisible = true
        emailFieldTexts.bind(emailField) { emailField.label = it.emailAddress }
        emailFieldTexts.bind(emailField) { emailField.helperText = it.helper }
        emailFieldTexts.bind(emailField) { emailField.errorMessage = it.invalidMessage }
        emailField.dataTestAttr.value = "email-field"
        emailField.append(VaadinTagName.icon { icon = "lumo:user" }.apply { slot = TextFieldSlots.prefix })
        fun syncValidity() {
            showValidity()
        }
        emailField.listen(EmailFieldEvents.input) { syncValidity() }
        emailField.listen(EmailFieldEvents.change) { syncValidity() }
        val validInvalidCard = ExampleBox.NAME { add(Row.NAME { add(validEmail, invalidEmail) }) }
        emailFieldTexts.bind(validInvalidCard) { setCaption(it.validInvalidCaption) }
        val validityCard = ExampleBox.NAME { add(Col.NAME { add(emailField, validityReadout.root) }) }
        emailFieldTexts.bind(validityCard) { setCaption(it.validityCaption) }
        basic.body.append(validInvalidCard, validityCard)
        body.append(basic.root)

        // --- Basic features (email-field-basic-features.ts) -----------------------------------------
        val features = SectionBlock.NAME { show() }
        emailFieldTexts.bind(features.heading) { textContent = it.featuresHeading }
        emailFieldTexts.bind(features.hint) { textContent = it.featuresHint }
        val featureField = VaadinTagName.emailField { clearButtonVisible = true }
        emailFieldTexts.bind(featureField) { featureField.label = it.label }
        emailFieldTexts.bind(featureField) { featureField.helperText = it.helperText }
        emailFieldTexts.bind(featureField) { featureField.placeholder = it.placeholder }
        val featureTooltip = VaadinTagName.tooltip().apply { slot = TextFieldSlots.tooltip }
        emailFieldTexts.bind(featureTooltip) { featureTooltip.text = it.tooltipText }
        featureField.append(
            featureTooltip,
            VaadinTagName.icon { icon = "vaadin:envelope" }.apply { slot = TextFieldSlots.prefix },
        )
        features.body.append(ExampleBox.NAME { add(featureField) })
        body.append(features.root)

        // --- Validation (email-field-validation.ts) -------------------------------------------------
        val validation = SectionBlock.NAME { show() }
        emailFieldTexts.bind(validation.heading) { textContent = it.validationHeading }
        emailFieldTexts.bind(validation.hint) { textContent = it.validationHint }
        restricted.required = true
        restricted.pattern = EMAIL_EXAMPLE_PATTERN
        emailFieldTexts.bind(restricted) { restricted.label = it.emailAddress }
        emailFieldTexts.bind(restricted) { restricted.helperText = it.onlyExample }
        restricted.listen(EmailFieldEvents.validated) {
            val validity = validityOf(restricted)
            val message: ((EmailFieldTexts) -> String)? =
                when {
                    validity.valueMissing -> { copy -> copy.requiredMessage }
                    validity.patternMismatch -> { copy -> copy.patternMessage }
                    else -> null
                }
            restrictedMessage = message
            restrictedPassed = message == null
            showRestricted()
        }
        validation.body.append(ExampleBox.NAME { add(Col.NAME { add(restricted, restrictedResult.root) }) })
        body.append(validation.root)

        // --- Read-only and disabled (email-field-readonly-and-disabled.ts) --------------------------
        val states = SectionBlock.NAME { show() }
        emailFieldTexts.bind(states.heading) { textContent = it.statesHeading }
        emailFieldTexts.bind(states.hint) { textContent = it.statesHint }
        val readonlyField = VaadinTagName.emailField {
            value = "example@example.com"
            readonly = true
        }
        emailFieldTexts.bind(readonlyField) { readonlyField.label = it.readonly }
        val disabledField = VaadinTagName.emailField()
        emailFieldTexts.bind(disabledField) { disabledField.label = it.disabled }
        states.body.append(ExampleBox.NAME { add(Row.NAME { add(readonlyField, disabledField) }) })
        body.append(states.root)

        // --- Style variants (email-field-styles.ts) -------------------------------------------------
        val styles = SectionBlock.NAME { show() }
        emailFieldTexts.bind(styles.heading) { textContent = it.stylesHeading }
        emailFieldTexts.bind(styles.hint) { textContent = it.stylesHint }
        val styledField =
            VaadinTagName.emailField { value = "foo@bar.com" }.addTheme(TextFieldVariants.alignRight, TextFieldVariants.small, TextFieldVariants.helperAbove)
        emailFieldTexts.bind(styledField) { styledField.label = it.label }
        emailFieldTexts.bind(styledField) { styledField.helperText = it.helperText }
        styles.body.append(ExampleBox.NAME { add(styledField) })
        body.append(styles.root)

        // --- Value change modes (email-field-value-change-mode.ts, Flow-only example) ---------------
        val modeField = VaadinTagName.emailField { placeholder = "ada@example.com" }
        emailFieldTexts.bind(modeField) { modeField.label = it.emailAddress }
        val section = valueChangeModesSection(modeField, EmailFieldEvents.valueChanged, EmailFieldEvents.change) {
            modeField.value
        }
        modes = section
        body.append(section.root)

        emailFieldTexts.bind(this) { showCopy(it) }
    }

    /** Writes the page's copy into the nodes that are not bound one by one. */
    private fun showCopy(copy: EmailFieldTexts) {
        val meta = ENTRY.meta
        setTitle(meta.titleFor(copy.i18nLang))
        setSummary(meta.summaryFor(copy.i18nLang))

        showValidity()
        showRestricted()
        modes?.show(copy.i18nLang)
    }

    /** The live validity line of the basic example. */
    private fun showValidity() {
        validityReadout.set(emailFieldTexts.current.validityLine(emailField.checkValidity(), emailField.value))
    }

    /** The validation example's readout and error message, from the last validated event. */
    private fun showRestricted() {
        val copy = emailFieldTexts.current
        restricted.errorMessage = restrictedMessage?.invoke(copy) ?: ""
        val passed = restrictedPassed
        if (passed == null) {
            restrictedResult.set(copy.notChecked)
        } else {
            restrictedResult.set(copy.checkPrefix, if (passed) copy.passed else copy.failed)
        }
    }

    companion object : EmailFieldPageDefaultReference() {
        val ENTRY: CatalogEntry =
            CatalogEntry(
                id = "email-field",
                group = Groups.FIELDS,
                meta =
                    PageMeta(
                        title = bi("Email Field", "Email Field"),
                        summary =
                            bi(
                                "带邮箱格式语义的文本输入，继承 Text Field 的全部属性。",
                                "Text input with email semantics; inherits every Text Field property.",
                            ),
                        docsUrl = "${Catalog.DOCS_BASE}/email-field",
                        sourcePath = "pages/fields/EmailFieldPage.kt",
                    ),
                kitPage = { EmailFieldPage.NAME() },
            )

        private val english: EmailFieldTexts =
            EmailFieldTexts(
                i18nLang = Langs.EN,
                basicHeading = "Basic usage",
                basicHint = "Email Field inherits every Text Field feature and validates the address against " +
                    "RFC 5322; an invalid value highlights the field and shows the error message.",
                emailAddress = "Email address",
                invalidMessage = "Enter a valid email address",
                helper = "Used for notifications",
                validInvalidCaption = "Valid and invalid addresses",
                validityCaption = "Validity while typing",
                validityLine = { valid, value -> "valid = $valid · value: ${value.ifEmpty { "(empty)" }}" },
                featuresHeading = "Basic features",
                featuresHint = "The label, helper text, placeholder, tooltip, clear button and prefix / suffix " +
                    "slots work exactly as in Text Field.",
                label = "Label",
                helperText = "Helper text",
                placeholder = "Placeholder",
                tooltipText = "Tooltip text",
                validationHeading = "Validation",
                validationHint = "Beyond the built-in email check, pattern can restrict the domain further. The " +
                    "example only accepts example.com addresses and distinguishes missing and malformed values " +
                    "in the validated event.",
                onlyExample = "Only example.com addresses allowed",
                notChecked = "Not checked yet",
                requiredMessage = "Field is required",
                patternMessage = "Enter a valid example.com email address",
                checkPrefix = "Check: ",
                passed = "passed",
                failed = "failed",
                statesHeading = "Read-only and disabled",
                statesHint = "readonly allows focus, selection and copying but no edits; disabled removes " +
                    "interaction entirely.",
                readonly = "Read-only",
                disabled = "Disabled",
                stylesHeading = "Style variants",
                stylesHint = "The theme variants match Text Field: align-right, small and helper-above-field can " +
                    "be combined.",
            )
        private val chinese: EmailFieldTexts =
            EmailFieldTexts(
                i18nLang = Langs.ZH_HANS,
                basicHeading = "基本用法",
                basicHint = "Email Field 继承 Text Field 的全部功能，并按 RFC 5322 校验邮箱格式；值无效时字段高亮并显示错误信息。",
                emailAddress = "邮箱地址",
                invalidMessage = "请输入合法的邮箱地址",
                helper = "用于接收通知",
                validInvalidCaption = "合法与非法邮箱",
                validityCaption = "实时校验结果",
                validityLine = { valid, value -> "valid = $valid · 值：${value.ifEmpty { "（空）" }}" },
                featuresHeading = "基本特性",
                featuresHint = "标签、辅助文本、占位符、提示、清空按钮与前后缀插槽与 Text Field 完全一致。",
                label = "标签",
                helperText = "辅助文本",
                placeholder = "占位符",
                tooltipText = "提示文本",
                validationHeading = "校验",
                validationHint = "内置的邮箱格式校验之外，pattern 可以进一步限制域名。示例只接受 example.com 地址，" +
                    "并在 validated 事件里区分“必填”与“格式不符”。",
                onlyExample = "只接受 example.com 域名",
                notChecked = "尚未校验",
                requiredMessage = "这一项必填",
                patternMessage = "请输入 example.com 域名下的合法邮箱地址",
                checkPrefix = "校验：",
                passed = "通过",
                failed = "未通过",
                statesHeading = "只读与禁用",
                statesHint = "readonly 可以聚焦、选择和复制但不能修改；disabled 完全移除交互。",
                readonly = "只读",
                disabled = "禁用",
                stylesHeading = "样式变体",
                stylesHint = "theme 变体与 Text Field 相同：align-right、small 与 helper-above-field 可以组合使用。",
            )
        /** Pattern of `email-field-validation.ts`: only addresses in the `example.com` domain. */
        private const val EMAIL_EXAMPLE_PATTERN = "^[a-zA-Z0-9_\\-+]+(?:\\.[a-zA-Z0-9_\\-+]+)*@example\\.com$"
        private val emailFieldTexts: Translations<EmailFieldTexts> = Translations(
            english,
            chinese,
        )
    }
}
