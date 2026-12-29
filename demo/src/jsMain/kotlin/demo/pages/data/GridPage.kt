package demo.pages.data

import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.demo.page.Row
import io.github.shijianjs.ktjs.demo.page.Col
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.demo.page.Readout
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.demo.page.Grid
import io.github.shijianjs.ktjs.demo.marker.dataTestAttr
import io.github.shijianjs.ktjs.vaadin.grid.GridSlots
import io.github.shijianjs.ktjs.vaadin.textfield.TextFieldSlots
import web.aria.AriaExpanded
import web.aria.`false`
import web.aria.`true`
import demo.Catalog
import demo.CatalogEntry
import demo.Groups
import demo.bi
import demo.pages.fixtures.Person
import demo.pages.fixtures.filterPeople
import demo.pages.fixtures.people
import demo.ui.EventLog
import demo.ui.MUTED
import demo.ui.PageFrame
import demo.ui.PageMeta
import demo.ui.jsArray
import demo.ui.jsObject
import demo.ui.listen
import demo.dataIndexAttr
import io.github.shijianjs.ktjs.dom.element.hidden
import io.github.shijianjs.ktjs.dom.element.inlineStyle
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.checkbox.CheckboxEvents
import io.github.shijianjs.ktjs.vaadin.contextmenu.ContextMenuEvents
import io.github.shijianjs.ktjs.vaadin.grid.ColumnRenderings
import io.github.shijianjs.ktjs.vaadin.grid.GridColumnElement
import io.github.shijianjs.ktjs.vaadin.grid.GridDropLocations
import io.github.shijianjs.ktjs.vaadin.grid.GridDropModes
import io.github.shijianjs.ktjs.vaadin.grid.GridElement
import io.github.shijianjs.ktjs.vaadin.grid.GridEventSections
import io.github.shijianjs.ktjs.vaadin.grid.GridEvents
import io.github.shijianjs.ktjs.vaadin.grid.GridMultiSortPriorities
import io.github.shijianjs.ktjs.vaadin.grid.GridSorterDirections
import io.github.shijianjs.ktjs.vaadin.lumostyles.LumoCustomProperties
import io.github.shijianjs.ktjs.vaadin.select.SelectEvents
import io.github.shijianjs.ktjs.vaadin.select.SelectItemData
import io.github.shijianjs.ktjs.vaadin.textfield.TextFieldEvents
import io.github.shijianjs.ktjs.vaadin.themablemixin.addTheme
import kotlin.js.unsafeCast
import web.cssom.FontVariantNumeric
import web.cssom.Length
import web.cssom.TextAlign
import web.cssom.end
import web.cssom.number
import web.cssom.pct
import web.cssom.rem
import web.cssom.functions.`var`
import web.cssom.tabularNums
import web.html.HtmlTagName
import web.dom.clickEvent
import web.dom.contextMenuEvent
import web.events.addHandler
import kotlin.js.JsAny
import kotlin.js.js
import web.html.HTMLElement
import web.pointer.PointerEvent
import io.github.shijianjs.ktjs.vaadin.button.ButtonVariants
import io.github.shijianjs.ktjs.vaadin.grid.GridVariants
import io.github.shijianjs.ktjs.vaadin.badge.BadgeVariants
import io.github.shijianjs.ktjs.vaadin.theme.name

/**
 * `<vaadin-demo-grid-page>`: every grid example of the docs, from basic usage to lazy columns.
 *
 * All the grids, columns and controls are created once. Column headers, section headings, captions and
 * readouts are bound to the page's text table, so a language switch rewrites them in place. The few
 * cells whose text is copy rather than data (yes / no, the manage buttons) read the table when they
 * render, and their grids clear their cache on a switch so the cells are drawn again.
 */
internal class GridPage : DemoPage() {

    private val frame: PageFrame = PageFrame(ENTRY)

    /** Cards and elements that own a text table of their own. */

    /** Grids whose cells show copy; they redraw when the language changes. */
    private val cells: MutableList<GridElement> = mutableListOf()

    private val selectionReadout: Readout = Readout.NAME { show() }

    private var selectedRows: Int = 0

    private val directionReadout: Readout = Readout.NAME { show() }

    private var sortState: SortState = SortState.NONE

    private val menuReadout: Readout = Readout.NAME { show() }

    private var menuPerson: String = ""

    private var menuValue: String = ""

    private val singleReadout: Readout = Readout.NAME { show() }

    private var singleName: String? = null

    private val multiReadout: Readout = Readout.NAME { show() }

    private var multiNames: List<String> = emptyList()

    private val rangeReadout: Readout = Readout.NAME { show() }

    private val rangeSelectedIds: MutableSet<Int> = mutableSetOf()

    private val pageReadout: Readout = Readout.NAME { show() }

    private var pageIndex: Int = 0

    private var pageCount: Int = 1

    private val focusInfo: io.github.shijianjs.ktjs.vaadin.textarea.TextAreaElement = VaadinTagName.textArea { readonly = true }

    private var focusSectionName: String = ""

    private var focusRow: String = ""

    private var focusColumn: String = ""

    private var focusPerson: String = ""

    init {
        frame.mount(this)
        appendBasicGrid()
        appendGridColumns()
        appendGridDataBinding()
        appendGridSorting()
        appendGridFeatures()
        GridTexts.translations.bind(this) { showCopy(it) }
    }

    /** Writes the page's copy into the nodes that are not bound one by one. */
    private fun showCopy(copy: GridTexts) {
        val meta = ENTRY.meta
        setTitle(meta.titleFor(copy.i18nLang))
        setSummary(meta.summaryFor(copy.i18nLang))

        // Cells draw their copy from `GridTexts.translations.current`, so their grids have to render them again.
        cells.forEach { it.clearCache() }
        showSelection()
        showSortState()
        showMenuSelection()
        showSingleSelection()
        showMultiSelection()
        showRangeSelection()
        showPage()
        showFocus()
    }

    /** A section whose heading and hint are both bound to the table. */
    private fun section(heading: (GridTexts) -> String, hint: (GridTexts) -> String): SectionBlock =
        SectionBlock.NAME { show() }.apply {
            GridTexts.translations.bind(this.heading) { textContent = heading(it) }
            GridTexts.translations.bind(this.hint) { textContent = hint(it) }
        }

    /** Writes the example's caption: the box's own caption line, so the language switch rewrites it in place. */
    private fun ExampleBox.bindCaption(field: (GridTexts) -> String) {
        GridTexts.translations.bind(caption) { textContent = field(it) }
    }

    /** Binds a column header: `header` is a property, so it needs its own setter. */
    private fun header(column: GridColumnElement, field: (GridTexts) -> String) {
        GridTexts.translations.bind(column) { column.header = field(it) }
    }

