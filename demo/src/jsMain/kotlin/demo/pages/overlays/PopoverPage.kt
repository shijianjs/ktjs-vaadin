package demo.pages.overlays

import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.demo.page.Row
import io.github.shijianjs.ktjs.demo.page.Col
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.vaadin.horizontallayout.HorizontalLayoutSlots
import io.github.shijianjs.ktjs.vaadin.tabsheet.TabSheetSlots
import io.github.shijianjs.ktjs.vaadin.textfield.TextFieldSlots
import web.aria.AriaRole
import web.aria.menu
import web.aria.menuitem
import web.cssom.JustifyContent
import web.cssom.None
import web.cssom.block
import web.cssom.center
import web.cssom.constants.none
import web.cssom.flex
import web.cssom.flexStart
import web.cssom.none
import web.cssom.pct
import web.cssom.rem
import web.cssom.spaceBetween
import web.html.HtmlTagName
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.vaadin.themablemixin.addTheme
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.demo.marker.dataTestAttr
import demo.CatalogEntry
import demo.Catalog
import demo.Groups
import demo.bi
import demo.pages.fixtures.people
import demo.pages.fixtures.personItems
import demo.ui.PageFrame
import demo.ui.PageMeta
import demo.ui.RecordedLog
import demo.ui.jsArray
import demo.ui.listen
import io.github.shijianjs.ktjs.dom.element.inlineStyle
import io.github.shijianjs.ktjs.vaadin.VaadinSharedCustomProperties
import web.cssom.AlignItems
import web.cssom.Display
import web.cssom.Padding
import web.cssom.px
import web.cssom.functions.`var`
import js.objects.unsafeJso
import kotlin.js.Date
import kotlin.js.JsAny
import kotlin.js.unsafeCast
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.checkboxgroup.CheckboxGroupEvents
import io.github.shijianjs.ktjs.vaadin.datepicker.DatePickerEvents
import io.github.shijianjs.ktjs.vaadin.grid.GridColumnElement
import io.github.shijianjs.ktjs.vaadin.messagelist.MessageListItem
import io.github.shijianjs.ktjs.vaadin.popover.PopoverEvents
import io.github.shijianjs.ktjs.vaadin.popover.PopoverTriggers
import io.github.shijianjs.ktjs.vaadin.select.SelectEvents
import io.github.shijianjs.ktjs.vaadin.select.SelectItemData
import web.dom.ElementId
import web.dom.clickEvent
import web.events.addHandler
import io.github.shijianjs.ktjs.vaadin.button.ButtonVariants
import io.github.shijianjs.ktjs.vaadin.checkboxgroup.CheckboxGroupVariants
import io.github.shijianjs.ktjs.vaadin.popover.PopoverVariants
import io.github.shijianjs.ktjs.vaadin.tabsheet.TabSheetVariants

internal class PopoverPage : DemoPage() {

    private val frame = PageFrame(ENTRY)

    private val log = RecordedLog<Boolean>(4)

    private val basicPopover = VaadinTagName.popover()

    private val positionPopover = VaadinTagName.popover()

    private val positionSelect = VaadinTagName.select()

    private val arrowPopover = VaadinTagName.popover { addTheme(PopoverVariants.arrow) }

    private val arrowMessage = HtmlTagName.div()

    private val modalPopover = VaadinTagName.popover()

    private val discountField = VaadinTagName.textField()

    private val applyButton = VaadinTagName.button()

    private val discountButton = VaadinTagName.button()

    private val openModalButton = VaadinTagName.button().addTheme(ButtonVariants.tertiary)

    private val cvvField = VaadinTagName.integerField { label = "CVV" }

    private val cvvPopover = VaadinTagName.popover { addTheme(PopoverVariants.arrow) }

    private val rangeInput = VaadinTagName.textField { readonly = true }

    private val presets = VaadinTagName.select()

    private val fromPicker = VaadinTagName.datePicker()

    private val toPicker = VaadinTagName.datePicker()

    private val rangePopover = VaadinTagName.popover()

