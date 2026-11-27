package demo.pages.pickers

import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.vaadin.themablemixin.addTheme
import demo.CatalogEntry
import demo.Catalog
import demo.Groups
import demo.bi
import demo.ui.PageMeta
import demo.ui.REPO_SOURCE_ROOT
import demo.ui.listen
import io.github.shijianjs.ktjs.vaadin.timepicker.TimePickerSlots
import js.objects.unsafeJso
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.demo.page.Row
import io.github.shijianjs.ktjs.demo.page.Col
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.demo.page.Readout
import io.github.shijianjs.ktjs.demo.marker.dataTestAttr
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.icons.registerVaadinIcons
import io.github.shijianjs.ktjs.vaadin.timepicker.TimePickerEvents
import io.github.shijianjs.ktjs.vaadin.timepicker.TimePickerI18n
import io.github.shijianjs.ktjs.vaadin.timepicker.TimePickerTime
import io.github.shijianjs.ktjs.vaadin.timepicker.formatISOTime
import io.github.shijianjs.ktjs.vaadin.timepicker.parseISOTime
import web.dom.clickEvent
import web.events.addHandler
import web.html.HTMLAnchorElement
import io.github.shijianjs.ktjs.vaadin.button.ButtonVariants
import io.github.shijianjs.ktjs.vaadin.timepicker.TimePickerVariants
import web.html.HtmlTagName

// ---------------------------------------------------------------------------------------------
// Time picker
// ---------------------------------------------------------------------------------------------

/**
 * The same page on kit blocks: the nodes are built once and a language switch only rewrites their
 * text, so a value someone typed survives the switch.
 */
internal class TimePickerPage : DemoPage() {
    private val meta: PageMeta = ENTRY.meta

    private val basicPicker = VaadinTagName.timePicker { value = "07:00" }.apply { dataTestAttr.value = "time-picker-basic" }

    private val basicReadout = Readout.NAME { show("") }

    private val minutesPicker = VaadinTagName.timePicker {
        value = "12:30"
        step = 1800.0
    }

    private val secondsPicker = VaadinTagName.timePicker {
        value = "15:45:08"
        step = 1.0
    }

    private val autoPicker = VaadinTagName.timePicker {
        value = "05:30"
        step = 1800.0
        autoOpenDisabled = true
    }

    private val openedReadout = Readout.NAME { show("opened = false") }

    private val openButton = VaadinTagName.button().addTheme(ButtonVariants.tertiary)

    private val closeButton = VaadinTagName.button().addTheme(ButtonVariants.tertiary)

    private val validatedPicker = VaadinTagName.timePicker {
        value = "08:30"
        required = true
        min = "08:00"
        max = "16:00"
        step = 1800.0
    }

    private val validatedError = Readout.NAME { show("") }

    private val validateButton = VaadinTagName.button()

    private val customPicker = VaadinTagName.timePicker {
        min = "08:00"
        max = "16:00"
        step = 1800.0
    }

    private val customError = Readout.NAME { show("") }

    private val customValidateButton = VaadinTagName.button()

    private val featuredPicker = VaadinTagName.timePicker { clearButtonVisible = true }

    private val featuredTooltip = VaadinTagName.tooltip()

    private val readonlyPicker = VaadinTagName.timePicker {
        value = "07:00"
        readonly = true
    }

    private val disabledPicker = VaadinTagName.timePicker().apply { disabled = true }

    private val styledPicker = VaadinTagName.timePicker { value = "07:00" }.apply {
        addTheme(TimePickerVariants.alignRight, TimePickerVariants.small, TimePickerVariants.helperAbove)
    }

    private val plainPicker = VaadinTagName.timePicker()

    private val loosePicker = VaadinTagName.timePicker {
        value = "07:30"
    }.apply {
        i18n =
            unsafeJso<TimePickerI18n> {
                parseTime = { text -> parseLooseTime(text) }
                formatTime = { time -> formatISOTime(time) }
            }
    }

    private val looseReadout = Readout.NAME { show("") }

    private val links = mutableListOf<HTMLAnchorElement>()

    /**
     * The custom-validation message as the page last set it. It is kept here rather than read back
     * from the picker: an `errorMessage` the user never triggered reads as `undefined` from the
     * component, and the page needs `""` on a language switch before any validation ran.
     */
    private var customErrorText: String = ""

    /** Which validation message the user is currently looking at, re-rendered on a language switch. */
    private var validationReason: ValidationReason = ValidationReason.NONE

    private enum class ValidationReason { NONE, FORMAT, REQUIRED, EARLY, LATE }