    /** A plain text node bound to the table. */
    private fun textNode(field: (GridTexts) -> String, vararg setup: (HTMLElement) -> Unit): HTMLElement =
        HtmlTagName.span().also { node ->
            setup.forEach { it(node) }
            GridTexts.translations.bind(node) { node.textContent = field(it) }
        }

    /** A grid of this page; tracked so a language switch can redraw its cells. */
    private fun grid(height: Length = 18.rem): GridElement = newGrid(height).also { cells += it }

    private fun showSelection() {
        selectionReadout.set(GridTexts.translations.current.selectedRows(selectedRows))
    }

    private fun showSortState() {
        val copy = GridTexts.translations.current
        directionReadout.set(
            when (sortState) {
                SortState.NONE -> copy.sortNone
                SortState.ASCENDING -> copy.sortAscending
                SortState.DESCENDING -> copy.sortDescending
            },
        )
    }

    private fun showMenuSelection() {
        val copy = GridTexts.translations.current
        if (menuPerson.isEmpty()) {
            menuReadout.set(copy.noMenuSelected)
        } else {
            menuReadout.set(copy.selectedPrefix + "$menuPerson · $menuValue")
        }
    }

    private fun showSingleSelection() {
        val copy = GridTexts.translations.current
        val name = singleName
        if (name == null) {
            singleReadout.set(copy.noRow)
        } else {
            singleReadout.set(copy.selectedPrefix + name)
        }
    }

    private fun showMultiSelection() {
        multiReadout.set(GridTexts.translations.current.multiCount(multiNames.size) + multiNames.joinToString(", "))
    }

    private fun showRangeSelection() {
        rangeReadout.set(GridTexts.translations.current.rangeCount(rangeSelectedIds.size))
    }

    private fun showPage() {
        pageReadout.set(GridTexts.translations.current.pageOf(pageIndex + 1, pageCount))
    }

    private fun showFocus() {
        focusInfo.value = GridTexts.translations.current.cellFocusLines(focusSectionName, focusRow, focusColumn, focusPerson)
    }

    // region Basic usage

    private fun appendBasicGrid() {
        val basic = section({ it.basicHeading }, { it.basicHint })
        val log = EventLog(6)
        val basicGrid = grid()
        basicGrid.dataTestAttr.value = "grid-basic"
        basicGrid.fill(people(8))
        val nameColumn = VaadinTagName.gridColumn { path = "displayName" }
        header(nameColumn) { it.columnName }
        val roleColumn = VaadinTagName.gridColumn { path = "profession" }
        header(roleColumn) { it.columnRole }
        val emailColumn = VaadinTagName.gridColumn { path = "email" }
        header(emailColumn) { it.columnEmail }
        basicGrid.append(VaadinTagName.gridSelectionColumn(), nameColumn, roleColumn, emailColumn)
        basicGrid.listen(GridEvents.selectedItemsChanged) {
            selectedRows = basicGrid.selectedItems.size
            showSelection()
        }
        // `cell-activate` only fires for user interaction (double click / Enter), so the log starts
        // empty instead of recording the events the grid fires while it initialises.
        basicGrid.listen(GridEvents.cellActivate) { log.add("cell-activate") }
        basic.body.append(ExampleBox.NAME { add(Col.NAME { add(basicGrid, Row.NAME { add(selectionReadout.root) }, log.root) }) })
        body.append(basic.root)
    }

    // endregion

    // region Columns