    private val unreadList = VaadinTagName.messageList()

    private val allList = VaadinTagName.messageList()

    private val markAllRead = VaadinTagName.button().addTheme(ButtonVariants.small)

    private val panelHeadingNode = HtmlTagName.h4()

    private val unreadTab = VaadinTagName.tab { id = ElementId("unread-tab") }

    private val allTab = VaadinTagName.tab { id = ElementId("all-tab") }

    private val userPopover = VaadinTagName.popover { addTheme(PopoverVariants.noPadding) }

    private val avatarButton = VaadinTagName.button().addTheme(ButtonVariants.icon, ButtonVariants.tertiary)

    private val menuLinks = Col.NAME { }

    private val columnsPopover = VaadinTagName.popover()

    private val columnGroup = VaadinTagName.checkboxGroup { addTheme(CheckboxGroupVariants.vertical) }

    private val columnHeaders =
        mutableListOf<Triple<GridColumnElement, (PopoverTexts) -> String, (PopoverTexts) -> String>>()

    private val columnsButton = VaadinTagName.button().addTheme(ButtonVariants.icon, ButtonVariants.tertiary)

    private val configureColumns = HtmlTagName.strong()

    private val showAllButton = VaadinTagName.button().addTheme(ButtonVariants.small)

    private val resetButton = VaadinTagName.button().addTheme(ButtonVariants.small)

