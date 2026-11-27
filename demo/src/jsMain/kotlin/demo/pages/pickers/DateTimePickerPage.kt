package demo.pages.pickers

import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.demo.page.Row
import io.github.shijianjs.ktjs.demo.page.Col
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.demo.marker.dataTestAttr
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.vaadin.datetimepicker.DateTimePickerSlots
import io.github.shijianjs.ktjs.vaadin.themablemixin.addTheme
import demo.CatalogEntry
import demo.Catalog
import demo.Groups
import demo.bi
import demo.ui.PageFrame
import demo.ui.PageMeta
import demo.ui.Readout
import demo.ui.listen
import js.objects.unsafeJso
import kotlin.js.Date
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.datepicker.DatePickerDate
import io.github.shijianjs.ktjs.vaadin.datepicker.createDate
import io.github.shijianjs.ktjs.vaadin.datepicker.formatISODate
import io.github.shijianjs.ktjs.vaadin.datepicker.parseDate
import io.github.shijianjs.ktjs.vaadin.datetimepicker.DateTimePickerEvents
import io.github.shijianjs.ktjs.vaadin.datetimepicker.DateTimePickerI18n
import io.github.shijianjs.ktjs.vaadin.icons.registerVaadinIcons
import web.dom.clickEvent
import web.events.addHandler
import web.html.HTMLElement
import web.html.HtmlTagName
import io.github.shijianjs.ktjs.vaadin.datetimepicker.DateTimePickerVariants

internal class DateTimePickerPage : DemoPage() {

    private val frame = PageFrame(ENTRY)

    private val basicReadout = Readout("")

    private val validatedError = Readout("")

    private val customError = Readout("")

    private val rangeValue = Readout("")

    private val validatedPicker = VaadinTagName.dateTimePicker()

    private val customPicker = VaadinTagName.dateTimePicker()

    /** The basic picker's value; `null` means it has not been touched since load. */
    private var basicValue: String? = null

    /** The message the validated example currently shows. */
    private var validationMessage: ValidationMessage? = null

    /** `null` until the custom example has been validated once; otherwise whether it is valid. */
    private var customValid: Boolean? = null

    private fun message(copy: DateTimePickerTexts, which: ValidationMessage?): String =
        when (which) {
            null -> copy.none
            ValidationMessage.NONE -> copy.none
            ValidationMessage.BAD_INPUT -> copy.badInput
            ValidationMessage.INCOMPLETE -> copy.incompleteInput
            ValidationMessage.REQUIRED -> copy.required
            ValidationMessage.EARLY -> copy.tooEarly
            ValidationMessage.LATE -> copy.tooLate
            ValidationMessage.UNAVAILABLE -> copy.notAvailable
        }

    /** Writes every read-out the page owns from the state it recorded. */
    private fun showReadouts() {
        val copy = dateTimePickerTexts.current
        basicReadout.set(copy.currentValuePrefix, (basicValue ?: "").ifEmpty { copy.empty })
        validatedError.set(copy.errorPrefix, message(copy, validationMessage))
        customError.set(
            copy.errorPrefix,
            when (customValid) {
                null -> copy.none
                true -> copy.none
                false -> copy.notAvailable
            },
        )
        rangeValue.set(copy.startPrefix, startValue.ifEmpty { copy.empty }, copy.endPrefix + endValue.ifEmpty { copy.empty })
    }

    private var startValue: String = ""

    private var endValue: String = ""