    private fun appendGridColumns() {
        val columns = section({ it.columnsHeading }, { it.columnsHint })

        // Column width: explicit width, auto width and flex-grow.
        val widths = grid(16.rem)
        widths.fill(people(6))
        val firstColumn = VaadinTagName.gridColumn {
            path = "firstName"
            width = "7rem"
            flexGrow = 0.0
        }
        header(firstColumn) { it.columnFirstName }
        val professionColumn = VaadinTagName.gridColumn {
            path = "profession"
            autoWidth = true
            flexGrow = 0.0
        }
        header(professionColumn) { it.columnProfession }
        val subscriberColumn = VaadinTagName.gridColumn {
            path = "subscriber"
            width = "6rem"
            flexGrow = 0.0
            renderer = { root, _, model ->
                val copy = GridTexts.translations.current
                root.textContent = if (itemFlag(model.item, "subscriber")) copy.yes else copy.no
            }
        }
        header(subscriberColumn) { it.columnSubscriber }
        widths.append(VaadinTagName.gridSelectionColumn(), firstColumn, professionColumn, subscriberColumn)
        columns.body.append(ExampleBox.NAME { bindCaption { it.widthCaption }; add(widths) })

        // Column alignment: `text-align="end"` on the column plus tabular numbers.
        val aligned = grid(14.rem)
        aligned.fill(people(5))
        val alignedName = VaadinTagName.gridColumn { path = "displayName" }
        header(alignedName) { it.columnName }
        val dueColumn = VaadinTagName.gridColumn {
            renderer = { root, _, model -> root.textContent = dueDate(itemId(model.item)) }
        }
        header(dueColumn) { it.columnDue }
        val amountColumn = VaadinTagName.gridColumn {
            textAlign = TextAlign.end
            renderer = { root, _, model ->
                root.append(
                    HtmlTagName.span {
                        textContent = euroAmount(itemId(model.item))
                    }.apply { inlineStyle.fontVariantNumeric = FontVariantNumeric.tabularNums },
                )
            }
        }
        header(amountColumn) { it.columnAmount }
        aligned.append(alignedName, dueColumn, amountColumn)
        columns.body.append(ExampleBox.NAME { bindCaption { it.alignCaption }; add(aligned) })

        // Column freezing: a frozen first column and a frozen-to-end action column.
        val frozenGrid = grid(14.rem)
        frozenGrid.fill(people(6))
        val frozenName = VaadinTagName.gridColumn {
            frozen = true
            autoWidth = true
            flexGrow = 0.0
            renderer = { root, _, model -> root.textContent = "${itemText(model.item, "firstName")} ${itemText(model.item, "lastName")}" }
        }
        header(frozenName) { it.columnName }
        val phoneColumn = VaadinTagName.gridColumn {
            path = "address.phone"
            autoWidth = true
        }
        header(phoneColumn) { it.columnPhone }
        val actionColumn = VaadinTagName.gridColumn {
            frozenToEnd = true
            autoWidth = true
            flexGrow = 0.0
            renderer = { root, _, _ ->
                val copy = GridTexts.translations.current
                root.append(VaadinTagName.button { textContent = copy.edit }.addTheme(ButtonVariants.tertiaryInline))
            }
        }
        frozenGrid.append(
            frozenName,
            VaadinTagName.gridColumn { path = "email"; autoWidth = true },
            phoneColumn,
            VaadinTagName.gridColumn { path = "profession"; autoWidth = true },
            VaadinTagName.gridColumn { path = "address.street"; autoWidth = true },
            actionColumn,
        )
        columns.body.append(ExampleBox.NAME { bindCaption { it.frozenCaption }; add(frozenGrid) })

        // Column grouping.
        val grouped = grid(16.rem)
        grouped.fill(people(6))
        val nameGroup = VaadinTagName.gridColumnGroup()
        nameGroup.append(VaadinTagName.gridColumn { path = "firstName" }, VaadinTagName.gridColumn { path = "lastName" })
        GridTexts.translations.bind(nameGroup) { nameGroup.header = it.columnName }
        val addressGroup = VaadinTagName.gridColumnGroup()
        addressGroup.append(
            VaadinTagName.gridColumn { path = "address.street" },
            VaadinTagName.gridColumn { path = "address.city" },
            VaadinTagName.gridColumn { path = "address.zip" },
            VaadinTagName.gridColumn { path = "address.state" },
        )
        GridTexts.translations.bind(addressGroup) { addressGroup.header = it.columnAddress }
        grouped.append(nameGroup, addressGroup)
        columns.body.append(ExampleBox.NAME { bindCaption { it.groupingCaption }; add(grouped) })

        // Custom header and footer rendering, with the info icon of the docs example.
        val headed = grid(16.rem)
        headed.fill(people(6))
        val totalMembers = textNode({ it.totalMembers })
        val subscriberHeader = GridHeader.NAME { show("", "vaadin:info-circle", "") }
        GridTexts.translations.bind(subscriberHeader) { subscriberHeader.label = it.columnSubscriber }
        GridTexts.translations.bind(subscriberHeader) { subscriberHeader.tooltip = it.subscriberTooltip }
        val subscriberCount = textNode({ it.subscriberCount })
        val membershipHeader = GridHeader.NAME { show("", "vaadin:info-circle", "") }
        GridTexts.translations.bind(membershipHeader) { membershipHeader.label = it.membershipHeading }
        GridTexts.translations.bind(membershipHeader) { membershipHeader.tooltip = it.membershipTooltip }
        val membershipBreakdown = textNode({ it.membershipBreakdown })
        val headedName = VaadinTagName.gridColumn {
            path = "displayName"
            footerRenderer = { root, _ -> root.replaceChildren(totalMembers) }
        }
        header(headedName) { it.columnName }
        val subscriberColumnHeaded = VaadinTagName.gridColumn {
            headerRenderer = { root, _ -> root.replaceChildren(subscriberHeader) }
            renderer = { root, _, model ->
                val copy = GridTexts.translations.current
                root.textContent = if (itemFlag(model.item, "subscriber")) copy.yes else copy.no
            }
            footerRenderer = { root, _ -> root.replaceChildren(subscriberCount) }
        }
        val membershipColumn = VaadinTagName.gridColumn {
            path = "membership"
            headerRenderer = { root, _ -> root.replaceChildren(membershipHeader) }
            footerRenderer = { root, _ -> root.replaceChildren(membershipBreakdown) }
        }
        headed.append(headedName, subscriberColumnHeaded, membershipColumn)
        columns.body.append(ExampleBox.NAME { bindCaption { it.headersCaption }; add(headed) })

        // Column reordering and resizing.
        val rearrange = grid(16.rem)
        rearrange.fill(people(6))
        rearrange.columnReorderingAllowed = true
        val rearrangeName = VaadinTagName.gridColumnGroup()
        rearrangeName.append(
            VaadinTagName.gridColumn { path = "firstName"; resizable = true },
            VaadinTagName.gridColumn { path = "lastName"; resizable = true },
        )
        GridTexts.translations.bind(rearrangeName) { rearrangeName.header = it.columnName }
        val rearrangeAddress = VaadinTagName.gridColumnGroup()
        rearrangeAddress.append(
            VaadinTagName.gridColumn { path = "address.street"; resizable = true },
            VaadinTagName.gridColumn { path = "address.city"; resizable = true },
            VaadinTagName.gridColumn { path = "address.zip"; resizable = true },
            VaadinTagName.gridColumn { path = "address.state"; resizable = true },
        )
        GridTexts.translations.bind(rearrangeAddress) { rearrangeAddress.header = it.columnAddress }
        rearrange.append(rearrangeName, rearrangeAddress)
        columns.body.append(ExampleBox.NAME { bindCaption { it.rearrangeCaption }; add(rearrange) })

        // Column visibility: the docs put the toggles in a popover; checkboxes keep it inline.
        val visibility = grid(14.rem)
        visibility.fill(people(6))
        val visibleName = VaadinTagName.gridColumn { path = "displayName" }
        header(visibleName) { it.columnName }
        val visibleEmail = VaadinTagName.gridColumn { path = "email" }
        header(visibleEmail) { it.columnEmail }
        val visibleProfession = VaadinTagName.gridColumn { path = "profession" }
        header(visibleProfession) { it.columnProfession }
        val visibleStreet = VaadinTagName.gridColumn { path = "address.street" }
        header(visibleStreet) { it.columnStreet }
        visibility.append(visibleName, visibleEmail, visibleProfession, visibleStreet)

        fun toggle(column: GridColumnElement, field: (GridTexts) -> String) =
            VaadinTagName.checkbox { checked = true }.also { box ->
                GridTexts.translations.bind(box) { box.label = field(it) }
                box.listen(CheckboxEvents.checkedChanged) { column.hiddenProperty = !box.checked }
            }

        val toggles =
            Row.NAME { add(toggle(visibleEmail) { it.columnEmail }, toggle(visibleProfession) { it.columnProfession }, toggle(visibleStreet) { it.columnStreet }) }
        columns.body.append(ExampleBox.NAME { bindCaption { it.visibilityCaption }; add(Col.NAME { add(visibility, toggles) }) })

        body.append(columns.root)
    }

    // endregion

    // region Data binding