    init {
        frame.mount(this)

        val basic = SectionBlock.NAME { show() }
        popoverTexts.bind(basic.heading) { textContent = it.basicHeading }
        popoverTexts.bind(basic.hint) { textContent = it.basicHint }
        val trigger = VaadinTagName.button().addTheme(ButtonVariants.primary)
        popoverTexts.bind(trigger) { textContent = it.clickToOpen }
        trigger.id = ElementId("popover-trigger")
        trigger.dataTestAttr.value = "popover-trigger"
        basicPopover.`for` = "popover-trigger"
        val overlayHeading = HtmlTagName.h3()
        popoverTexts.bind(overlayHeading) { overlayHeading.textContent = it.overlayContent }
        val overlayText = HtmlTagName.p()
        popoverTexts.bind(overlayText) { overlayText.textContent = it.anyDom }
        basicPopover.append(Col.NAME { add(overlayHeading, overlayText) })
        basicPopover.listen(PopoverEvents.openedChanged) {
            log.add(basicPopover.opened) { opened -> popoverTexts.current.openedLine(opened) }
        }
        basic.body.append(ExampleBox.NAME { add(Col.NAME { add(Row.NAME { add(trigger, basicPopover) }, log.root) }) })
        body.append(basic.root)

        val positioning = SectionBlock.NAME { show() }
        popoverTexts.bind(positioning.heading) { textContent = it.positionHeading }
        popoverTexts.bind(positioning.hint) { textContent = it.positionHint }
        val positionTarget = VaadinTagName.button().addTheme(ButtonVariants.primary)
        popoverTexts.bind(positionTarget) { textContent = it.open }
        positionTarget.id = ElementId("popover-position-target")
        popoverTexts.bind(positionSelect) { positionSelect.label = it.position }
        positionSelect.value = "bottom"
        positionPopover.`for` = "popover-position-target"
        positionPopover.position = "bottom"
        val positionContent = HtmlTagName.p()
        popoverTexts.bind(positionContent) { positionContent.textContent = it.popoverContent }
        positionPopover.append(positionContent)
        positionSelect.listen(SelectEvents.change) {
            positionPopover.position = positionSelect.value
        }
        positioning.body.append(
            ExampleBox.NAME { add(Col.NAME { add(Row.NAME { add(positionTarget, positionSelect) }.apply { inlineStyle.alignItems = AlignItems.flexStart }, positionPopover) }) },
        )
        body.append(positioning.root)

        val arrow = SectionBlock.NAME { show() }
        popoverTexts.bind(arrow.heading) { textContent = it.arrowHeading }
        popoverTexts.bind(arrow.hint) { textContent = it.arrowHint }
        val bell = newIconButton("lumo:bell")
        popoverTexts.bind(bell) { bell.ariaLabel = it.notifications }
        bell.id = ElementId("popover-arrow-trigger")
        arrowPopover.`for` = "popover-arrow-trigger"
        popoverTexts.bind(arrowMessage) { arrowMessage.textContent = it.noNotifications }
        arrowPopover.append(arrowMessage)
        arrow.body.append(ExampleBox.NAME { add(Row.NAME { add(bell, arrowPopover) }) })
        body.append(arrow.root)

        val modal = SectionBlock.NAME { show() }
        popoverTexts.bind(modal.heading) { textContent = it.modalHeading }
        popoverTexts.bind(modal.hint) { textContent = it.modalHint }
        popoverTexts.bind(discountButton) { textContent = it.discount }
        discountButton.id = ElementId("popover-modal-trigger")
        modalPopover.`for` = "popover-modal-trigger"
        modalPopover.modal = true
        modalPopover.withBackdrop = true
        popoverTexts.bind(discountField) { discountField.label = it.discountCode }
        popoverTexts.bind(applyButton) { textContent = it.apply }
        applyButton.clickEvent.addHandler { modalPopover.opened = false }
        modalPopover.append(Col.NAME { add(discountField, applyButton) })
        popoverTexts.bind(openModalButton) { textContent = it.openModal }
        openModalButton.clickEvent.addHandler { modalPopover.opened = true }
        modal.body.append(ExampleBox.NAME { add(Col.NAME { add(Row.NAME { add(discountButton, modalPopover) }, openModalButton) }) })
        body.append(modal.root)

        val interactive = SectionBlock.NAME { show() }
        popoverTexts.bind(interactive.heading) { textContent = it.interactiveHeading }
        popoverTexts.bind(interactive.hint) { textContent = it.interactiveHint }
        cvvField.id = ElementId("popover-cvv-field")
        cvvField.inlineStyle.width = 6.rem
        cvvPopover.`for` = "popover-cvv-field"
        cvvPopover.trigger = arrayOf(PopoverTriggers.hover, PopoverTriggers.focus)
        cvvPopover.position = "top"
        val cvvTitle = HtmlTagName.h3().apply { inlineStyle.fontSize = 1.rem }
        popoverTexts.bind(cvvTitle) { cvvTitle.textContent = it.cvvHeading }
        val cvvText = HtmlTagName.p().apply { inlineStyle.maxWidth = 20.rem }
        popoverTexts.bind(cvvText) { cvvText.textContent = it.cvvText }
        val cvvAnchor = HtmlTagName.a { textContent = ""; href = "https://www.cvvnumber.com/cvv.html" }
        popoverTexts.bind(cvvAnchor) { cvvAnchor.textContent = it.cvvLink }
        cvvPopover.append(cvvTitle, cvvText, cvvAnchor)
        interactive.body.append(ExampleBox.NAME { add(cvvField) })
        interactive.body.append(cvvPopover)
        body.append(interactive.root)

        val rangeField = SectionBlock.NAME { show() }
        popoverTexts.bind(rangeField.heading) { textContent = it.rangeHeading }
        popoverTexts.bind(rangeField.hint) { textContent = it.rangeHint }
        popoverTexts.bind(rangeInput) { rangeInput.label = it.searchRange }
        rangeInput.id = ElementId("popover-range-field")
        rangeInput.inlineStyle.width = 340.px
        rangeInput.append(VaadinTagName.icon { icon = "lumo:dropdown" }.also { it.slot = TextFieldSlots.suffix })
        popoverTexts.bind(presets) { presets.label = it.commonRanges }
        popoverTexts.bind(presets) { presets.placeholder = it.selectPreset }
        presets.inlineStyle.width = 100.pct
        popoverTexts.bind(fromPicker) { fromPicker.label = it.from }
        fromPicker.inlineStyle.width = 150.px
        popoverTexts.bind(toPicker) { toPicker.label = it.to }
        toPicker.inlineStyle.width = 150.px
        rangePopover.`for` = "popover-range-field"
        rangePopover.modal = true
        rangePopover.position = "bottom-start"
        rangePopover.width = "340px"
        popoverTexts.bind(rangePopover) { rangePopover.ariaLabel = it.rangeAria }
        rangePopover.append(
            Col.NAME { add(presets, Row.NAME { add(fromPicker, HtmlTagName.div { textContent = "−" }, toPicker) }) },
        )
        rangeInput.listen(KEY_DOWN) { event ->
            if (event.key == "ArrowDown") rangePopover.opened = true
        }
        presets.listen(SelectEvents.change) {
            val today = Date()
            val from =
                when (presets.value) {
                    "last-week" -> Date(today.getTime() - 7 * MILLIS_PER_DAY)
                    "last-month" -> Date(today.getFullYear(), today.getMonth() - 1, today.getDate())
                    "year-to-date" -> Date(today.getFullYear(), 0, 1)
                    "last-year" -> Date(today.getFullYear() - 1, today.getMonth(), today.getDate())
                    "past-5-years" -> Date(today.getFullYear() - 5, today.getMonth(), today.getDate())
                    else -> Date(today.getTime())
                }
            fromPicker.value = isoDate(from)
            toPicker.value = isoDate(today)
            rangeInput.value = "${isoDate(from)} − ${isoDate(today)}"
            rangePopover.opened = false
        }
        fromPicker.listen(DatePickerEvents.change) {
            presets.value = ""
            rangeInput.value = "${fromPicker.value} − ${toPicker.value}"
        }
        toPicker.listen(DatePickerEvents.change) {
            presets.value = ""
            rangeInput.value = "${fromPicker.value} − ${toPicker.value}"
        }
        rangeField.body.append(ExampleBox.NAME { add(Col.NAME { add(rangeInput, rangePopover) }) })
        body.append(rangeField.root)

        val panel = SectionBlock.NAME { show() }
        popoverTexts.bind(panel.heading) { textContent = it.panelHeading }
        popoverTexts.bind(panel.hint) { textContent = it.panelHint }
        val notificationBell = newIconButton("lumo:bell")
        popoverTexts.bind(notificationBell) { notificationBell.ariaLabel = it.notifications }
        notificationBell.id = ElementId("popover-notifications-trigger")
        val notificationsPopover = VaadinTagName.popover { addTheme(PopoverVariants.arrow, PopoverVariants.noPadding) }
        notificationsPopover.`for` = "popover-notifications-trigger"
        notificationsPopover.modal = true
        notificationsPopover.width = "300px"
        notificationsPopover.position = "bottom"
        popoverTexts.bind(markAllRead) { textContent = it.markAllRead }
        markAllRead.clickEvent.addHandler { unreadList.items = emptyArray() }
        popoverTexts.bind(panelHeadingNode) { panelHeadingNode.textContent = it.notifications }
        val panelHeader =
            VaadinTagName.horizontalLayout().apply {
                inlineStyle.alignItems = AlignItems.center
                inlineStyle.padding =
                    Padding(
                        `var`(VaadinSharedCustomProperties.PADDING_L),
                        `var`(VaadinSharedCustomProperties.PADDING_L),
                        `var`(VaadinSharedCustomProperties.PADDING_S),
                    )
                append(panelHeadingNode, markAllRead.also { it.slot = HorizontalLayoutSlots.end })
            }
        popoverTexts.bind(unreadTab) { unreadTab.textContent = it.unread }
        popoverTexts.bind(allTab) { allTab.textContent = it.all }
        val tabs = VaadinTagName.tabs { append(unreadTab, allTab) }
        tabs.slot = TabSheetSlots.tabs
        val tabSheet = VaadinTagName.tabsheet { addTheme(TabSheetVariants.tabsSmall, TabSheetVariants.noPadding, TabSheetVariants.noBorder) }
        tabSheet.append(tabs)
        tabSheet.append(HtmlTagName.div { append(unreadList) }.apply { setAttribute("tab", "unread-tab") })
        tabSheet.append(HtmlTagName.div { append(allList) }.apply { setAttribute("tab", "all-tab") })
        notificationsPopover.append(panelHeader, tabSheet)
        panel.body.append(ExampleBox.NAME { add(Row.NAME { add(notificationBell, notificationsPopover) }) })
        body.append(panel.root)

        val userMenuSection = SectionBlock.NAME { show() }
        popoverTexts.bind(userMenuSection.heading) { textContent = it.userMenuHeading }
        popoverTexts.bind(userMenuSection.hint) { textContent = it.userMenuHint }
        val user = people(1).first()
        avatarButton.inlineStyle.padding = Padding(0.px, 0.px)
        avatarButton.inlineStyle.borderRadius = 50.pct
        avatarButton.append(
            VaadinTagName.avatar { img = user.pictureUrl; name = user.displayName }
                .also { it.tabIndex = -1 },
        )
        avatarButton.id = ElementId("popover-avatar-trigger")
        userPopover.`for` = "popover-avatar-trigger"
        userPopover.modal = true
        userPopover.position = "bottom-end"
        userPopover.role = AriaRole.menu
        popoverTexts.bind(userPopover) { userPopover.ariaLabel = it.userMenu }
        val nickName = "@${user.firstName}${user.lastName}".lowercase()
        val userCard =
            HtmlTagName.div().apply {
                inlineStyle.apply {
                    display = Display.flex
                    alignItems = AlignItems.center
                    columnGap = 8.px
                    padding = 8.px
                }
                append(
                    VaadinTagName.avatar { img = user.pictureUrl; name = user.displayName },
                    HtmlTagName.span { textContent = user.displayName },
                    HtmlTagName.span { textContent = nickName },
                )
            }
        // Menu rows: the anchor fills the popover width and has no underline, so the whole row is the
        // target. The popover itself is a `no-padding` one; the padding lives here.
        fun menuLink(copy: (PopoverTexts) -> String) {
            val anchor = HtmlTagName.a { textContent = ""; href = "#" }.apply {
                role = AriaRole.menuitem
                inlineStyle.display = Display.block
                inlineStyle.padding = Padding(4.px, 16.px)
                inlineStyle.textDecoration = none
            }
            popoverTexts.bind(anchor) { anchor.textContent = copy(it) }
            menuLinks.append(anchor)
        }
        menuLink { it.userProfile }
        menuLink { it.preferences }
        menuLink { it.signOut }
        userPopover.append(Col.NAME { add(userCard, menuLinks) })
        userMenuSection.body.append(ExampleBox.NAME { add(Row.NAME { add(avatarButton, userPopover) }) })
        body.append(userMenuSection.root)

        val columns = SectionBlock.NAME { show() }
        popoverTexts.bind(columns.heading) { textContent = it.columnsHeading }
        popoverTexts.bind(columns.hint) { textContent = it.columnsHint }
        val grid = VaadinTagName.grid()
        grid.items = personItems(people(5))
        grid.allRowsVisible = true
        val columnDefs: List<Pair<String, (PopoverTexts) -> String>> =
            listOf(
                "firstName" to { copy: PopoverTexts -> copy.firstName },
                "lastName" to { copy: PopoverTexts -> copy.lastName },
                "email" to { copy: PopoverTexts -> copy.email },
                "profession" to { copy: PopoverTexts -> copy.profession },
            )
        val columnElements = mutableListOf<Pair<String, GridColumnElement>>()
        columnDefs.forEach { (path, copy) ->
            val column = VaadinTagName.gridColumn { this.path = path }
            popoverTexts.bind(column) { column.header = copy(it) }
            columnElements += path to column
            grid.append(column)
        }
        popoverTexts.bind(columnsButton) { columnsButton.ariaLabel = it.showHideColumns }
        columnsButton.append(VaadinTagName.icon { icon = "vaadin:grid-h" })
        columnsButton.id = ElementId("popover-columns-trigger")
        columnsPopover.`for` = "popover-columns-trigger"
        columnsPopover.modal = true
        columnsPopover.withBackdrop = true
        columnsPopover.position = "bottom-end"
        columnGroup.value = jsArray<String>("""["firstName", "lastName", "email", "profession"]""")
        columnDefs.forEach { (path, copy) ->
            val node = VaadinTagName.checkbox { value = path; checked = true }
            popoverTexts.bind(node) { node.textContent = copy(it) }
            columnGroup.append(node)
        }
        columnGroup.listen(CheckboxGroupEvents.valueChanged) {
            val visible = columnGroup.value.toList()
            columnElements.forEach { (path, column) -> column.hiddenProperty = path !in visible }
        }
        popoverTexts.bind(configureColumns) { configureColumns.textContent = it.configureColumns }
        popoverTexts.bind(showAllButton) { textContent = it.showAll }
        showAllButton.clickEvent.addHandler {
            columnGroup.value = jsArray<String>("""["firstName", "lastName", "email", "profession"]""")
        }
        popoverTexts.bind(resetButton) { textContent = it.reset }
        resetButton.clickEvent.addHandler {
            columnGroup.value = jsArray<String>("""["firstName", "lastName", "email", "profession"]""")
        }
        val columnsActions =
            VaadinTagName.horizontalLayout().apply {
                inlineStyle.justifyContent = JustifyContent.spaceBetween
                inlineStyle.gap = `var`(VaadinSharedCustomProperties.GAP_S)
                append(showAllButton, resetButton)
            }
        columnsPopover.append(Col.NAME { add(configureColumns, columnGroup, columnsActions) })
        columns.body.append(ExampleBox.NAME { add(Col.NAME { add(Col.NAME { add(columnsButton, columnsPopover) }, grid) }) })
        body.append(columns.root)

        popoverTexts.bind(this) { showCopy(it) }
    }