    init {
        registerVaadinIcons()
        val docs = HtmlTagName.a { textContent = ""; href = meta.docsUrlFor(Langs.EN) }
        val source = HtmlTagName.a { textContent = ""; href = "$REPO_SOURCE_ROOT/${meta.sourcePath}" }
        val api = HtmlTagName.a { textContent = ""; href = Catalog.componentApiUrl(ENTRY.id) }
        links += docs
        links += source
        links += api
        addLink(timePickerTexts.bind(docs) { textContent = it.docsLink })
        addLink(timePickerTexts.bind(source) { textContent = it.sourceLink })
        addLink(timePickerTexts.bind(api) { textContent = it.apiLink })

        buildBasic()
        buildMinutes()
        buildSeconds()
        buildAutoOpen()
        buildValidation()
        buildCustomValidation()
        buildFeatures()
        buildStates()
        buildStyles()
        buildParser()

        timePickerTexts.bind(this) { showCopy(it) }
    }

    private fun buildBasic() {
        val basic = SectionBlock.NAME { show() }
        timePickerTexts.bind(basic.heading) { textContent = it.basicTitle }
        timePickerTexts.bind(basic.hint) { textContent = it.basicHint }
        timePickerTexts.bind(basicPicker) { textContent = it.alarm }
        basic.body.append(ExampleBox.NAME { add(Col.NAME { add(basicPicker, basicReadout.root) }) })
        body.append(basic.root)
        basicPicker.listen(TimePickerEvents.valueChanged) {
            renderBasic()
        }
    }

    private fun buildMinutes() {
        val section = SectionBlock.NAME { show() }
        timePickerTexts.bind(section.heading) { textContent = it.minutesTitle }
        timePickerTexts.bind(section.hint) { textContent = it.minutesHint }
        timePickerTexts.bind(minutesPicker) { textContent = it.meetingTime }
        timePickerTexts.bind(minutesPicker) { minutesPicker.helperText = it.halfHour }
        section.body.append(ExampleBox.NAME { add(minutesPicker) })
        body.append(section.root)
    }

    private fun buildSeconds() {
        val section = SectionBlock.NAME { show() }
        timePickerTexts.bind(section.heading) { textContent = it.secondsTitle }
        timePickerTexts.bind(section.hint) { textContent = it.secondsHint }
        timePickerTexts.bind(secondsPicker) { textContent = it.received }
        section.body.append(ExampleBox.NAME { add(secondsPicker) })
        body.append(section.root)
    }

    private fun buildAutoOpen() {
        val section = SectionBlock.NAME { show() }
        timePickerTexts.bind(section.heading) { textContent = it.autoTitle }
        timePickerTexts.bind(section.hint) { textContent = it.autoHint }
        timePickerTexts.bind(autoPicker) { textContent = it.alarm }
        timePickerTexts.bind(openButton) { textContent = it.open }
        timePickerTexts.bind(closeButton) { textContent = it.close }
        openButton.clickEvent.addHandler { autoPicker.open() }
        closeButton.clickEvent.addHandler { autoPicker.close() }
        autoPicker.listen(TimePickerEvents.openedChanged) {
            openedReadout.set("opened = ${autoPicker.opened}")
        }
        section.body.append(ExampleBox.NAME { add(Col.NAME { add(autoPicker, Row.NAME { add(openButton, closeButton, openedReadout.root) }) }) }
        )
        body.append(section.root)
    }

    private fun buildValidation() {
        val section = SectionBlock.NAME { show() }
        timePickerTexts.bind(section.heading) { textContent = it.validationTitle }
        timePickerTexts.bind(section.hint) { textContent = it.validationHint }
        timePickerTexts.bind(validatedPicker) { textContent = it.appointment }
        timePickerTexts.bind(validatedPicker) { validatedPicker.helperText = it.openHours }
        timePickerTexts.bind(validateButton) { textContent = it.validate }
        validateButton.clickEvent.addHandler { validatedPicker.validate() }
        validatedPicker.listen(TimePickerEvents.validated) {
            val value = validatedPicker.value
            validationReason =
                when {
                    value.isEmpty() && rawInputText(validatedPicker).isNotEmpty() -> ValidationReason.FORMAT
                    value.isEmpty() -> ValidationReason.REQUIRED
                    value < validatedPicker.min -> ValidationReason.EARLY
                    value > validatedPicker.max -> ValidationReason.LATE
                    else -> ValidationReason.NONE
                }
            validatedPicker.errorMessage = validationMessage(validationReason)
            validatedPicker.invalid = validatedPicker.errorMessage.isNotEmpty()
            renderValidatedReadout()
        }
        section.body.append(ExampleBox.NAME { add(Col.NAME { add(validatedPicker, Row.NAME { add(validateButton, validatedError.root) }) }) }
        )
        body.append(section.root)
    }