    private fun appendGridDataBinding() {
        val binding = section({ it.bindingHeading }, { it.bindingHint })

        // Lazy loading through a data provider, with a search term that clears the cache.
        val providerGrid = grid(16.rem)
        val searchField = VaadinTagName.textField().also { field -> GridTexts.translations.bind(field) { field.placeholder = it.search } }
        searchField.inlineStyle.width = 50.pct
        searchField.append(VaadinTagName.icon { icon = "vaadin:search"; slot = TextFieldSlots.prefix })
        var searchTerm = ""
        val sourcePeople = people(24)
        providerGrid.dataProvider = { params, callback ->
            var result = filterPeople(sourcePeople, searchTerm)
            val sort = params.sortOrders.firstOrNull()
            result = sortPeople(result, sort?.path, sort?.direction)
            val offset = (params.page * params.pageSize).toInt()
            val pageItems = result.drop(offset).take(params.pageSize.toInt())
            callback(gridItemsNullable(pageItems), result.size.toDouble())
        }
        val providerName = VaadinTagName.gridSortColumn { path = "displayName" }
        header(providerName) { it.columnName }
        val providerProfession = VaadinTagName.gridSortColumn { path = "profession" }
        header(providerProfession) { it.columnProfession }
        providerGrid.append(providerName, providerProfession)
        searchField.listen(TextFieldEvents.valueChanged) {
            searchTerm = searchField.value.trim()
            providerGrid.clearCache()
        }
        binding.body.append(
            ExampleBox.NAME { bindCaption { it.providerCaption }; add(Col.NAME { add(Row.NAME { add(searchField) }, providerGrid) }) },
        )

        // External filtering: the items array is replaced on every keystroke.
        val externalGrid = grid(16.rem)
        val externalSearch = VaadinTagName.textField().also { field -> GridTexts.translations.bind(field) { field.placeholder = it.search } }
        externalSearch.inlineStyle.width = 50.pct
        externalSearch.append(VaadinTagName.icon { icon = "vaadin:search"; slot = TextFieldSlots.prefix })
        externalGrid.fill(sourcePeople)
        val externalName = VaadinTagName.gridColumn {
            width = "230px"
            flexGrow = 0.0
            renderer = { root, _, model -> root.append(PersonCell.NAME { show(model.item) }) }
        }
        header(externalName) { it.columnName }
        val externalEmail = VaadinTagName.gridColumn { path = "email" }
        header(externalEmail) { it.columnEmail }
        val externalProfession = VaadinTagName.gridColumn { path = "profession" }
        header(externalProfession) { it.columnProfession }
        externalGrid.append(externalName, externalEmail, externalProfession)
        externalSearch.listen(TextFieldEvents.valueChanged) {
            externalGrid.fill(filterPeople(sourcePeople, externalSearch.value.trim()))
        }
        binding.body.append(
            ExampleBox.NAME { bindCaption { it.externalCaption }; add(Col.NAME { add(Row.NAME { add(externalSearch) }, externalGrid) }) },
        )

        // Filtering by column: the grid filters its own array items.
        val filterGrid = grid(16.rem)
        filterGrid.fill(sourcePeople)
        val filterName = VaadinTagName.gridFilterColumn {
            path = "displayName"
            width = "230px"
            flexGrow = 0.0
        }
        header(filterName) { it.columnName }
        filterGrid.append(filterName, VaadinTagName.gridFilterColumn { path = "email" }, VaadinTagName.gridFilterColumn { path = "profession" })
        binding.body.append(ExampleBox.NAME { bindCaption { it.filterCaption }; add(filterGrid) })

        // Manual pagination: a page-size select and navigation buttons.
        val allPeople = people(18)
        val pageSizeSelect =
            VaadinTagName.select {
                items =
                    jsObject(
                        """[{"label":"5","value":"5"},{"label":"10","value":"10"},{"label":"15","value":"15"}]""",
                    ).unsafeCast<Array<SelectItemData>>()
                value = "5"
            }
        pageSizeSelect.inlineStyle.width = 5.rem
        var pageSize = 5
        val pagedGrid = grid().apply { allRowsVisible = true }
        val pagedName = VaadinTagName.gridColumn {
            width = "230px"
            flexGrow = 0.0
            renderer = { root, _, model -> root.append(PersonCell.NAME { show(model.item) }) }
        }
        header(pagedName) { it.columnName }
        pagedGrid.append(pagedName, VaadinTagName.gridColumn { path = "email" }, VaadinTagName.gridColumn { path = "profession" })
        val firstButton = VaadinTagName.button { textContent = "«" }.addTheme(ButtonVariants.small, ButtonVariants.icon)
        val previousButton = VaadinTagName.button { textContent = "‹" }.addTheme(ButtonVariants.small, ButtonVariants.icon)
        val nextButton = VaadinTagName.button { textContent = "›" }.addTheme(ButtonVariants.small, ButtonVariants.icon)
        val lastButton = VaadinTagName.button { textContent = "»" }.addTheme(ButtonVariants.small, ButtonVariants.icon)
        val pageSizeLabel = textNode({ it.pageSize })

        fun slicePage() {
            pageCount = maxOf(1, (allPeople.size + pageSize - 1) / pageSize)
            pageIndex = pageIndex.coerceIn(0, pageCount - 1)
            pagedGrid.fill(allPeople.drop(pageIndex * pageSize).take(pageSize))
            showPage()
            firstButton.disabled = pageIndex == 0
            previousButton.disabled = pageIndex == 0
            nextButton.disabled = pageIndex >= pageCount - 1
            lastButton.disabled = pageIndex >= pageCount - 1
        }

        firstButton.clickEvent.addHandler { pageIndex = 0; slicePage() }
        previousButton.clickEvent.addHandler { pageIndex -= 1; slicePage() }
        nextButton.clickEvent.addHandler { pageIndex += 1; slicePage() }
        lastButton.clickEvent.addHandler { pageIndex = Int.MAX_VALUE; slicePage() }
        pageSizeSelect.listen(SelectEvents.valueChanged) {
            pageSize = pageSizeSelect.value.toIntOrNull() ?: 5
            pageIndex = 0
            slicePage()
        }
        slicePage()
        binding.body.append(
            ExampleBox.NAME { bindCaption { it.invitedCaption }; add(Col.NAME { add(pagedGrid, Row.NAME { add(pageSizeLabel, pageSizeSelect, firstButton, previousButton, pageReadout.root, nextButton, lastButton) }) }) },
        )

        // Dynamic height with a grid that grows with its invited people.
        val invited = mutableListOf<Person>()
        val invitedCombo =
            VaadinTagName.comboBox {
                items = gridItems(people(8))
                itemLabelPath = "displayName"
                itemValuePath = "id"
            }
        invitedCombo.inlineStyle.flex = number(1.0)
        val inviteGrid = grid().apply { allRowsVisible = true }
        inviteGrid.inlineStyle.marginTop = `var`(LumoCustomProperties.SPACE_S)
        val emptyInvite =
            HtmlTagName.p().also { node ->
                node.className = MUTED
                GridTexts.translations.bind(node) { node.textContent = it.noInvite }
            }
        val inviteName = VaadinTagName.gridColumn { path = "displayName"; autoWidth = true }
        header(inviteName) { it.columnName }
        val inviteManage = VaadinTagName.gridColumn {
            renderer = { root, _, model ->
                val copy = GridTexts.translations.current
                val personId = itemId(model.item)
                root.append(
                    VaadinTagName.button { textContent = "" }.addTheme(ButtonVariants.error, ButtonVariants.tertiary, ButtonVariants.icon).apply {
                        ariaLabel = copy.remove
                        append(VaadinTagName.icon { icon = "vaadin:trash" })
                        clickEvent.addHandler {
                            invited.removeAll { it.id == personId }
                            inviteGrid.fill(invited)
                            emptyInvite.hidden = hidden(invited.isNotEmpty())
                            inviteGrid.hidden = hidden(invited.isEmpty())
                        }
                    },
                )
            }
        }
        header(inviteManage) { it.columnManage }
        inviteGrid.append(inviteName, VaadinTagName.gridColumn { path = "email" }, VaadinTagName.gridColumn { path = "address.phone" }, inviteManage)
        inviteGrid.hidden = hidden(true)
        val inviteButton = VaadinTagName.button().addTheme(ButtonVariants.primary)
        GridTexts.translations.bind(inviteButton) { inviteButton.textContent = it.sendInvite }
        inviteButton.clickEvent.addHandler {
            val id = invitedCombo.value.toIntOrNull() ?: return@addHandler
            val person = people(8).firstOrNull { it.id == id } ?: return@addHandler
            if (invited.none { it.id == id }) {
                invited += person
                inviteGrid.fill(invited)
                emptyInvite.hidden = hidden(true)
                inviteGrid.hidden = hidden(false)
                invitedCombo.value = ""
            }
        }
        binding.body.append(
            ExampleBox.NAME { bindCaption { it.invitedCaption }; add(Col.NAME { add(Row.NAME { add(invitedCombo, inviteButton) }, emptyInvite, inviteGrid) }) },
        )

        body.append(binding.root)
    }