    private fun newIconButton(icon: String): io.github.shijianjs.ktjs.vaadin.button.ButtonElement =
        VaadinTagName.button { textContent = "" }.addTheme(ButtonVariants.icon, ButtonVariants.tertiary).also { node ->
            node.append(VaadinTagName.icon { this.icon = icon })
        }

    /** Writes the page's copy into the nodes that are not bound one by one. */
    private fun showCopy(copy: PopoverTexts) {
        val meta = ENTRY.meta
        setTitle(meta.titleFor(copy.i18nLang))
        setSummary(meta.summaryFor(copy.i18nLang))

        positionSelect.items =
            selectItems(
                """
                [
                  {"label": "Top Start", "value": "top-start"},
                  {"label": "Top", "value": "top"},
                  {"label": "Top End", "value": "top-end"},
                  {"label": "Bottom Start", "value": "bottom-start"},
                  {"label": "Bottom", "value": "bottom"},
                  {"label": "Bottom End", "value": "bottom-end"},
                  {"label": "Start Top", "value": "start-top"},
                  {"label": "Start", "value": "start"},
                  {"label": "Start Bottom", "value": "start-bottom"},
                  {"label": "End Top", "value": "end-top"},
                  {"label": "End", "value": "end"},
                  {"label": "End Bottom", "value": "end-bottom"}
                ]
                """.trimIndent(),
            )
        positionSelect.value = positionPopover.position
        presets.items =
            selectData(
                copy.today to "today",
                copy.lastWeek to "last-week",
                copy.lastMonth to "last-month",
                copy.yearToDate to "year-to-date",
                copy.lastYear to "last-year",
                copy.past5Years to "past-5-years",
            )
        presets.value = ""
        unreadList.items = notificationMessages(3, copy)
        allList.items = notificationMessages(4, copy)
        log.replay(false)
    }