    private fun buildCustomValidation() {
        val section = SectionBlock.NAME { show() }
        timePickerTexts.bind(section.heading) { textContent = it.customTitle }
        timePickerTexts.bind(section.hint) { textContent = it.customHint }
        timePickerTexts.bind(customPicker) { textContent = it.appointment }
        timePickerTexts.bind(customPicker) { customPicker.helperText = it.customHours }
        timePickerTexts.bind(customValidateButton) { textContent = it.validate }
        customValidateButton.clickEvent.addHandler { customPicker.validate() }
        customPicker.listen(TimePickerEvents.validated) {
            val value = customPicker.value
            val available = (value >= "08:00" && value <= "12:00") || (value >= "13:00" && value <= "16:00")
            customErrorText = if (available) "" else timePickerTexts.current.unavailable
            customPicker.errorMessage = customErrorText
            customPicker.invalid = customErrorText.isNotEmpty()
            renderCustomReadout()
        }
        section.body.append(ExampleBox.NAME { add(Col.NAME { add(customPicker, Row.NAME { add(customValidateButton, customError.root) }) }) }
        )
        body.append(section.root)
    }

    private fun buildFeatures() {
        val section = SectionBlock.NAME { show() }
        timePickerTexts.bind(section.heading) { textContent = it.featuresTitle }
        timePickerTexts.bind(section.hint) { textContent = it.featuresHint }
        timePickerTexts.bind(featuredPicker) { textContent = it.label }
        timePickerTexts.bind(featuredPicker) { featuredPicker.helperText = it.helper }
        timePickerTexts.bind(featuredPicker) { featuredPicker.placeholder = it.placeholder }
        timePickerTexts.bind(featuredTooltip) { featuredTooltip.text = it.tooltip }
        featuredTooltip.slot = TimePickerSlots.tooltip
        featuredPicker.append(featuredTooltip)
        featuredPicker.append(VaadinTagName.icon { icon = "vaadin:vaadin-h" }.apply { slot = TimePickerSlots.prefix })
        section.body.append(ExampleBox.NAME { add(featuredPicker) })
        body.append(section.root)
    }

    private fun buildStates() {
        val section = SectionBlock.NAME { show() }
        timePickerTexts.bind(section.heading) { textContent = it.statesTitle }
        timePickerTexts.bind(section.hint) { textContent = it.statesHint }
        timePickerTexts.bind(readonlyPicker) { textContent = it.readonly }
        timePickerTexts.bind(disabledPicker) { textContent = it.disabled }
        section.body.append(ExampleBox.NAME { add(Row.NAME { add(readonlyPicker, disabledPicker) }) })
        body.append(section.root)
    }

    private fun buildStyles() {
        val section = SectionBlock.NAME { show() }
        timePickerTexts.bind(section.heading) { textContent = it.stylesTitle }
        timePickerTexts.bind(section.hint) { textContent = it.stylesHint }
        timePickerTexts.bind(styledPicker) { textContent = it.label }
        timePickerTexts.bind(styledPicker) { styledPicker.helperText = it.helper }
        section.body.append(ExampleBox.NAME { add(styledPicker) })
        body.append(section.root)
    }

    private fun buildParser() {
        val section = SectionBlock.NAME { show() }
        timePickerTexts.bind(section.heading) { textContent = it.parserTitle }
        timePickerTexts.bind(section.hint) { textContent = it.parserHint }
        timePickerTexts.bind(plainPicker) { textContent = it.alarm }
        timePickerTexts.bind(loosePicker) { textContent = it.looseAlarm }
        timePickerTexts.bind(loosePicker) { loosePicker.helperText = it.looseHelper }
        section.body.append(
            ExampleBox.NAME { show(timePickerTexts.current.defaultParser); add(plainPicker) },
            ExampleBox.NAME { show(timePickerTexts.current.parseTimeCaption); add(Col.NAME { add(loosePicker, looseReadout.root) }) },
        )
        body.append(section.root)
        loosePicker.listen(TimePickerEvents.valueChanged) { renderLooseReadout() }
    }

    /** Writes the page's copy into the nodes that are not bound one by one. */
    private fun showCopy(copy: TimePickerTexts) {
        setTitle(meta.titleFor(copy.i18nLang))
        setSummary(meta.summaryFor(copy.i18nLang))
        links.first().href = meta.docsUrlFor(copy.i18nLang)
        renderBasic()
        renderValidatedReadout()
        renderCustomReadout()
        renderLooseReadout()
    }