    // endregion

    // region Sorting

    private fun appendGridSorting() {
        val sorting = section({ it.sortingHeading }, { it.sortingHint })

        val sorted = grid()
        sorted.dataTestAttr.value = "grid-sorted"
        sorted.fill(people(8))
        val sortedName = VaadinTagName.gridSortColumn {
            path = "displayName"
            direction = GridSorterDirections.asc
        }
        header(sortedName) { it.columnName }
        val sortedBirthday = VaadinTagName.gridSortColumn { path = "birthday" }
        header(sortedBirthday) { it.columnBirthday }
        sorted.append(sortedName, VaadinTagName.gridSortColumn { path = "email" }, VaadinTagName.gridSortColumn { path = "profession" }, sortedBirthday)
        sorting.body.append(ExampleBox.NAME { bindCaption { it.basicSortCaption }; add(sorted) })

        val multi = grid(16.rem)
        multi.fill(people(8))
        multi.multiSort = true
        multi.multiSortPriority = GridMultiSortPriorities.append
        val multiId = VaadinTagName.gridSortColumn { path = "id" }
        header(multiId) { it.columnId }
        val multiName = VaadinTagName.gridSortColumn { path = "displayName" }
        header(multiName) { it.columnName }
        val multiBirthday = VaadinTagName.gridSortColumn { path = "birthday" }
        header(multiBirthday) { it.columnBirthday }
        multi.append(multiId, multiName, VaadinTagName.gridSortColumn { path = "profession" }, multiBirthday)
        sorting.body.append(ExampleBox.NAME { bindCaption { it.multiSortCaption }; add(multi) })

        val programmatic = grid(16.rem)
        programmatic.fill(people(8))
        val programmaticName = VaadinTagName.gridSortColumn { path = "displayName" }
        header(programmaticName) { it.columnName }
        val programmaticProfession = VaadinTagName.gridSortColumn { path = "profession" }
        header(programmaticProfession) { it.columnProfession }
        programmatic.append(programmaticName, programmaticProfession)

        fun applyDirection(state: SortState) {
            sortState = state
            programmaticName.direction =
                when (state) {
                    SortState.NONE -> null
                    SortState.ASCENDING -> GridSorterDirections.asc
                    SortState.DESCENDING -> GridSorterDirections.desc
                }
            showSortState()
        }

        val ascendingButton = VaadinTagName.button().addTheme(ButtonVariants.tertiary)
        GridTexts.translations.bind(ascendingButton) { ascendingButton.textContent = it.ascending }
        ascendingButton.clickEvent.addHandler { applyDirection(SortState.ASCENDING) }
        val descendingButton = VaadinTagName.button().addTheme(ButtonVariants.tertiary)
        GridTexts.translations.bind(descendingButton) { descendingButton.textContent = it.descending }
        descendingButton.clickEvent.addHandler { applyDirection(SortState.DESCENDING) }
        val clearButton = VaadinTagName.button().addTheme(ButtonVariants.tertiary)
        GridTexts.translations.bind(clearButton) { clearButton.textContent = it.clear }
        clearButton.clickEvent.addHandler { applyDirection(SortState.NONE) }

        sorting.body.append(
            ExampleBox.NAME { add(Col.NAME { add(programmatic, Row.NAME { add(ascendingButton, descendingButton, clearButton) }, directionReadout.root) }) },
        )

        body.append(sorting.root)
    }

    // endregion

    // region Row details, empty state, menus, focus and scrolling

    internal fun appendGridFeatures() {
        appendGridRowDetails()
        appendGridEmptyState()
        appendGridMenus()
        appendGridFocusAndScroll()
        appendGridDragAndDrop()
        appendGridSelection()
        appendGridStyling()
        appendGridLazyColumns()
    }

    private fun appendGridRowDetails() {
        val details = section({ it.detailsHeading }, { it.detailsHint })

        // Details open on the active item.
        val clickGrid = grid()
        clickGrid.fill(people(5))
        clickGrid.addTheme(GridVariants.rowStripes)
        val clickName = VaadinTagName.gridColumn { path = "displayName" }
        header(clickName) { it.columnName }
        clickGrid.append(clickName, VaadinTagName.gridColumn { path = "profession" })
        clickGrid.rowDetailsRenderer = { root, _, model -> root.append(PersonDetails.NAME { show(model.item) }) }
        clickGrid.listen(GridEvents.activeItemChanged) { event ->
            val item = event.detail.value
            if (item == null) {
                clickGrid.detailsOpenedItems = emptyArray()
            } else {
                clickGrid.detailsOpenedItems = arrayOf(item)
            }
        }
        details.body.append(ExampleBox.NAME { bindCaption { it.clickDetailsCaption }; add(clickGrid) })

        // A frozen column with a toggle button.
        val toggleGrid = grid()
        toggleGrid.fill(people(5))
        toggleGrid.rowDetailsRenderer = { root, _, model -> root.append(PersonDetails.NAME { show(model.item) }) }
        val openedItems = mutableListOf<JsAny>()
        val toggleColumn = VaadinTagName.gridColumn {
            width = "80px"
            flexGrow = 0.0
            frozen = true
            renderer = { root, _, model ->
                val copy = GridTexts.translations.current
                val open = model.detailsOpened == true
                root.append(
                    VaadinTagName.button { textContent = "" }.addTheme(ButtonVariants.tertiary, ButtonVariants.icon).apply {
                        ariaLabel = copy.toggleDetails
                        ariaExpanded = if (open) AriaExpanded.`true` else AriaExpanded.`false`
                        append(VaadinTagName.icon { icon = if (open) "vaadin:angle-down" else "vaadin:angle-right" })
                        clickEvent.addHandler {
                            val item = model.item ?: return@addHandler
                            if (open) openedItems.remove(item) else openedItems.add(item)
                            toggleGrid.detailsOpenedItems = openedItems.toTypedArray()
                        }
                    },
                )
            }
        }
        val toggleName = VaadinTagName.gridColumn { path = "displayName" }
        header(toggleName) { it.columnName }
        toggleGrid.append(toggleColumn, toggleName, VaadinTagName.gridColumn { path = "profession" })
        details.body.append(ExampleBox.NAME { bindCaption { it.toggleCaption }; add(toggleGrid) })

        body.append(details.root)
    }