    init {
        frame.mount(this)
        registerVaadinIcons()
        val todayDate = todayAtMidnight()

        // --- 1. Basic usage (date-time-picker-basic.ts) ---------------------------------------------
        val basic = SectionBlock.NAME { show() }
        dateTimePickerTexts.bind(basic.heading) { textContent = it.basicHeading }
        dateTimePickerTexts.bind(basic.hint) { textContent = it.basicHint }
        val picker = VaadinTagName.dateTimePicker()
        dateTimePickerTexts.bind(picker) { picker.label = it.meetingDateTime }
        dateTimePickerTexts.bind(picker) { picker.datePlaceholder = it.dateWord }
        dateTimePickerTexts.bind(picker) { picker.timePlaceholder = it.timeWord }
        picker.dataTestAttr.value = "date-time-picker-basic"
        picker.listen(DateTimePickerEvents.valueChanged) {
            basicValue = picker.value
            showReadouts()
        }
        basic.body.append(ExampleBox.NAME { add(Col.NAME { add(picker, basicReadout.root) }) })
        body.append(basic.root)

        // --- 2. Minutes step (date-time-picker-minutes-step.ts) -------------------------------------
        val minutesStep = SectionBlock.NAME { show() }
        dateTimePickerTexts.bind(minutesStep.heading) { textContent = it.minutesHeading }
        dateTimePickerTexts.bind(minutesStep.hint) { textContent = it.minutesHint }
        val minutesPicker = VaadinTagName.dateTimePicker()
        dateTimePickerTexts.bind(minutesPicker) { minutesPicker.label = it.meetingDateTime }
        minutesPicker.value = "2020-06-12T12:30"
        minutesPicker.step = 1800.0
        minutesStep.body.append(ExampleBox.NAME { add(minutesPicker) })
        body.append(minutesStep.root)

        // --- 3. Seconds step (date-time-picker-seconds-step.ts) -------------------------------------
        val secondsStep = SectionBlock.NAME { show() }
        dateTimePickerTexts.bind(secondsStep.heading) { textContent = it.secondsHeading }
        dateTimePickerTexts.bind(secondsStep.hint) { textContent = it.secondsHint }
        val secondsPicker = VaadinTagName.dateTimePicker()
        dateTimePickerTexts.bind(secondsPicker) { secondsPicker.label = it.messageReceived }
        secondsPicker.value = "2020-06-12T15:45:08"
        secondsPicker.step = 1.0
        secondsStep.body.append(ExampleBox.NAME { add(secondsPicker) })
        body.append(secondsStep.root)

        // --- 4. Auto open (date-time-picker-auto-open.ts) -------------------------------------------
        val autoOpen = SectionBlock.NAME { show() }
        dateTimePickerTexts.bind(autoOpen.heading) { textContent = it.autoOpenHeading }
        dateTimePickerTexts.bind(autoOpen.hint) { textContent = it.autoOpenHint }
        val autoPicker = VaadinTagName.dateTimePicker()
        dateTimePickerTexts.bind(autoPicker) { autoPicker.label = it.meetingDateTime }
        autoPicker.autoOpenDisabled = true
        autoOpen.body.append(ExampleBox.NAME { add(autoPicker) })
        body.append(autoOpen.root)

        // --- 5. Validation (date-time-picker-validation.ts) -----------------------------------------
        val validation = SectionBlock.NAME { show() }
        dateTimePickerTexts.bind(validation.heading) { textContent = it.validationHeading }
        dateTimePickerTexts.bind(validation.hint) { textContent = it.validationHint }
        dateTimePickerTexts.bind(validatedPicker) { validatedPicker.label = it.appointmentDateTime }
        dateTimePickerTexts.bind(validatedPicker) { validatedPicker.helperText = it.within60Days }
        validatedPicker.required = true
        validatedPicker.min = "${formatISODate(todayDate)}T00:00:00"
        validatedPicker.max = "${formatISODate(addDays(todayDate, 60))}T00:00:00"
        validatedPicker.listen(DateTimePickerEvents.validated) {
            val state = innerPickerState(validatedPicker)
            val hasBadInput =
                (state[0].isEmpty() && state[1].isNotEmpty()) || (state[2].isEmpty() && state[3].isNotEmpty())
            val hasIncompleteInput = state[0].isNotEmpty() != state[2].isNotEmpty()
            val which =
                when {
                    hasBadInput -> ValidationMessage.BAD_INPUT
                    hasIncompleteInput -> ValidationMessage.INCOMPLETE
                    validatedPicker.value.isEmpty() -> ValidationMessage.REQUIRED
                    validatedPicker.value < validatedPicker.min -> ValidationMessage.EARLY
                    validatedPicker.value > validatedPicker.max -> ValidationMessage.LATE
                    else -> ValidationMessage.NONE
                }
            validationMessage = which
            validatedPicker.errorMessage = message(dateTimePickerTexts.current, which).takeIf { which != ValidationMessage.NONE } ?: ""
            showReadouts()
        }
        val validateButton = VaadinTagName.button()
        dateTimePickerTexts.bind(validateButton) { textContent = it.validate }
        validateButton.clickEvent.addHandler { validatedPicker.validate() }
        validation.body.append(
            ExampleBox.NAME { add(Col.NAME { add(validatedPicker, Row.NAME { add(validateButton, validatedError.root) }) }) },
        )
        body.append(validation.root)

        // --- 6. Custom validation (date-time-picker-custom-validation.ts) ---------------------------
        val customValidation = SectionBlock.NAME { show() }
        dateTimePickerTexts.bind(customValidation.heading) { textContent = it.customHeading }
        dateTimePickerTexts.bind(customValidation.hint) { textContent = it.customHint }
        dateTimePickerTexts.bind(customPicker) { customPicker.label = it.appointmentDateTime }
        dateTimePickerTexts.bind(customPicker) { customPicker.helperText = it.openingHours }
        customPicker.step = 1800.0
        customPicker.listen(DateTimePickerEvents.validated) {
            val iso = customPicker.value
            val separator = iso.indexOf('T')
            val date = if (separator > 0) parseDate(iso.substring(0, separator)) else null
            val time = if (separator > 0) iso.substring(separator + 1) else ""
            val weekdayOk = date != null && !isWeekend(date)
            val timeOk = (time >= "08:00" && time <= "12:00") || (time >= "13:00" && time <= "16:00")
            val valid = weekdayOk && timeOk
            customPicker.errorMessage = if (valid) "" else dateTimePickerTexts.current.notAvailable
            customPicker.invalid = !valid
            customValid = valid
            showReadouts()
        }
        val customValidate = VaadinTagName.button()
        dateTimePickerTexts.bind(customValidate) { textContent = it.validate }
        customValidate.clickEvent.addHandler { customPicker.validate() }
        customValidation.body.append(
            ExampleBox.NAME { add(Col.NAME { add(customPicker, Row.NAME { add(customValidate, customError.root) }) }) },
        )
        body.append(customValidation.root)

        // --- 7. Week numbers (date-time-picker-week-numbers.ts) -------------------------------------
        val weekNumbers = SectionBlock.NAME { show() }
        dateTimePickerTexts.bind(weekNumbers.heading) { textContent = it.weekNumbersHeading }
        dateTimePickerTexts.bind(weekNumbers.hint) { textContent = it.weekNumbersHint }
        val weekPicker = VaadinTagName.dateTimePicker()
        dateTimePickerTexts.bind(weekPicker) { weekPicker.label = it.meetingDateTime }
        weekPicker.showWeekNumbers = true
        weekPicker.i18nProperty = unsafeJso<DateTimePickerI18n> { firstDayOfWeek = 1.0 }
        weekNumbers.body.append(ExampleBox.NAME { add(weekPicker) })
        body.append(weekNumbers.root)

        // --- 8. Initial position (date-time-picker-initial-position.ts) -----------------------------
        val initial = SectionBlock.NAME { show() }
        dateTimePickerTexts.bind(initial.heading) { textContent = it.initialHeading }
        dateTimePickerTexts.bind(initial.hint) { textContent = it.initialHint }
        val initialIso = formatISODate(firstDayOfNextMonth(todayDate))
        val initialPicker = VaadinTagName.dateTimePicker()
        dateTimePickerTexts.bind(initialPicker) { initialPicker.label = it.meetingDateTime }
        initialPicker.initialPosition = initialIso
        initial.body.append(ExampleBox.NAME { add(Col.NAME { add(initialPicker, Readout("initialPosition = $initialIso").root) }) })
        body.append(initial.root)

        // --- 9. Default time (date-time-picker-default-time.ts) -------------------------------------
        val defaultTimeSection = SectionBlock.NAME { show() }
        dateTimePickerTexts.bind(defaultTimeSection.heading) { textContent = it.defaultTimeHeading }
        dateTimePickerTexts.bind(defaultTimeSection.hint) { textContent = it.defaultTimeHint }
        val defaultTimePicker = VaadinTagName.dateTimePicker()
        dateTimePickerTexts.bind(defaultTimePicker) { defaultTimePicker.label = it.appointment }
        defaultTimePicker.defaultTime = "09:00"
        defaultTimeSection.body.append(ExampleBox.NAME { add(defaultTimePicker) })
        body.append(defaultTimeSection.root)

        // --- 10. Internationalization (date-time-picker-internationalization.ts) --------------------
        val localization = SectionBlock.NAME { show() }
        dateTimePickerTexts.bind(localization.heading) { textContent = it.localizationHeading }
        dateTimePickerTexts.bind(localization.hint) { textContent = it.localizationHint }
        val germanPicker = VaadinTagName.dateTimePicker {
            label = "Sitzungsdatum"
            i18nProperty =
                unsafeJso<DateTimePickerI18n> {
                    monthNames =
                        arrayOf(
                            "Januar",
                            "Februar",
                            "März",
                            "April",
                            "Mai",
                            "Juni",
                            "Juli",
                            "August",
                            "September",
                            "Oktober",
                            "November",
                            "Dezember",
                        )
                    weekdays =
                        arrayOf("Sonntag", "Montag", "Dienstag", "Mittwoch", "Donnerstag", "Freitag", "Samstag")
                    weekdaysShort = arrayOf("So", "Mo", "Di", "Mi", "Do", "Fr", "Sa")
                    today = "Heute"
                    cancel = "Abbrechen"
                    dateLabel = "datum"
                    timeLabel = "zeit"
                }
        }
        val germanCaption = HtmlTagName.p()
        dateTimePickerTexts.bind(germanCaption) { germanCaption.textContent = it.germanCaption }
        localization.body.append(ExampleBox.NAME { add(Col.NAME { add(germanCaption, germanPicker) }) })
        body.append(localization.root)

        // --- 11. Basic features (date-time-picker-basic-features.ts) --------------------------------
        val basics = SectionBlock.NAME { show() }
        dateTimePickerTexts.bind(basics.heading) { textContent = it.basicsHeading }
        dateTimePickerTexts.bind(basics.hint) { textContent = it.basicsHint }
        val featuredPicker = VaadinTagName.dateTimePicker()
        dateTimePickerTexts.bind(featuredPicker) { featuredPicker.label = it.label }
        dateTimePickerTexts.bind(featuredPicker) { featuredPicker.helperText = it.helperText }
        dateTimePickerTexts.bind(featuredPicker) { featuredPicker.datePlaceholder = it.dateWord }
        dateTimePickerTexts.bind(featuredPicker) { featuredPicker.timePlaceholder = it.timeWord }
        val tooltip = VaadinTagName.tooltip { slot = DateTimePickerSlots.tooltip }
        dateTimePickerTexts.bind(tooltip) { tooltip.text = it.tooltipText }
        featuredPicker.append(tooltip)
        basics.body.append(ExampleBox.NAME { add(featuredPicker) })
        body.append(basics.root)

        // --- 12. Read-only and disabled (date-time-picker-readonly-and-disabled.ts) -----------------
        val states = SectionBlock.NAME { show() }
        dateTimePickerTexts.bind(states.heading) { textContent = it.statesHeading }
        dateTimePickerTexts.bind(states.hint) { textContent = it.statesHint }
        val statesLayout = VaadinTagName.formLayout {
            autoResponsive = true
            columnWidth = "20rem"
        }
        val readOnlyPicker = VaadinTagName.dateTimePicker()
        dateTimePickerTexts.bind(readOnlyPicker) { readOnlyPicker.label = it.readOnly }
        readOnlyPicker.value = "2020-06-12T12:30"
        readOnlyPicker.readonly = true
        val disabledPicker = VaadinTagName.dateTimePicker()
        dateTimePickerTexts.bind(disabledPicker) { disabledPicker.label = it.disabled }
        disabledPicker.disabled = true
        statesLayout.append(readOnlyPicker, disabledPicker)
        states.body.append(ExampleBox.NAME { add(statesLayout) })
        body.append(states.root)

        // --- 13. Date time range (date-time-picker-range.ts) ----------------------------------------
        val range = SectionBlock.NAME { show() }
        dateTimePickerTexts.bind(range.heading) { textContent = it.rangeHeading }
        dateTimePickerTexts.bind(range.hint) { textContent = it.rangeHint }
        val rangeLayout = VaadinTagName.formLayout {
            autoResponsive = true
            columnWidth = "20rem"
        }
        val startPicker = VaadinTagName.dateTimePicker()
        dateTimePickerTexts.bind(startPicker) { startPicker.label = it.startDateTime }
        startPicker.value = "2020-08-25T20:00"
        val endPicker = VaadinTagName.dateTimePicker()
        dateTimePickerTexts.bind(endPicker) { endPicker.label = it.endDateTime }
        endPicker.value = "2020-09-01T20:00"
        endPicker.min = "2020-08-25T20:00"
        rangeLayout.append(startPicker, endPicker)
        startValue = startPicker.value
        endValue = endPicker.value
        startPicker.listen(DateTimePickerEvents.valueChanged) {
            endPicker.min = startPicker.value
            startValue = startPicker.value
            showReadouts()
        }
        endPicker.listen(DateTimePickerEvents.valueChanged) {
            endValue = endPicker.value
            showReadouts()
        }
        range.body.append(ExampleBox.NAME { add(Col.NAME { add(rangeLayout, rangeValue.root) }) })
        body.append(range.root)

        // --- 14. Input format (date-time-picker-input-format.ts) ------------------------------------
        val inputFormat = SectionBlock.NAME { show() }
        dateTimePickerTexts.bind(inputFormat.heading) { textContent = it.inputFormatHeading }
        dateTimePickerTexts.bind(inputFormat.hint) { textContent = it.inputFormatHint }
        val inputFormatPicker = VaadinTagName.dateTimePicker()
        dateTimePickerTexts.bind(inputFormatPicker) { inputFormatPicker.label = it.selectDateTime }
        dateTimePickerTexts.bind(inputFormatPicker) { inputFormatPicker.helperText = it.formatHint }
        dateTimePickerTexts.bind(inputFormatPicker) { inputFormatPicker.datePlaceholder = it.dateWord }
        dateTimePickerTexts.bind(inputFormatPicker) { inputFormatPicker.timePlaceholder = it.timeWord }
        inputFormatPicker.i18nProperty =
            unsafeJso<DateTimePickerI18n> {
                formatDate = { parts -> formatDayMonthYear(parts) }
                parseDate = { text -> parseDayMonthYear(text) }
            }
        inputFormat.body.append(ExampleBox.NAME { add(inputFormatPicker) })
        body.append(inputFormat.root)

        // --- 15. Styles (date-time-picker-styles.ts) ------------------------------------------------
        val styles = SectionBlock.NAME { show() }
        dateTimePickerTexts.bind(styles.heading) { textContent = it.stylesHeading }
        dateTimePickerTexts.bind(styles.hint) { textContent = it.stylesHint }
        val styledPicker = VaadinTagName.dateTimePicker()
        dateTimePickerTexts.bind(styledPicker) { styledPicker.label = it.label }
        dateTimePickerTexts.bind(styledPicker) { styledPicker.helperText = it.helperText }
        styledPicker.value = "2020-06-12T12:30"
        styledPicker.addTheme(DateTimePickerVariants.alignRight, DateTimePickerVariants.small, DateTimePickerVariants.helperAbove)
        styles.body.append(ExampleBox.NAME { add(styledPicker) })
        body.append(styles.root)

        dateTimePickerTexts.bind(this) { showCopy(it) }
    }