    private fun renderBasic() {
        val copy = timePickerTexts.current
        basicReadout.set(copy.currentTime + basicPicker.value.ifEmpty { copy.empty })
    }

    private fun renderValidatedReadout() {
        val copy = timePickerTexts.current
        validatedError.set(copy.errorPrefix + validationMessage(validationReason).ifEmpty { copy.none })
    }

    private fun renderCustomReadout() {
        val copy = timePickerTexts.current
        customError.set(copy.errorPrefix + customErrorText.ifEmpty { copy.none })
    }

    private fun renderLooseReadout() {
        val copy = timePickerTexts.current
        looseReadout.set(copy.committed + loosePicker.value.ifEmpty { copy.empty })
    }

    private fun validationMessage(reason: ValidationReason): String {
        val copy = timePickerTexts.current
        return when (reason) {
            ValidationReason.NONE -> ""
            ValidationReason.FORMAT -> copy.invalidFormat
            ValidationReason.REQUIRED -> copy.required
            ValidationReason.EARLY -> copy.tooEarly
            ValidationReason.LATE -> copy.tooLate
        }
    }

    companion object : TimePickerPageDefaultReference() {
        val ENTRY: CatalogEntry =
            CatalogEntry(
                id = "time-picker",
                group = Groups.PICKERS,
                meta =
                    PageMeta(
                        title = bi("Time Picker", "Time Picker"),
                        summary =
                            bi(
                                "时间选择：值格式为 HH:mm，可限制范围与步进精度。",
                                "Time selection: the value is HH:mm, with optional bounds and step precision.",
                            ),
                        docsUrl = "${Catalog.DOCS_BASE}/time-picker",
                        sourcePath = "pages/pickers/TimePickerPage.kt",
                    ),
                kitPage = { TimePickerPage.NAME() },
            )

        private val timePickerEnglish: TimePickerTexts = TimePickerTexts(
            i18nLang = Langs.EN,
            docsLink = "Vaadin documentation",
            sourceLink = "Kotlin source",
            apiLink = "Kotlin API reference",
            basicTitle = "Basic usage",
            basicHint = "value is an HH:mm string; typing or picking from the dropdown snaps the value to the step.",
            alarm = "Alarm",
            currentTime = "Current time: ",
            empty = "(empty)",
            minutesTitle = "Minutes step",
            minutesHint = "step is given in seconds (1800 = 30 minutes) and also decides whether the value keeps " +
                "minutes or seconds.",
            meetingTime = "Meeting time",
            halfHour = "30-minute increments",
            secondsTitle = "Seconds step",
            secondsHint = "With step = 1 the value is HH:mm:ss and the dropdown lists every second.",
            received = "Message received",
            autoTitle = "Auto open",
            autoHint = "autoOpenDisabled keeps the dropdown from opening on focus; open() / close() still control it " +
                "from outside.",
            open = "Open",
            close = "Close",
            validationTitle = "Validation",
            validationHint = "required, min and max are checked by validate(); the validated event sets errorMessage " +
                "from the value.",
            appointment = "Appointment time",
            openHours = "Open 8:00-16:00",
            invalidFormat = "Invalid time format",
            required = "Field is required",
            tooEarly = "Too early, choose another time",
            tooLate = "Too late, choose another time",
            validate = "Validate",
            errorPrefix = "Error message: ",
            none = "(none)",
            customTitle = "Custom validation",
            customHint = "The docs example uses a Binder validator to allow two business-hour ranges; this page " +
                "performs the same check in validated, so the 12:00-13:00 lunch break is rejected.",
            customHours = "Open 8:00-12:00, 13:00-16:00",
            unavailable = "The selected time is not available",
            featuresTitle = "Basic features",
            featuresHint = "helperText, placeholder and clearButtonVisible are the usual input hints; the prefix slot " +
                "holds an icon and the tooltip slot a hover description.",
            label = "Label",
            helper = "Helper text",
            placeholder = "Placeholder",
            tooltip = "Tooltip text",
            statesTitle = "Read-only and disabled",
            statesHint = "readonly allows focus and copying but no edits; disabled turns off all interaction.",
            readonly = "Read-only",
            disabled = "Disabled",
            stylesTitle = "Style variants",
            stylesHint = "align-right, small and helper-above-field combine the same way as on the date picker.",
            parserTitle = "Custom parser",
            parserHint = "time-picker-custom-parser in the docs is a plain picker (the parser is configured in Flow). " +
                "In the browser the same effect comes from i18n.parseTime / i18n.formatTime: the field below also " +
                "accepts a value such as 7.30.",
            defaultParser = "Default parser",
            looseAlarm = "Alarm (also accepts 7.30)",
            looseHelper = "Type either 7.30 or 07:30",
            committed = "Committed value: ",
            parseTimeCaption = "i18n.parseTime",
        )
        private val timePickerChinese: TimePickerTexts = TimePickerTexts(
            i18nLang = Langs.ZH_HANS,
            docsLink = "Vaadin 官方文档",
            sourceLink = "查看 Kotlin 源码",
            apiLink = "Kotlin API 文档",
            basicTitle = "基本用法",
            basicHint = "value 是 HH:mm 字符串；输入或从下拉列表选择都会把值规整到 step 的精度。",
            alarm = "闹钟",
            currentTime = "当前时间：",
            empty = "（空）",
            minutesTitle = "分钟步进",
            minutesHint = "step 以秒为单位（1800 = 30 分钟），同时决定值保留到分钟还是秒。",
            meetingTime = "会议时间",
            halfHour = "每 30 分钟一档",
            secondsTitle = "秒级步进",
            secondsHint = "step = 1 时值是 HH:mm:ss，下拉列表列出每一秒。",
            received = "消息接收时间",
            autoTitle = "自动展开",
            autoHint = "autoOpenDisabled 阻止聚焦时弹出下拉，仍可用 open() / close() 从外部控制。",
            open = "打开",
            close = "关闭",
            validationTitle = "校验",
            validationHint = "required、min 与 max 由 validate() 检查；validated 事件里按值设置 errorMessage。",
            appointment = "预约时间",
            openHours = "开放时间 8:00-16:00",
            invalidFormat = "时间格式不正确",
            required = "此项为必填项",
            tooEarly = "时间过早，请另选一个时间",
            tooLate = "时间过晚，请另选一个时间",
            validate = "校验",
            errorPrefix = "错误信息：",
            none = "（无）",
            customTitle = "自定义校验",
            customHint = "文档示例用 Binder 的验证器限制两段营业时间；这里在 validated 里做同样的判断，" +
                "12:00-13:00 的午休被拒绝。",
            customHours = "开放时间 8:00-12:00、13:00-16:00",
            unavailable = "所选时间不可用",
            featuresTitle = "基本特性",
            featuresHint = "helperText、placeholder 与 clearButtonVisible 是三个最常用的输入提示；prefix 放图标，" +
                "tooltip 插槽提供悬停说明。",
            label = "标签",
            helper = "辅助文本",
            placeholder = "占位符",
            tooltip = "提示文本",
            statesTitle = "只读与禁用",
            statesHint = "readonly 可以聚焦和复制但不能修改；disabled 关闭全部交互。",
            readonly = "只读",
            disabled = "禁用",
            stylesTitle = "样式变体",
            stylesHint = "align-right、small 与 helper-above-field 可以组合使用，和日期选择器完全一致。",
            parserTitle = "自定义解析",
            parserHint = "文档里的 time-picker-custom-parser 只是一个默认选择器（解析器在 Flow 侧配置）。浏览器端可以" +
                "用 i18n.parseTime / i18n.formatTime 达到同样效果：下面的字段也接受 7.30 这样的写法。",
            defaultParser = "默认解析器",
            looseAlarm = "闹钟（也接受 7.30）",
            looseHelper = "输入 7.30 或 07:30 都可以",
            committed = "提交的值：",
            parseTimeCaption = "i18n.parseTime",
        )
        private val timePickerTexts: Translations<TimePickerTexts> = Translations(
            timePickerEnglish,
            timePickerChinese,
        )
        /**
         * Time picker parser that accepts `7.30` as well as `07:30`, the custom-parser example. Text with
         * seconds (`7.30.15`, `07:30:15`) is normalized and handed to the standard ISO parser.
         */
        private fun parseLooseTime(text: String): TimePickerTime? {
            val pieces = text.trim().replace('.', ':').split(":")
            if (pieces.size == 3) {
                val hours = pieces[0].toIntOrNull() ?: return null
                val minutes = pieces[1].toIntOrNull() ?: return null
                val seconds = pieces[2].toIntOrNull() ?: return null
                if (hours !in 0..23 || minutes !in 0..59 || seconds !in 0..59) return null
                return parseISOTime("${pad2(hours)}:${pad2(minutes)}:${pad2(seconds)}")
            }
            if (pieces.size != 2) return null
            val hours = pieces[0].toIntOrNull() ?: return null
            val minutes = pieces[1].toIntOrNull() ?: return null
            if (hours !in 0..23 || minutes !in 0..59) return null
            return parseISOTime("${pad2(hours)}:${pad2(minutes)}")
        }
    }
}