    private fun appendGridEmptyState() {
        val empty = section({ it.emptyHeading }, { it.emptyHint })
        val grid = grid(10.rem)
        val noEmployees =
            HtmlTagName.span().also { node ->
                node.slot = GridSlots.emptyState
                GridTexts.translations.bind(node) { node.textContent = it.noEmployees }
            }
        grid.append(
            VaadinTagName.gridColumn { path = "firstName" },
            VaadinTagName.gridColumn { path = "lastName" },
            VaadinTagName.gridColumn { path = "email" },
            VaadinTagName.gridColumn { path = "profession" },
            noEmployees,
        )
        empty.body.append(ExampleBox.NAME { add(grid) })
        body.append(empty.root)
    }

    private fun appendGridMenus() {
        val menus = section({ it.menusHeading }, { it.menusHint })

        val menuGrid = grid(16.rem)
        menuGrid.fill(people(6))
        menuGrid.append(
            VaadinTagName.gridColumn { path = "firstName" },
            VaadinTagName.gridColumn { path = "lastName" },
            VaadinTagName.gridColumn { path = "email" },
            VaadinTagName.gridColumn { path = "profession" },
        )
        val menu = VaadinTagName.contextMenu()
        var personName = ""
        menu.listen(ContextMenuEvents.itemSelected) { event ->
            menuPerson = personName
            menuValue = event.detail.value.text ?: ""
            showMenuSelection()
        }
        // The menu is the parent of the grid, so stopping propagation for header cells keeps the menu
        // closed there; setting the items in the same handler makes sure they match the clicked row.
        menuGrid.contextMenuEvent.addHandler { event: PointerEvent ->
            val context = menuGrid.getEventContext(event)
            if (context.section != GridEventSections.body || context.item == null) {
                event.stopPropagation()
                return@addHandler
            }
            personName = itemText(context.item, "displayName")
            val copy = GridTexts.translations.current
            menu.items = menuItems(copy.edit, copy.delete, copy.sendEmail, copy.call)
        }
        menu.append(menuGrid)
        menus.body.append(ExampleBox.NAME { bindCaption { it.menuCaption }; add(Col.NAME { add(menu, menuReadout.root) }) })

        val tooltipGrid = grid(16.rem)
        tooltipGrid.fill(people(6))
        val birthdayColumn = VaadinTagName.gridColumn {
            path = "birthday"
            renderer = { root, _, model -> root.textContent = birthdayText(itemText(model.item, "birthday")) }
        }
        header(birthdayColumn) { it.columnBirthday }
        val statusColumn = VaadinTagName.gridColumn {
            path = "status"
            renderer = { root, _, model ->
                val status = itemText(model.item, "status")
                root.append(
                    VaadinTagName.badge { textContent = status }
                        .addTheme(if (status == "Available") BadgeVariants.success else BadgeVariants.error),
                )
            }
        }
        header(statusColumn) { it.columnStatus }
        tooltipGrid.append(
            VaadinTagName.gridColumn { path = "firstName" },
            VaadinTagName.gridColumn { path = "lastName" },
            birthdayColumn,
            statusColumn,
        )
        val tooltip = VaadinTagName.tooltip().apply { slot = GridSlots.tooltip }
        // The generator runs for every cell the pointer enters; the column path decides the text.
        tooltip.generator = { context ->
            val copy = GridTexts.translations.current
            val path = js("(context) => context && context.column ? String(context.column.path) : ''")(context) as String
            val item = js("(context) => context && context.item ? context.item : null")(context)
            when (path) {
                "birthday" -> copy.age(ageOf(itemPathText(item, "birthday")))
                "status" -> itemPathText(item, "status")
                else -> itemText(item, "firstName")
            }
        }
        tooltipGrid.append(tooltip)
        menus.body.append(ExampleBox.NAME { bindCaption { it.tooltipCaption }; add(tooltipGrid) })

        body.append(menus.root)
    }

    private fun appendGridFocusAndScroll() {
        val focusSection = section({ it.focusHeading }, { it.focusHint })

        val focusGrid = grid(16.rem)
        focusGrid.fill(people(8))
        focusGrid.append(
            VaadinTagName.gridColumn { path = "firstName" },
            VaadinTagName.gridColumn { path = "lastName" },
            VaadinTagName.gridColumn { path = "email" },
            VaadinTagName.gridColumn { path = "profession" },
        )
        GridTexts.translations.bind(focusInfo) { focusInfo.label = it.focusInfoLabel }
        focusInfo.inlineStyle.width = 100.pct
        focusInfo.inlineStyle.marginTop = `var`(LumoCustomProperties.SPACE_L)
        focusGrid.listen(GridEvents.cellFocus) { event ->
            val copy = GridTexts.translations.current
            val context = focusGrid.getEventContext(event)
            focusSectionName = context.section?.let { js("(section) => String(section)")(it) as String } ?: copy.notAvailable
            focusRow = context.index?.let { "${it.toInt()}" } ?: copy.notAvailable
            focusColumn = context.column?.path ?: copy.notAvailable
            focusPerson = itemText(context.item, "displayName").ifEmpty { copy.notAvailable }
            showFocus()
        }
        focusSection.body.append(ExampleBox.NAME { bindCaption { it.focusCaption }; add(Col.NAME { add(focusGrid, focusInfo) }) })

        val scrollGrid = grid(14.rem)
        val rows = (1..200).map { """{"name": "Row $it"}""" }
        scrollGrid.items = jsArray<JsAny>("[${rows.joinToString(", ")}]")
        val scrollName = VaadinTagName.gridColumn { path = "name" }
        header(scrollName) { it.rowName }
        scrollGrid.append(scrollName)
        val scrollLog = EventLog(4)

        val goFirst = VaadinTagName.button().addTheme(ButtonVariants.tertiary)
        GridTexts.translations.bind(goFirst) { goFirst.textContent = it.goRow1 }
        goFirst.clickEvent.addHandler {
            scrollGrid.scrollToIndex(0.0)
            scrollLog.add("scrollToIndex(0)")
        }
        val goFiftieth = VaadinTagName.button().addTheme(ButtonVariants.tertiary)
        GridTexts.translations.bind(goFiftieth) { goFiftieth.textContent = it.goRow50 }
        goFiftieth.clickEvent.addHandler {
            scrollGrid.scrollToIndex(49.0)
            scrollLog.add("scrollToIndex(49)")
        }
        val goLast = VaadinTagName.button().addTheme(ButtonVariants.tertiary)
        GridTexts.translations.bind(goLast) { goLast.textContent = it.goRow200 }
        goLast.clickEvent.addHandler {
            scrollGrid.scrollToIndex(199.0)
            scrollLog.add("scrollToIndex(199)")
        }

        focusSection.body.append(
            ExampleBox.NAME { bindCaption { it.scrollCaption }; add(Col.NAME { add(scrollGrid, Row.NAME { add(goFirst, goFiftieth, goLast) }, scrollLog.root) }) },
        )

        body.append(focusSection.root)
    }