    companion object : PopoverPageDefaultReference() {
        val ENTRY: CatalogEntry =
            CatalogEntry(
                id = "popover",
                group = Groups.OVERLAYS,
                meta =
                    PageMeta(
                        title = bi("Popover", "Popover"),
                        summary =
                            bi(
                                "锚定到某个元素的浮层，支持点击 / 悬停触发、位置与模态模式。",
                                "An overlay anchored to an element, with click / hover triggers, positions and " +
                                    "a modal mode.",
                            ),
                        docsUrl = "${Catalog.DOCS_BASE}/popover",
                        sourcePath = "pages/overlays/PopoverPage.kt",
                    ),
                kitPage = { PopoverPage.NAME() },
            )

        // endregion

        // region Popover

        private val english: PopoverTexts =
            PopoverTexts(
                i18nLang = Langs.EN,
                basicHeading = "Basic usage",
                basicHint = "popover points at the trigger's id through for; it opens on click and closes on an " +
                    "outside click.",
                clickToOpen = "Click to open",
                overlayContent = "Overlay content",
                anyDom = "Any DOM goes into the popover's default slot.",
                openedLine = { "opened-changed · $it" },
                positionHeading = "Position",
                positionHint = "position accepts top / bottom / start / end and their combinations, twelve values " +
                    "in total.",
                open = "Open",
                position = "Position",
                popoverContent = "Popover content",
                arrowHeading = "Arrow and icon trigger",
                arrowHint = "theme=\"arrow\" draws an arrow on the overlay edge that points at the trigger.",
                notifications = "Notifications",
                noNotifications = "No new notifications",
                modalHeading = "Modal and backdrop",
                modalHint = "modal blocks the rest of the page and withBackdrop shows the backdrop.",
                discount = "Discount",
                discountCode = "Discount code",
                apply = "Apply",
                openModal = "Open modal popover",
                interactiveHeading = "Interactive hint",
                interactiveHint = "trigger decides which interactions open the overlay; here both hover and " +
                    "focus open it, and the link inside stays clickable.",
                cvvHeading = "Card Verification Value",
                cvvText = "A three or four digit code, usually printed on the back of the card, next to or at " +
                    "the end of the signature strip.",
                cvvLink = "See where to find CVV on different cards",
                rangeHeading = "Dropdown field",
                rangeHint = "The overlay holds a Select and two date pickers; pressing ArrowDown also opens it.",
                searchRange = "Search date range",
                commonRanges = "Common ranges",
                selectPreset = "Select preset",
                today = "Today",
                lastWeek = "Last week",
                lastMonth = "Last month",
                yearToDate = "Year to date",
                lastYear = "Last year",
                past5Years = "Past 5 years",
                from = "From",
                to = "To",
                rangeAria = "Select a date range",
                panelHeading = "Notification panel",
                panelHint = "An overlay can carry a whole panel: a TabSheet switches between unread and all " +
                    "messages, and a Message List renders the items.",
                markAllRead = "Mark all read",
                unread = "Unread",
                all = "All",
                message = { index ->
                    listOf(
                        "Could you send me the latest TPS report from the ACME project?",
                        "Hey, are we on track for the trade show next month?",
                        "TPS reports look good! I'm going to pass it on to Alliyah next.",
                        "Hi, are you going to attend the brainstorming session tomorrow?",
                    )[index % 4]
                },
                userMenuHeading = "User menu",
                userMenuHint = "The avatar button opens a popover without padding that holds the account details " +
                    "and links.",
                userMenu = "User menu",
                userProfile = "User profile",
                preferences = "Preferences",
                signOut = "Sign out",
                columnsHeading = "Form in a popover",
                columnsHint = "The checked values of the Checkbox Group drive the hidden state of the grid columns " +
                    "and survive closing the overlay.",
                showHideColumns = "Show / hide columns",
                firstName = "First name",
                lastName = "Last name",
                email = "Email",
                profession = "Profession",
                configureColumns = "Configure columns",
                showAll = "Show all",
                reset = "Reset",
            )
        private val chinese: PopoverTexts =
            PopoverTexts(
                i18nLang = Langs.ZH_HANS,
                basicHeading = "基本用法",
                basicHint = "popover 通过 for 指向触发元素的 id；默认点击触发、点击外部关闭。",
                clickToOpen = "点击查看",
                overlayContent = "浮层内容",
                anyDom = "任意 DOM 都可以放进 popover 的默认插槽。",
                openedLine = { "opened-changed · $it" },
                positionHeading = "位置",
                positionHint = "position 接受 top / bottom / start / end 与它们的组合，共十二个值。",
                open = "打开",
                position = "位置",
                popoverContent = "浮层内容",
                arrowHeading = "箭头与图标触发器",
                arrowHint = "theme=\"arrow\" 在浮层边缘画一个指向触发元素的箭头。",
                notifications = "通知",
                noNotifications = "没有新通知",
                modalHeading = "模态与背景",
                modalHint = "modal 会阻止页面其他交互，withBackdrop 打开遮罩。",
                discount = "折扣",
                discountCode = "折扣码",
                apply = "应用",
                openModal = "打开模态浮层",
                interactiveHeading = "交互式提示",
                interactiveHint = "trigger 决定哪些交互会打开浮层；这里悬停与聚焦都会打开，且可以在浮层里点击链接。",
                cvvHeading = "卡片验证码",
                cvvText = "通常印在卡片背面签名条旁边或末尾的三到四位数。",
                cvvLink = "查看不同卡片上的 CVV 位置",
                rangeHeading = "下拉字段",
                rangeHint = "浮层里放 Select 与两个日期选择器；按下箭头键也能打开浮层。",
                searchRange = "搜索日期范围",
                commonRanges = "常用范围",
                selectPreset = "选择预设",
                today = "今天",
                lastWeek = "上周",
                lastMonth = "上个月",
                yearToDate = "今年至今",
                lastYear = "去年",
                past5Years = "过去五年",
                from = "从",
                to = "到",
                rangeAria = "选择日期范围",
                panelHeading = "通知面板",
                panelHint = "浮层可以承载完整的面板：Tabsheet 切换未读与全部消息，Message List 渲染条目。",
                markAllRead = "全部标为已读",
                unread = "未读",
                all = "全部",
                message = { index ->
                    listOf(
                        "可以发我 ACME 项目最新的 TPS 报告吗？",
                        "下个月的展会我们还来得及吗？",
                        "报告看起来不错，我转给 Alliyah。",
                        "明天的头脑风暴你会来吗？",
                    )[index % 4]
                },
                userMenuHeading = "用户菜单",
                userMenuHint = "头像按钮打开一个无内边距的浮层，里面是账号信息和菜单项。",
                userMenu = "用户菜单",
                userProfile = "用户资料",
                preferences = "偏好设置",
                signOut = "退出登录",
                columnsHeading = "浮层里的表单",
                columnsHint = "Checkbox Group 的选中值直接控制 Grid 列的 hidden；浮层关闭时改动仍然保留。",
                showHideColumns = "显示 / 隐藏列",
                firstName = "名",
                lastName = "姓",
                email = "邮箱",
                profession = "职务",
                configureColumns = "配置列",
                showAll = "全部显示",
                reset = "重置",
            )
        /** Select items described by a JSON array of `{label, value}` objects. */
        private fun selectItems(json: String): Array<SelectItemData> =
            jsArray<JsAny>(json).unsafeCast<Array<SelectItemData>>()
        private fun selectData(vararg pairs: Pair<String, String>): Array<SelectItemData> =
            pairs
                .map { (label, value) -> unsafeJso<SelectItemData> { this.label = label; this.value = value } }
                .toTypedArray()
        private val popoverTexts: Translations<PopoverTexts> = Translations(
            english,
            chinese,
        )
        private fun notificationMessages(count: Int, copy: PopoverTexts): Array<MessageListItem> {
            val list = people(count)
            return list.mapIndexed { index, person ->
                unsafeJso<MessageListItem> {
                    userName = person.displayName
                    userImg = person.pictureUrl
                    time = "${9 + index}:0${index % 6}"
                    text = copy.message(index)
                }
            }.toTypedArray()
        }
        private const val MILLIS_PER_DAY = 86_400_000.0
        private fun isoDate(date: Date): String {
            val year = date.getFullYear()
            val month = date.getMonth() + 1
            val day = date.getDate()
            return "$year-${pad2(month)}-${pad2(day)}"
        }
    }
}