    /** Writes the page's copy into the nodes that are not bound one by one. */
    private fun showCopy(copy: DateTimePickerTexts) {
        val meta = ENTRY.meta
        setTitle(meta.titleFor(copy.i18nLang))
        setSummary(meta.summaryFor(copy.i18nLang))

        showReadouts()
        // The error message the picker shows is its own property, so it moves with the language too.
        validatedPicker.errorMessage =
            message(dateTimePickerTexts.current, validationMessage).takeIf { validationMessage != ValidationMessage.NONE } ?: ""
        if (customValid == false) customPicker.errorMessage = dateTimePickerTexts.current.notAvailable
    }

    companion object : DateTimePickerPageDefaultReference() {
        val ENTRY: CatalogEntry =
            CatalogEntry(
                id = "date-time-picker",
                group = Groups.PICKERS,
                meta =
                    PageMeta(
                        title = bi("Date Time Picker", "Date Time Picker"),
                        summary =
                            bi(
                                "日期 + 时间组合输入，值是 ISO 日期时间字符串。",
                                "Combined date and time input; the value is an ISO date-time string.",
                            ),
                        docsUrl = "${Catalog.DOCS_BASE}/date-time-picker",
                        sourcePath = "pages/pickers/DateTimePickerPage.kt",
                    ),
                kitPage = { DateTimePickerPage.NAME() },
            )

        // ---------------------------------------------------------------------------------------------
        // Date time picker
        // ---------------------------------------------------------------------------------------------

        private val english: DateTimePickerTexts =
            DateTimePickerTexts(
                i18nLang = Langs.EN,
                basicHeading = "Basic usage",
                basicHint = "value is a YYYY-MM-DDTHH:mm string; the date and time parts have their own " +
                    "placeholders and the field is only complete when both are filled.",
                meetingDateTime = "Meeting date and time",
                dateWord = "Date",
                timeWord = "Time",
                currentValuePrefix = "Current value: ",
                empty = "(empty)",
                minutesHeading = "Minutes step",
                minutesHint = "step applies to the time part in seconds; 1800 means 30-minute increments.",
                secondsHeading = "Seconds step",
                secondsHint = "With step = 1 the time part is accurate to the second.",
                messageReceived = "Message received",
                autoOpenHeading = "Auto open",
                autoOpenHint = "autoOpenDisabled turns off automatic opening for both the date and the time " +
                    "dropdown; the user clicks the toggle buttons instead.",
                validationHeading = "Validation",
                validationHint = "required and min / max are checked by validate(); the validated handler inspects " +
                    "the raw date and time input to tell an invalid format from a missing part, a required field " +
                    "and a too early / too late value.",
                appointmentDateTime = "Appointment date and time",
                within60Days = "Must be within 60 days from today",
                errorPrefix = "Error message: ",
                none = "(none)",
                badInput = "Invalid date or time",
                incompleteInput = "Missing date or time",
                required = "Field is required",
                tooEarly = "Too early, choose another date and time",
                tooLate = "Too late, choose another date and time",
                validate = "Validate",
                customHeading = "Custom validation",
                customHint = "The docs example uses two Binder validators for the weekday and the business " +
                    "hours; this page checks the date part and the time part in one validation.",
                openingHours = "Open Mondays-Fridays, 8:00-12:00, 13:00-16:00",
                notAvailable = "The selected day of week or time is not available",
                weekNumbersHeading = "Week numbers",
                weekNumbersHint = "showWeekNumbers applies to the calendar of the date part and needs " +
                    "i18n.firstDayOfWeek = 1.",
                initialHeading = "Initial position",
                initialHint = "initialPosition sets the day the calendar opens on when there is no value; here it " +
                    "points at the first day of the next month.",
                defaultTimeHeading = "Default time",
                defaultTimeHint = "defaultTime fills in the time when the user commits a date while the time part " +
                    "is empty; programmatic values never trigger it.",
                appointment = "Appointment",
                localizationHeading = "Internationalization",
                localizationHint = "i18n localizes both the date and the time part; dateLabel / timeLabel are the " +
                    "accessible labels of the two sub-fields.",
                germanCaption = "German (Deutsch)",
                basicsHeading = "Basic features",
                basicsHint = "helperText, datePlaceholder and timePlaceholder describe the two parts; the tooltip " +
                    "slot adds a hover description.",
                label = "Label",
                helperText = "Helper text",
                tooltipText = "Tooltip text",
                statesHeading = "Read-only and disabled",
                statesHint = "readonly shows the value without allowing edits; disabled turns off all interaction. " +
                    "Both fields sit in an auto-responsive form layout.",
                readOnly = "Read-only",
                disabled = "Disabled",
                rangeHeading = "Date-time range",
                rangeHint = "The end field's min follows the start value, and the start value is mirrored in the " +
                    "read-out; the layout is the auto-responsive form layout.",
                startDateTime = "Start date and time",
                endDateTime = "End date and time",
                startPrefix = "Start: ",
                endPrefix = " · End: ",
                inputFormatHeading = "Input format",
                inputFormatHint = "i18n switches the date to dd/MM/yyyy; the placeholders and the helper text are " +
                    "adjusted accordingly so each part shows its own format.",
                selectDateTime = "Select date and time",
                formatHint = "Format: DD/MM/YYYY and HH:MM",
                stylesHeading = "Style variants",
                stylesHint = "align-right, small and helper-above-field apply to the date-time picker as well.",
                startReadout = { start, end -> "Start: $start · End: $end" },
            )
        private val chinese: DateTimePickerTexts =
            DateTimePickerTexts(
                i18nLang = Langs.ZH_HANS,
                basicHeading = "基本用法",
                basicHint = "value 是 YYYY-MM-DDTHH:mm 字符串；日期与时间两段分别有自己的占位符，只有两段都填好才算完整。",
                meetingDateTime = "会议日期与时间",
                dateWord = "日期",
                timeWord = "时间",
                currentValuePrefix = "当前值：",
                empty = "（空）",
                minutesHeading = "分钟步进",
                minutesHint = "step 以秒为单位作用在时间部分，1800 表示每 30 分钟一档。",
                secondsHeading = "秒级步进",
                secondsHint = "step = 1 时时间部分精确到秒。",
                messageReceived = "消息接收时间",
                autoOpenHeading = "自动展开",
                autoOpenHint = "autoOpenDisabled 同时关闭日期与时间两个下拉的自动展开，用户需要点击各自的切换按钮。",
                validationHeading = "校验",
                validationHint = "required 与 min / max 由 validate() 检查；validated 里分别检查日期和时间的原始输入，" +
                    "给出「格式错误」「缺少一段」「必填」「过早 / 过晚」这几种消息。",
                appointmentDateTime = "预约日期与时间",
                within60Days = "必须在今天起 60 天内",
                errorPrefix = "错误信息：",
                none = "（无）",
                badInput = "日期或时间格式不正确",
                incompleteInput = "日期或时间不完整",
                required = "此项为必填项",
                tooEarly = "时间过早，请另选一个日期和时间",
                tooLate = "时间过晚，请另选一个日期和时间",
                validate = "校验",
                customHeading = "自定义校验",
                customHint = "文档示例用两个 Binder 验证器限制工作日与营业时间；这里在同一次校验里判断日期部分和时间部分。",
                openingHours = "开放时间：周一至周五，8:00-12:00、13:00-16:00",
                notAvailable = "所选星期或时间不可用",
                weekNumbersHeading = "周数",
                weekNumbersHint = "showWeekNumbers 作用于日期部分的日历，需要 i18n.firstDayOfWeek = 1。",
                initialHeading = "初始月份",
                initialHint = "initialPosition 指定没有值时日历打开到的日期：这里定位到下个月的第一天。",
                defaultTimeHeading = "默认时间",
                defaultTimeHint = "defaultTime 在用户只提交日期、时间部分还空着时补上时间；程序化赋值不会触发。",
                appointment = "预约",
                localizationHeading = "本地化",
                localizationHint = "日期和时间两段的文案一起由 i18n 提供；dateLabel / timeLabel 是两个子字段的无障碍标签。",
                germanCaption = "德语（Deutsch）",
                basicsHeading = "基本特性",
                basicsHint = "helperText、datePlaceholder 与 timePlaceholder 描述两段输入；tooltip 插槽提供悬停说明。",
                label = "标签",
                helperText = "辅助文本",
                tooltipText = "提示文本",
                statesHeading = "只读与禁用",
                statesHint = "readonly 显示值但不能编辑；disabled 关闭全部交互。两个字段放在自适应表单布局里。",
                readOnly = "只读",
                disabled = "禁用",
                rangeHeading = "日期时间区间",
                rangeHint = "结束时间的 min 跟随开始时间，开始时间的值也写回来显示；布局使用自动列宽的表单布局。",
                startDateTime = "开始日期与时间",
                endDateTime = "结束日期与时间",
                startPrefix = "开始：",
                endPrefix = " · 结束：",
                inputFormatHeading = "输入格式提示",
                inputFormatHint = "用 i18n 把日期改成 dd/MM/yyyy 并同步调整占位符与辅助文本，日期、时间两段各自提示自己的格式。",
                selectDateTime = "选择日期与时间",
                formatHint = "格式：DD/MM/YYYY 和 HH:MM",
                stylesHeading = "样式变体",
                stylesHint = "align-right、small 与 helper-above-field 同样适用于日期时间选择器。",
                startReadout = { start, end -> "开始：$start · 结束：$end" },
            )
        private val dateTimePickerTexts: Translations<DateTimePickerTexts> = Translations(
            english,
            chinese,
        )
        private fun firstDayOfNextMonth(date: Date): Date =
            createDate(date.getFullYear().toDouble(), date.getMonth().toDouble() + 1, 1.0)
        /** Formats date parts as `dd/MM/yyyy`, the custom format of the input-format example. */
        private fun formatDayMonthYear(parts: DatePickerDate): String =
            "${pad2(parts.day.toInt())}/${pad2(parts.month.toInt() + 1)}/${parts.year.toInt()}"
        /** Parses `dd/MM/yyyy`. */
        private fun parseDayMonthYear(text: String): DatePickerDate? {
            val pieces = text.trim().split("/")
            if (pieces.size != 3) return null
            val day = pieces[0].toIntOrNull() ?: return null
            val month = pieces[1].toIntOrNull() ?: return null
            val year = pieces[2].toIntOrNull() ?: return null
            return numericDate(year, month, day)
        }
        /**
         * Reads `[dateValue, dateText, timeValue, timeText]` from the inner pickers of a
         * date-time-picker. The wrapper exposes neither the slotted pickers nor their `inputElement`, so the
         * four strings travel back in one joined string.
         */
        private fun innerPickerState(picker: HTMLElement): List<String> {
            val joined =
                js(
                    "(picker) => {" +
                        " const date = picker.querySelector('[slot=date-picker]');" +
                        " const time = picker.querySelector('[slot=time-picker]');" +
                        " const dateInput = date && date.inputElement ? date.inputElement : null;" +
                        " const timeInput = time && time.inputElement ? time.inputElement : null;" +
                        " return [" +
                        "   date ? date.value : ''," +
                        "   dateInput ? dateInput.value : ''," +
                        "   time ? time.value : ''," +
                        "   timeInput ? timeInput.value : ''" +
                        " ].join('\\u0001');" +
                        "}",
                )(picker) as String
            return joined.split('\u0001')
        }
    }
}