    // endregion

    // region Drag and drop

    private fun appendGridDragAndDrop() {
        val drag = section({ it.dragHeading }, { it.dragHint })

        // Row reordering.
        val reorderItems = people(6).toMutableList()
        val reorderGrid = grid(14.rem)
        reorderGrid.fill(reorderItems)
        reorderGrid.rowsDraggable = true
        var draggedId = -1
        val reorderName = VaadinTagName.gridColumn { path = "displayName" }
        header(reorderName) { it.columnName }
        reorderGrid.append(reorderName, VaadinTagName.gridColumn { path = "profession" })
        reorderGrid.listen(GridEvents.gridDragstart) { event ->
            draggedId = itemId(event.detail.draggedItems.firstOrNull())
            reorderGrid.dropMode = GridDropModes.between
        }
        reorderGrid.listen(GridEvents.gridDragend) { reorderGrid.dropMode = null }
        reorderGrid.listen(GridEvents.gridDrop) { event ->
            val targetId = itemId(event.detail.dropTargetItem)
            val below = event.detail.dropLocation == GridDropLocations.below
            val draggedPerson = reorderItems.firstOrNull { it.id == draggedId }
            val targetPerson = reorderItems.firstOrNull { it.id == targetId }
            if (draggedPerson != null && targetPerson != null && draggedPerson != targetPerson) {
                reorderItems.remove(draggedPerson)
                reorderItems.add(reorderItems.indexOf(targetPerson) + if (below) 1 else 0, draggedPerson)
                reorderGrid.fill(reorderItems)
            }
            draggedId = -1
            reorderGrid.dropMode = null
        }
        drag.body.append(ExampleBox.NAME { bindCaption { it.reorderCaption }; add(reorderGrid) })

        // Moving rows between two grids.
        val panelOne = people(8).take(4).toMutableList()
        val panelTwo = people(8).drop(4).toMutableList()
        var draggedPersonId = -1
        val firstPanel = dragGrid(panelOne, onDragStart = { draggedPersonId = it })
        val secondPanel = dragGrid(panelTwo, onDragStart = { draggedPersonId = it })
        cells += firstPanel
        cells += secondPanel

        fun moveBetween(source: MutableList<Person>, target: MutableList<Person>) {
            val person = source.firstOrNull { it.id == draggedPersonId } ?: return
            source.remove(person)
            target.add(person)
            firstPanel.fill(panelOne)
            secondPanel.fill(panelTwo)
            draggedPersonId = -1
        }

        firstPanel.listen(GridEvents.gridDrop) { moveBetween(panelTwo, panelOne) }
        secondPanel.listen(GridEvents.gridDrop) { moveBetween(panelOne, panelTwo) }
        drag.body.append(ExampleBox.NAME { bindCaption { it.betweenCaption }; add(Row.NAME { add(firstPanel, secondPanel) }) })

        // Drag and drop filters.
        val filterItems = people(6).toMutableList()
        val filterGrid = grid(14.rem)
        filterGrid.fill(filterItems)
        filterGrid.rowsDraggable = true
        filterGrid.dragFilter = { model -> itemId(model.item) % 2 == 1 }
        filterGrid.dropFilter = { model -> itemFlag(model.item, "subscriber") }
        val filterDragName = VaadinTagName.gridColumn { path = "displayName" }
        header(filterDragName) { it.columnName }
        val filterDragSubscriber = VaadinTagName.gridColumn { path = "subscriber" }
        header(filterDragSubscriber) { it.columnSubscriber }
        filterGrid.append(filterDragName, filterDragSubscriber)
        drag.body.append(ExampleBox.NAME { bindCaption { it.dragFilterCaption }; add(filterGrid) })

        body.append(drag.root)
    }

    // endregion

    // region Selection and styling

