package demo.pages.selection

import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.demo.page.Row
import io.github.shijianjs.ktjs.demo.page.Col
import io.github.shijianjs.ktjs.dom.element.hidden
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.vaadin.radiogroup.RadioButtonSlots
import io.github.shijianjs.ktjs.vaadin.radiogroup.RadioGroupSlots
import io.github.shijianjs.ktjs.vaadin.themablemixin.addTheme
import demo.CatalogEntry
import demo.Catalog
import demo.Groups
import demo.bi
import demo.pages.fixtures.people
import demo.ui.PageFrame
import demo.ui.PageMeta
import demo.ui.Readout
import demo.ui.listen
import io.github.shijianjs.ktjs.dom.css.cssSheet
import io.github.shijianjs.ktjs.dom.css.dsl.className
import io.github.shijianjs.ktjs.dom.css.dsl.descendant
import io.github.shijianjs.ktjs.dom.css.dsl.nextSibling
import io.github.shijianjs.ktjs.dom.css.dsl.invoke
import io.github.shijianjs.ktjs.dom.css.dsl.tag
import io.github.shijianjs.ktjs.demo.style.Palette
import io.github.shijianjs.ktjs.demo.marker.dataTestAttr
import web.cssom.CSSStyleSheet
import web.cssom.ClassName
import web.html.HtmlTagName
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.radiogroup.RadioGroupEvents
import web.dom.clickEvent
import web.events.addHandler
import io.github.shijianjs.ktjs.vaadin.radiogroup.RadioGroupVariants

internal class RadioGroupPage : DemoPage() {

    private val frame = PageFrame(ENTRY)

    private val valueReadout = Readout("")

    private val validationReadout = Readout("")

    /** The value last selected in the basic group; `null` means nothing was chosen since load. */
    private var selectedValue: String? = null

    /** `null` until the validate button has run once. */
    private var validationResult: Boolean? = null

    private fun showValue() {
        valueReadout.set("value = ", selectedValue?.ifEmpty { radioGroupTexts.current.noneSelected } ?: "standard")
    }

    private fun showValidation() {
        val result = validationResult
        validationReadout.set(
            if (result == null) {
                radioGroupTexts.current.notValidated
            } else {
                radioGroupTexts.current.validationPrefix + if (result) radioGroupTexts.current.passed else radioGroupTexts.current.failed
            },
        )
    }

    init {
        frame.mount(this)
        addSheet(RADIO_SHEET)

        val basic = SectionBlock.NAME { show() }
        radioGroupTexts.bind(basic.heading) { textContent = it.basicHeading }
        radioGroupTexts.bind(basic.hint) { textContent = it.basicHint }
        val group = VaadinTagName.radioGroup().addTheme(RadioGroupVariants.vertical)
        radioGroupTexts.bind(group) { group.label = it.plan }
        group.value = "standard"
        group.dataTestAttr.value = "radio-group"
        val basicButton = VaadinTagName.radioButton { value = "basic" }
        radioGroupTexts.bind(basicButton) { textContent = it.basicOption }
        val standardButton = VaadinTagName.radioButton { value = "standard" }
        radioGroupTexts.bind(standardButton) { textContent = it.standardOption }
        val proButton = VaadinTagName.radioButton { value = "pro" }
        radioGroupTexts.bind(proButton) { textContent = it.proOption }
        group.append(basicButton, standardButton, proButton)
        group.listen(RadioGroupEvents.valueChanged) {
            selectedValue = group.value
            showValue()
        }
        basic.body.append(ExampleBox.NAME { add(Col.NAME { add(group, valueReadout.root) }) })
        body.append(basic.root)

        val defaults = SectionBlock.NAME { show() }
        radioGroupTexts.bind(defaults.heading) { textContent = it.defaultsHeading }
        radioGroupTexts.bind(defaults.hint) { textContent = it.defaultsHint }
        val repeat = VaadinTagName.radioGroup().addTheme(RadioGroupVariants.vertical)
        radioGroupTexts.bind(repeat) { repeat.label = it.repeat }
        fun repeatOption(value: String, copy: (RadioGroupTexts) -> String, checked: Boolean = false) {
            val node = VaadinTagName.radioButton { this.value = value }
            node.checked = checked
            radioGroupTexts.bind(node) { node.textContent = copy(it) }
            repeat.append(node)
        }
        repeatOption("none", { it.never }, checked = true)
        repeatOption("daily", { it.daily })
        repeatOption("weekly", { it.weekly })
        repeatOption("monthly", { it.monthly })
        defaults.body.append(ExampleBox.NAME { add(repeat) })
        body.append(defaults.root)

        val orientation = SectionBlock.NAME { show() }
        radioGroupTexts.bind(orientation.heading) { textContent = it.orientationHeading }
        radioGroupTexts.bind(orientation.hint) { textContent = it.orientationHint }
        val horizontal = VaadinTagName.radioGroup().addTheme(RadioGroupVariants.horizontal)
        radioGroupTexts.bind(horizontal) { horizontal.label = it.status }
        horizontal.value = "pending"
        fun option(parent: io.github.shijianjs.ktjs.vaadin.radiogroup.RadioGroupElement, value: String, copy: (RadioGroupTexts) -> String) {
            val node = VaadinTagName.radioButton { this.value = value }
            radioGroupTexts.bind(node) { node.textContent = copy(it) }
            parent.append(node)
        }
        option(horizontal, "pending") { it.pending }
        option(horizontal, "submitted") { it.submitted }
        option(horizontal, "confirmed") { it.confirmed }
        val vertical = VaadinTagName.radioGroup().addTheme(RadioGroupVariants.vertical)
        radioGroupTexts.bind(vertical) { vertical.label = it.travelClass }
        option(vertical, "economy") { it.economy }
        option(vertical, "business") { it.business }
        option(vertical, "firstClass") { it.firstClass }
        orientation.body.append(ExampleBox.NAME { add(horizontal) }, ExampleBox.NAME { add(vertical) })
        body.append(orientation.root)

        val features = SectionBlock.NAME { show() }
        radioGroupTexts.bind(features.heading) { textContent = it.featuresHeading }
        radioGroupTexts.bind(features.hint) { textContent = it.featuresHint }
        val labeled = VaadinTagName.radioGroup().addTheme(RadioGroupVariants.vertical)
        radioGroupTexts.bind(labeled) { labeled.label = it.label }
        radioGroupTexts.bind(labeled) { labeled.helperText = it.helperText }
        val tooltip = VaadinTagName.tooltip().apply { slot = RadioGroupSlots.tooltip }
        radioGroupTexts.bind(tooltip) { tooltip.text = it.tooltipText }
        labeled.append(tooltip)
        option(labeled, "1") { it.item1 }
        option(labeled, "2") { it.item2 }
        option(labeled, "3") { it.item3 }
        features.body.append(ExampleBox.NAME { add(labeled) })
        body.append(features.root)

        val required = SectionBlock.NAME { show() }
        radioGroupTexts.bind(required.heading) { textContent = it.requiredHeading }
        radioGroupTexts.bind(required.hint) { textContent = it.requiredHint }
        val payment = VaadinTagName.radioGroup()
        radioGroupTexts.bind(payment) { payment.label = it.paymentMethod }
        radioGroupTexts.bind(payment) { payment.errorMessage = it.choosePayment }
        payment.required = true
        option(payment, "card") { it.card }
        option(payment, "transfer") { it.bankTransfer }
        val readOnly = VaadinTagName.radioGroup().addTheme(RadioGroupVariants.vertical)
        radioGroupTexts.bind(readOnly) { readOnly.label = it.readOnly }
        readOnly.value = "yes"
        readOnly.readonly = true
        option(readOnly, "yes") { it.yes }
        option(readOnly, "no") { it.no }
        val disabled = VaadinTagName.radioGroup().addTheme(RadioGroupVariants.vertical)
        radioGroupTexts.bind(disabled) { disabled.label = it.disabled }
        disabled.value = "inProgress"
        disabled.disabled = true
        option(disabled, "inProgress") { it.inProgress }
        option(disabled, "done") { it.done }
        val validateButton = VaadinTagName.button()
        radioGroupTexts.bind(validateButton) { textContent = it.validate }
        validateButton.clickEvent.addHandler {
            validationResult = payment.validate()
            showValidation()
        }
        required.body.append(
            ExampleBox.NAME { add(Col.NAME { add(payment, Row.NAME { add(validateButton, validationReadout.root) }) }) },
            ExampleBox.NAME { add(Row.NAME { add(readOnly, disabled) }) },
        )
        body.append(required.root)

        val customOption = SectionBlock.NAME { show() }
        radioGroupTexts.bind(customOption.heading) { textContent = it.customOptionHeading }
        radioGroupTexts.bind(customOption.hint) { textContent = it.customOptionHint }
        val cardGroup = VaadinTagName.radioGroup().addTheme(RadioGroupVariants.vertical)
        radioGroupTexts.bind(cardGroup) { cardGroup.label = it.paymentMethod }
        val visa = VaadinTagName.radioButton { value = "visa" }
        val visaBox = Col.NAME { }
        visaBox.className = RADIO_OPTION
        val visaLine = HtmlTagName.span()
        radioGroupTexts.bind(visaLine) { visaLine.textContent = it.visaLine }
        val visaExpires = HtmlTagName.span()
        radioGroupTexts.bind(visaExpires) { visaExpires.textContent = it.expires }
        visaBox.append(visaLine, visaExpires)
        visaBox.slot = RadioButtonSlots.label
        visa.append(visaBox)
        val other = VaadinTagName.radioButton { value = "-1" }
        val otherBox = Col.NAME { }
        otherBox.className = RADIO_OPTION
        val otherLine = HtmlTagName.span()
        radioGroupTexts.bind(otherLine) { otherLine.textContent = it.other }
        val otherHint = HtmlTagName.span()
        radioGroupTexts.bind(otherHint) { otherHint.textContent = it.enterCardNumber }
        otherBox.append(otherLine, otherHint)
        otherBox.slot = RadioButtonSlots.label
        other.append(otherBox)
        cardGroup.append(visa, other)
        val cardNumber = VaadinTagName.textField()
        radioGroupTexts.bind(cardNumber) { cardNumber.label = it.cardNumber }
        cardNumber.hidden = hidden(true)
        cardGroup.listen(RadioGroupEvents.valueChanged) {
            cardNumber.hidden = hidden(cardGroup.value != "-1")
        }
        customOption.body.append(ExampleBox.NAME { add(Col.NAME { add(cardGroup, cardNumber) }) })
        body.append(customOption.root)

        val alternative = SectionBlock.NAME { show() }
        radioGroupTexts.bind(alternative.heading) { textContent = it.alternativeHeading }
        radioGroupTexts.bind(alternative.hint) { textContent = it.alternativeHint }
        val replyGroup = VaadinTagName.radioGroup().addTheme(RadioGroupVariants.horizontal)
        radioGroupTexts.bind(replyGroup) { replyGroup.label = it.replyBehavior }
        option(replyGroup, "reply") { it.reply }
        option(replyGroup, "replyAll") { it.replyAll }
        replyGroup.value = "reply"
        val plainCheckbox = VaadinTagName.checkbox()
        radioGroupTexts.bind(plainCheckbox) { textContent = it.checkboxLabel }
        alternative.body.append(ExampleBox.NAME { add(Col.NAME { add(plainCheckbox, replyGroup) }) })
        body.append(alternative.root)

        val presentation = SectionBlock.NAME { show() }
        radioGroupTexts.bind(presentation.heading) { textContent = it.presentationHeading }
        radioGroupTexts.bind(presentation.hint) { textContent = it.presentationHint }
        val accounts = VaadinTagName.radioGroup().addTheme(RadioGroupVariants.vertical)
        radioGroupTexts.bind(accounts) { accounts.label = it.paymentMethod }
        accounts.value = "1"
        people(3).forEachIndexed { index, person ->
            val node = VaadinTagName.radioButton { value = "${person.id}" }
            val box = Col.NAME { }
            box.className = RADIO_OPTION
            box.slot = RadioButtonSlots.label
            val accountLine = HtmlTagName.span()
            radioGroupTexts.bind(accountLine) { accountLine.textContent = it.account(person.id) }
            val holderLine = HtmlTagName.span()
            radioGroupTexts.bind(holderLine) { holderLine.textContent = it.holder(person.displayName) }
            val expiresLine = HtmlTagName.span()
            radioGroupTexts.bind(expiresLine) { expiresLine.textContent = it.expires }
            box.append(accountLine, holderLine, expiresLine)
            node.append(box)
            if (index == 0) node.checked = true
            accounts.append(node)
        }
        presentation.body.append(ExampleBox.NAME { add(accounts) })
        body.append(presentation.root)

        val styles = SectionBlock.NAME { show() }
        radioGroupTexts.bind(styles.heading) { textContent = it.stylesHeading }
        radioGroupTexts.bind(styles.hint) { textContent = it.stylesHint }
        val styled = VaadinTagName.radioGroup().addTheme(RadioGroupVariants.helperAbove, RadioGroupVariants.vertical)
        radioGroupTexts.bind(styled) { styled.label = it.label }
        radioGroupTexts.bind(styled) { styled.helperText = it.helperText }
        listOf("Item 1", "Item 2", "Item 3").forEach { label ->
            styled.append(VaadinTagName.radioButton { value = label; textContent = label })
        }
        styles.body.append(ExampleBox.NAME { add(styled) })
        body.append(styles.root)

        radioGroupTexts.bind(this) { showCopy(it) }
    }