    private fun appendGridSelection() {
        val selection = section({ it.selectionHeading }, { it.selectionHint })

        val singleGrid = grid(14.rem)
        singleGrid.fill(people(6))
        singleGrid.append(
            VaadinTagName.gridColumn { path = "firstName" },
            VaadinTagName.gridColumn { path = "lastName" },
            VaadinTagName.gridColumn { path = "email" },
        )
        singleGrid.listen(GridEvents.activeItemChanged) { event ->
            val item = event.detail.value
            if (item == null) {
                singleGrid.selectedItems = emptyArray()
                singleName = null
            } else {
                singleGrid.selectedItems = arrayOf(item)
                singleName = itemText(item, "displayName")
            }
            showSingleSelection()
        }
        selection.body.append(ExampleBox.NAME { bindCaption { it.singleCaption }; add(Col.NAME { add(singleGrid, singleReadout.root) }) })

        val multiGrid = grid(14.rem)
        multiGrid.fill(people(6))
        multiGrid.append(
            VaadinTagName.gridSelectionColumn(),
            VaadinTagName.gridColumn { path = "firstName" },
            VaadinTagName.gridColumn { path = "lastName" },
            VaadinTagName.gridColumn { path = "email" },
        )
        multiGrid.listen(GridEvents.selectedItemsChanged) {
            multiNames = multiGrid.selectedItems.map { itemText(it, "displayName") }
            showMultiSelection()
        }
        selection.body.append(ExampleBox.NAME { bindCaption { it.multiCaption }; add(Col.NAME { add(multiGrid, multiReadout.root) }) })

        val rangeGrid = grid(14.rem)
        rangeGrid.itemIdPath = "id"
        rangeGrid.fill(people(8))
        rangeGrid.append(
            VaadinTagName.gridSelectionColumn(),
            VaadinTagName.gridColumn { path = "firstName" },
            VaadinTagName.gridColumn { path = "lastName" },
            VaadinTagName.gridColumn { path = "email" },
        )
        var anchorId = -1
        rangeGrid.listen(GridEvents.itemToggle) { event ->
            val toggledId = itemId(event.detail.item)
            val selected = event.detail.selected
            val shift = event.detail.shiftKey
            if (anchorId < 0) anchorId = toggledId
            if (shift) {
                val anchor = rangeGrid.items?.toList()?.indexOfFirst { itemId(it) == anchorId } ?: -1
                val current = rangeGrid.items?.toList()?.indexOfFirst { itemId(it) == toggledId } ?: -1
                if (anchor >= 0 && current >= 0) {
                    val from = minOf(anchor, current)
                    val to = maxOf(anchor, current)
                    val range = rangeGrid.items?.toList()?.subList(from, to + 1) ?: emptyList()
                    range.forEach { item ->
                        if (selected) rangeSelectedIds.add(itemId(item)) else rangeSelectedIds.remove(itemId(item))
                    }
                    rangeGrid.selectedItems = rangeGrid.items?.filter { rangeSelectedIds.contains(itemId(it)) }?.toTypedArray() ?: emptyArray()
                }
            } else {
                if (selected) rangeSelectedIds.add(toggledId) else rangeSelectedIds.remove(toggledId)
            }
            anchorId = toggledId
            showRangeSelection()
        }
        selection.body.append(ExampleBox.NAME { bindCaption { it.rangeCaption }; add(Col.NAME { add(rangeGrid, rangeReadout.root) }) })

        body.append(selection.root)
    }

    private fun appendGridStyling() {
        val styling = section({ it.stylingHeading }, { it.stylingHint })

        val variantColumns =
            listOf(
                GridVariants.rowStripes,
                GridVariants.noRowBorders,
                GridVariants.columnBorders,
                GridVariants.noBorder,
                GridVariants.compact,
            )
        styling.body.append(
            ExampleBox.NAME { bindCaption { it.variantsCaption }; add(Grid.NAME { show(260); add(*variantColumns.map { variant -> Col.NAME { add(HtmlTagName.p().apply { textContent = variant.name }, themedGrid(variant)) } }.toTypedArray()) }) },
        )

        val wrapped = grid(12.rem)
        wrapped.fill(people(5))
        wrapped.addTheme(GridVariants.wrapCellContent)
        val wrappedAddress = VaadinTagName.gridColumn {
            renderer = { root, _, model ->
                root.textContent =
                    listOf("street", "city", "zip", "state").joinToString(" ") { itemPathText(model.item, "address.$it") }
            }
        }
        header(wrappedAddress) { it.columnAddress }
        wrapped.append(VaadinTagName.gridColumn { path = "firstName" }, VaadinTagName.gridColumn { path = "lastName" }, wrappedAddress)
        styling.body.append(ExampleBox.NAME { bindCaption { it.wrapCaption }; add(wrapped) })

        val partGrid = grid(14.rem)
        partGrid.items = gridItems(people(6), withRating = true)
        val ratingColumn = VaadinTagName.gridColumn {
            renderer = { root, _, model -> root.textContent = fixed2(itemRating(model.item)) }
        }
        header(ratingColumn) { it.columnRating }
        partGrid.append(VaadinTagName.gridColumn { path = "lastName" }, VaadinTagName.gridColumn { path = "profession" }, ratingColumn)
        partGrid.cellPartNameGenerator = { column, model ->
            var parts = ""
            if (headerStartsWith(column, GridTexts.translations.current.columnRating)) parts += " font-weight-bold"
            val rating = itemRating(model.item)
            parts +=
                when {
                    rating >= 8.0 -> " high-rating"
                    rating <= 4.0 -> " low-rating"
                    else -> ""
                }
            parts
        }
        styling.body.append(ExampleBox.NAME { bindCaption { it.dynamicCaption }; add(partGrid) })

        val headerGrid = grid(12.rem)
        headerGrid.fill(people(6))
        val avgRating = textNode({ it.avgRating })
        val headerRating = VaadinTagName.gridColumn {
            headerPartName = "rating-header"
            footerPartName = "rating-footer"
            renderer = { root, _, model -> root.textContent = fixed2(itemRating(model.item)) }
            footerRenderer = { root, _ -> root.replaceChildren(avgRating) }
        }
        header(headerRating) { it.columnRating }
        headerGrid.append(
            VaadinTagName.gridColumn { path = "firstName" },
            VaadinTagName.gridColumn { path = "lastName" },
            VaadinTagName.gridColumn { path = "profession" },
            headerRating,
        )
        styling.body.append(ExampleBox.NAME { bindCaption { it.headerFooterCaption }; add(headerGrid) })

        body.append(styling.root)
    }

    private fun appendGridLazyColumns() {
        val lazy = section({ it.lazyHeading }, { it.lazyHint })
        val grid = grid(12.rem)
        grid.columnRendering = ColumnRenderings.lazy
        grid.fill(people(6))
        val columns = mutableListOf<HTMLElement>()
        columns +=
            VaadinTagName.gridColumn {
                frozen = true
                renderer = { root, _, model -> root.textContent = "Row ${model.index.toInt()}" }
            }
        for (index in 0 until 100) {
            columns +=
                VaadinTagName.gridColumn {
                    header = "Col $index"
                    dataIndexAttr.value = index
                    renderer = { root, column, model -> root.textContent = "${column.dataIndexAttr.value} - ${model.index.toInt()}" }
                }
        }
        grid.append(*columns.toTypedArray())
        lazy.body.append(ExampleBox.NAME { add(grid) })
        body.append(lazy.root)
    }

    companion object : GridPageDefaultReference() {        val ENTRY: CatalogEntry =
            CatalogEntry(
                id = "grid",
                group = Groups.DATA,
                meta =
                    PageMeta(
                        title = bi("Grid", "Grid"),
                        summary =
                            bi(
                                "数据表格：列、绑定数据、排序、行详情、选择、拖放、样式与懒渲染。",
                                "Data table: columns, data binding, sorting, row details, selection, drag and " +
                                    "drop, styling and lazy rendering.",
                            ),
                        docsUrl = "${Catalog.DOCS_BASE}/grid",
                        sourcePath = "pages/data/GridPage.kt",
                    ),
                kitPage = { GridPage.NAME() },
            )

}
}