    /** Writes the page's copy into the nodes that are not bound one by one. */
    private fun showCopy(copy: RadioGroupTexts) {
        val meta = ENTRY.meta
        setTitle(meta.titleFor(copy.i18nLang))
        setSummary(meta.summaryFor(copy.i18nLang))

        showValue()
        showValidation()
    }

    companion object : RadioGroupPageDefaultReference() {
        val ENTRY: CatalogEntry =
            CatalogEntry(
                id = "radio-group",
                group = Groups.SELECTION,
                meta =
                    PageMeta(
                        title = bi("Radio Group", "Radio Group"),
                        summary =
                            bi(
                                "单选组：value 是字符串，子项由 vaadin-radio-button 提供。",
                                "Single-select group: value is a string and the items are vaadin-radio-button " +
                                    "elements.",
                            ),
                        docsUrl = "${Catalog.DOCS_BASE}/radio-button",
                        docsNote =
                            bi(
                                "官方文档的 Radio Button 页面同时覆盖 Radio Group。",
                                "The Radio Button documentation page also covers Radio Group.",
                            ),
                        sourcePath = "pages/selection/RadioGroupPage.kt",
                    ),
                kitPage = { RadioGroupPage.NAME() },
            )

        /** The option box of the custom-label example; the sheet and the three options share it. */
        private val RADIO_OPTION: ClassName = ClassName("radio-option")
        private val english: RadioGroupTexts =
            RadioGroupTexts(
                i18nLang = Langs.EN,
                basicHeading = "Basic usage",
                basicHint = "radio-buttons inside one radio-group are mutually exclusive; value is the selected " +
                    "string.",
                plan = "Plan",
                basicOption = "Basic",
                standardOption = "Standard",
                proOption = "Pro",
                noneSelected = "(none)",
                defaultsHeading = "Default value and group labels",
                defaultsHint = "Assigning an initial value selects a default option; several groups on one page " +
                    "stay independent and their labels name different dimensions.",
                repeat = "Repeat",
                never = "None",
                daily = "Daily",
                weekly = "Weekly",
                monthly = "Monthly",
                orientationHeading = "Orientation",
                orientationHint = "theme=\"horizontal\" lays the options out in a row, vertical stacks them.",
                status = "Status",
                pending = "Pending",
                submitted = "Submitted",
                confirmed = "Confirmed",
                travelClass = "Travel class",
                economy = "Economy",
                business = "Business",
                firstClass = "First Class",
                featuresHeading = "Label, helper text and tooltip",
                featuresHint = "helper-text on the group and a slotted tooltip cover the field-level explanation.",
                label = "Label",
                helperText = "Helper text",
                tooltipText = "Tooltip text",
                item1 = "Item 1",
                item2 = "Item 2",
                item3 = "Item 3",
                requiredHeading = "Validation and states",
                requiredHint = "required rejects an empty value; readonly keeps the selection but blocks changes, " +
                    "disabled turns off all interaction.",
                paymentMethod = "Payment method",
                choosePayment = "Choose a payment method",
                card = "Card",
                bankTransfer = "Bank transfer",
                readOnly = "Read-only",
                yes = "Yes",
                no = "No",
                disabled = "Disabled",
                inProgress = "In progress",
                done = "Done",
                notValidated = "Not validated yet",
                validate = "Validate",
                validationPrefix = "Validation: ",
                passed = "passed",
                failed = "failed",
                customOptionHeading = "Custom option",
                customOptionHint = "The label slot of a radio-button accepts arbitrary content; choosing \"Other\" " +
                    "reveals an extra field for the details.",
                visaLine = "Visa · account 1234",
                expires = "Expires 12/28",
                other = "Other",
                enterCardNumber = "Enter the card number manually",
                cardNumber = "Card number",
                alternativeHeading = "Alternative to a checkbox",
                alternativeHint = "A single either-or decision reads better as a radio-group: here only one of " +
                    "\"Reply\" and \"Reply to all\" is ever active.",
                replyBehavior = "Default reply behavior",
                reply = "Reply",
                replyAll = "Reply to all",
                checkboxLabel = "Reply All by default (unchecked state not clear)",
                presentationHeading = "Custom item presentation",
                presentationHint = "A multi-line label adds context to every option, which helps when the details " +
                    "matter.",
                account = { "Account $it" },
                holder = { "Holder $it" },
                stylesHeading = "Style variants",
                stylesHint = "helper-above-field moves the helper text between the label and the options.",
            )
        private val chinese: RadioGroupTexts =
            RadioGroupTexts(
                i18nLang = Langs.ZH_HANS,
                basicHeading = "基本用法",
                basicHint = "同一 radio-group 内的 radio-button 互斥；value 是选中的字符串。",
                plan = "套餐",
                basicOption = "基础版",
                standardOption = "标准版",
                proOption = "专业版",
                noneSelected = "（未选择）",
                defaultsHeading = "默认值与分组标签",
                defaultsHint = "给组赋初始 value 就有默认选中项；同一页面上的多组互不影响，各自的 label 说明不同维度。",
                repeat = "重复",
                never = "从不",
                daily = "每日",
                weekly = "每周",
                monthly = "每月",
                orientationHeading = "方向",
                orientationHint = "theme=\"horizontal\" 让选项横排，vertical 让选项竖排。",
                status = "状态",
                pending = "待处理",
                submitted = "已提交",
                confirmed = "已确认",
                travelClass = "旅行舱位",
                economy = "经济舱",
                business = "商务舱",
                firstClass = "头等舱",
                featuresHeading = "标签、辅助信息与提示",
                featuresHint = "group 上的 helper-text 与 slot=\"tooltip\" 的 tooltip 覆盖字段级说明。",
                label = "标签",
                helperText = "辅助信息",
                tooltipText = "提示文本",
                item1 = "选项 1",
                item2 = "选项 2",
                item3 = "选项 3",
                requiredHeading = "校验与状态",
                requiredHint = "required 让空值无法通过；readonly 保留选择但不能更改，disabled 完全不可交互。",
                paymentMethod = "付款方式",
                choosePayment = "请选择一种付款方式",
                card = "银行卡",
                bankTransfer = "转账",
                readOnly = "只读",
                yes = "是",
                no = "否",
                disabled = "禁用",
                inProgress = "进行中",
                done = "已完成",
                notValidated = "尚未校验",
                validate = "校验",
                validationPrefix = "校验：",
                passed = "通过",
                failed = "失败",
                customOptionHeading = "自定义选项",
                customOptionHint = "radio-button 的 label 插槽可以放任意内容；选中「其他」时再补一个输入字段收集详情。",
                visaLine = "Visa · 账户 1234",
                expires = "有效期 12/28",
                other = "其他",
                enterCardNumber = "手动输入卡号",
                cardNumber = "卡号",
                alternativeHeading = "替代勾选框",
                alternativeHint = "单个二选一的决定用 radio-group 更明确：这里的「回复」与「回复全部」始终只有一个生效。",
                replyBehavior = "默认回复行为",
                reply = "回复",
                replyAll = "回复全部",
                checkboxLabel = "默认回复全部（未勾选状态不明确）",
                presentationHeading = "自定义条目呈现",
                presentationHint = "多行 label 让每个选项带上补充信息，适合需要对比细节的场景。",
                account = { "账户 $it" },
                holder = { "持卡人 $it" },
                stylesHeading = "样式变体",
                stylesHint = "helper-above-field 把辅助信息放到标签与选项之间。",
            )
        /**
         * The card-style options of the "custom label" example: two lines of text per option, the second
         * one muted. The boxes themselves are `Col.NAME { add(...) }`, so only the muted second line needs a rule.
         */
        private val RADIO_SHEET: CSSStyleSheet = cssSheet {
            // The boxes themselves are `Col.NAME { add(...) }` (a vertical layout), so the sheet only says that the
            // second line of an option is the muted one.
            ((className(RADIO_OPTION) descendant tag(HtmlTagName.span)) nextSibling tag(HtmlTagName.span)).invoke {
                color = Palette.muted
            }
        }
        private val radioGroupTexts: Translations<RadioGroupTexts> = Translations(
            english,
            chinese,
        )
    }
}
