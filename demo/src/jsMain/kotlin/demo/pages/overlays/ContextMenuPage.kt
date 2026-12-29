package demo.pages.overlays

import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.demo.page.Row
import io.github.shijianjs.ktjs.demo.page.Col
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.vaadin.menubar.MenuBarSlots
import web.cssom.TextAlign
import web.cssom.functions.`var`
import web.cssom.Border
import web.cssom.LineStyle
import web.cssom.center
import web.cssom.dashed
import web.cssom.px
import web.html.HTMLElement
import web.html.HtmlTagName
import io.github.shijianjs.ktjs.dom.element.inlineStyle
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.vaadin.VaadinSharedCustomProperties
import io.github.shijianjs.ktjs.vaadin.lumostyles.LumoCustomProperties
import io.github.shijianjs.ktjs.vaadin.themablemixin.addTheme
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.demo.marker.dataTestAttr
import demo.CatalogEntry
import demo.Catalog
import demo.Groups
import demo.bi
import demo.pages.fixtures.people
import demo.ui.PageFrame
import demo.ui.PageMeta
import demo.ui.Readout
import demo.ui.RecordedLog
import demo.ui.jsArray
import demo.ui.listen
import io.github.shijianjs.ktjs.dom.css.cssSheet
import web.cssom.CSSStyleSheet
import js.objects.unsafeJso
import kotlin.js.JsAny
import kotlin.js.js
import kotlin.js.unsafeCast
import io.github.shijianjs.ktjs.vaadin.contextmenu.ContextMenuElement
import io.github.shijianjs.ktjs.vaadin.contextmenu.ContextMenuEvents
import io.github.shijianjs.ktjs.vaadin.contextmenu.ContextMenuItemData
import io.github.shijianjs.ktjs.vaadin.contextmenu.HTMLElementOrString
import io.github.shijianjs.ktjs.vaadin.menubar.MenuBarItem
import io.github.shijianjs.ktjs.dom.css.dsl.className
import io.github.shijianjs.ktjs.dom.css.dsl.compound
import io.github.shijianjs.ktjs.dom.css.dsl.invoke
import io.github.shijianjs.ktjs.dom.css.dsl.tag
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import web.cssom.ClassName
import io.github.shijianjs.ktjs.vaadin.button.ButtonVariants
import io.github.shijianjs.ktjs.vaadin.menubar.MenuBarVariants

internal class ContextMenuPage : DemoPage() {

    private val frame = PageFrame(ENTRY)

    private val log = RecordedLog<String>(5)

    private val menu = VaadinTagName.contextMenu()

    private val clickMenu = VaadinTagName.contextMenu()

    private val classMenu = VaadinTagName.contextMenu()

    private val copyMenu = VaadinTagName.contextMenu()

    private val tooltipMenu = VaadinTagName.contextMenu()

    /** Each menu plus how to fill its `items` in any language; component menus are filled once. */
    private val menus: MutableList<Pair<ContextMenuElement, (ContextMenuTexts) -> Array<ContextMenuItemData>>> =
        mutableListOf()

    private val assigneeReadout = Readout("")

    private val assigneeValue = HtmlTagName.span { textContent = "Abigail Lewis" }

    private val copyReadout = Readout("")

    private var copied: String? = null

    private val fileColumn = VaadinTagName.gridColumn { path = "name" }

    private val sizeColumn = VaadinTagName.gridColumn { path = "size"; width = "6rem" }

    private val fileItemsBuilder = { copy: ContextMenuTexts ->
        arrayOf(entry(copy.view), entry(copy.edit), entry(copy.delete))
    }

    init {
        frame.mount(this)
        addSheet(MENU_SHEET)

        fun entryList(build: (ContextMenuTexts) -> Array<ContextMenuItemData>): (ContextMenuTexts) -> Array<ContextMenuItemData> =
            build

        val primaryItems = entryList { copy ->
            arrayOf(
                entry(copy.view),
                entry(copy.copy),
                entry(copy.paste, disabled = true),
                entry(copy.more, children = arrayOf(entry(copy.exportCsv), entry(copy.exportJson))),
            )
        }

        val basic = SectionBlock.NAME { show() }
        contextMenuTexts.bind(basic.heading) { textContent = it.rightClickHeading }
        contextMenuTexts.bind(basic.hint) { textContent = it.rightClickHint }
        // The right-click target: a dashed box that reads as "click me", inline because nothing else on
        // the page shares it.
        val surface = HtmlTagName.div().apply {
            inlineStyle.padding = `var`(LumoCustomProperties.SPACE_L)
            inlineStyle.border = Border(1.px, LineStyle.dashed, `var`(LumoCustomProperties.CONTRAST_20PCT))
            inlineStyle.borderRadius = `var`(LumoCustomProperties.BORDER_RADIUS_L)
            inlineStyle.textAlign = TextAlign.center
        }
        contextMenuTexts.bind(surface) { surface.textContent = it.surface }
        surface.dataTestAttr.value = "context-menu-surface"
        menu.openOn = "contextmenu"
        menu.listenOn = surface
        menus += menu to primaryItems
        menu.listen(ContextMenuEvents.itemSelected) {
            log.add("selected") { _ -> contextMenuTexts.current.selectedLine }
        }
        menu.listen(ContextMenuEvents.openedChanged) {
            log.add("open=${menu.opened}") { token -> contextMenuTexts.current.openedLine(token.endsWith("true")) }
        }
        basic.body.append(ExampleBox.NAME { add(Col.NAME { add(surface, log.root, menu) }) })
        body.append(basic.root)

        val gridSection = SectionBlock.NAME { show() }
        contextMenuTexts.bind(gridSection.heading) { textContent = it.gridRowsHeading }
        contextMenuTexts.bind(gridSection.hint) { textContent = it.gridRowsHint }
        val rowMenu = VaadinTagName.contextMenu()
        menus += rowMenu to { copy -> arrayOf(entry(copy.view), entry(copy.edit), entry(copy.delete)) }
        val rowTable = personGrid(people(5))
        rowTable.bindHeaders(contextMenuTexts, { it.firstNameHeader }, { it.lastNameHeader }, { it.emailHeader }, { it.professionHeader })
        rowMenu.append(rowTable.grid)
        gridSection.body.append(ExampleBox.NAME { add(rowMenu) })
        body.append(gridSection.root)

        val checkable = SectionBlock.NAME { show() }
        contextMenuTexts.bind(checkable.heading) { textContent = it.checkableHeading }
        contextMenuTexts.bind(checkable.hint) { textContent = it.checkableHint }
        val assignees =
            mutableListOf(
                unsafeJso<ContextMenuItemData> { text = "Abigail Lewis"; checked = true },
                unsafeJso<ContextMenuItemData> { text = "Allison Torres"; checked = false },
                unsafeJso<ContextMenuItemData> { text = "Anna Myers"; checked = false },
                unsafeJso<ContextMenuItemData> { text = "Lauren Wright"; checked = false },
            )
        val assigneeMenu = VaadinTagName.contextMenu()
        assigneeMenu.items = assignees.toTypedArray()
        val assigneeLabel = HtmlTagName.span()
        contextMenuTexts.bind(assigneeLabel) { assigneeLabel.textContent = it.assigneePrefix }
        assigneeLabel.append(assigneeValue)
        assigneeMenu.append(assigneeLabel)
        assigneeMenu.listen(ContextMenuEvents.itemSelected) {
            val chosen = js("(event) => event.detail.value.text")(it.unsafeCast<Any>()) as String
            assignees.forEach { item -> item.checked = item.text == chosen }
            assigneeValue.textContent = chosen
            showAssignee()
        }
        checkable.body.append(ExampleBox.NAME { add(Col.NAME { add(assigneeMenu, assigneeReadout.root) }) })
        body.append(checkable.root)

        val classNames = SectionBlock.NAME { show() }
        contextMenuTexts.bind(classNames.heading) { textContent = it.classNamesHeading }
        contextMenuTexts.bind(classNames.hint) { textContent = it.classNamesHint }
        classMenu.openOn = "click"
        menus += classMenu to { copy ->
            arrayOf(
                entry(copy.share),
                entry(copy.duplicate),
                entry(copy.delete, className = "custom"),
            )
        }
        val actionsButton = VaadinTagName.button().addTheme(ButtonVariants.tertiary)
        contextMenuTexts.bind(actionsButton) { textContent = it.actions }
        classMenu.append(actionsButton)
        classNames.body.append(ExampleBox.NAME { add(classMenu) })
        body.append(classNames.root)

        val customData = SectionBlock.NAME { show() }
        contextMenuTexts.bind(customData.heading) { textContent = it.customDataHeading }
        contextMenuTexts.bind(customData.hint) { textContent = it.customDataHint }
        menus += copyMenu to { copy ->
            arrayOf(
                copyMenuItem(copy.copyAsPlain, "Context Menu"),
                copyMenuItem(copy.copyAsHtml, "<h1>Context Menu</h1>"),
                copyMenuItem(copy.copyAsMarkdown, "# Context Menu"),
            ).unsafeCast<Array<ContextMenuItemData>>()
        }
        val copyHint = HtmlTagName.p()
        contextMenuTexts.bind(copyHint) { copyHint.textContent = it.copyTextHint }
        copyMenu.append(Col.NAME { add(HtmlTagName.h2().apply { textContent = "Context Menu" }, copyHint) })
        copyMenu.listen(ContextMenuEvents.itemSelected) {
            copied = js("(event) => event.detail.value.value")(it.unsafeCast<JsAny>()) as String?
            showCopied()
        }
        customData.body.append(ExampleBox.NAME { add(Col.NAME { add(copyMenu, copyReadout.root) }) })
        body.append(customData.root)

        val dividers = SectionBlock.NAME { show() }
        contextMenuTexts.bind(dividers.heading) { textContent = it.dividersHeading }
        contextMenuTexts.bind(dividers.hint) { textContent = it.dividersHint }
        val dividerMenu = VaadinTagName.contextMenu()
        menus += dividerMenu to { copy ->
            arrayOf(
                entry(copy.preview),
                entry(copy.edit),
                divider(),
                entry(
                    copy.export,
                    children =
                        arrayOf(
                            entry("Portable Document Format (.pdf)"),
                            entry("Rich Text Format (.rtf)"),
                            entry("Plain text (.txt)"),
                        ),
                ),
                entry(copy.share, children = arrayOf(entry(copy.copyLink), entry(copy.email))),
                divider(),
                entry(copy.delete, disabled = true),
            )
        }
        val dividerTable = personGrid(people(4))
        dividerTable.bindHeaders(contextMenuTexts, { it.firstNameHeader }, { it.lastNameHeader }, { it.emailHeader }, { it.professionHeader })
        dividerMenu.append(dividerTable.grid)
        dividers.body.append(ExampleBox.NAME { add(dividerMenu) })
        body.append(dividers.root)

        val leftClick = SectionBlock.NAME { show() }
        contextMenuTexts.bind(leftClick.heading) { textContent = it.leftClickHeading }
        contextMenuTexts.bind(leftClick.hint) { textContent = it.leftClickHint }
        val clickActions = VaadinTagName.button().addTheme(ButtonVariants.tertiary)
        contextMenuTexts.bind(clickActions) { textContent = it.actions }
        clickMenu.openOn = "click"
        clickMenu.listenOn = clickActions
        menus += clickMenu to primaryItems
        leftClick.body.append(ExampleBox.NAME { add(Row.NAME { add(clickActions, clickMenu) }) })
        body.append(leftClick.root)

        val customItems = SectionBlock.NAME { show() }
        contextMenuTexts.bind(customItems.heading) { textContent = it.customItemsHeading }
        contextMenuTexts.bind(customItems.hint) { textContent = it.customItemsHint }
        fun menuItem(iconName: String, copy: (ContextMenuTexts) -> String): ContextMenuItemData {
            val row = VaadinTagName.contextMenuItem()
            row.append(
                VaadinTagName.icon { icon = iconName }.also { iconElement ->
                    iconElement.inlineStyle.color = `var`(VaadinSharedCustomProperties.TEXT_COLOR_SECONDARY)
                    iconElement.inlineStyle.marginInlineEnd = `var`(VaadinSharedCustomProperties.GAP_S)
                },
            )
            val labelNode = HtmlTagName.span()
            contextMenuTexts.bind(labelNode) { labelNode.textContent = copy(it) }
            row.append(labelNode)
            return componentEntry(row)
        }
        val assignChildren =
            people(3)
                .map { person ->
                    val row = VaadinTagName.contextMenuItem()
                    row.append(VaadinTagName.avatar { img = person.pictureUrl; name = person.displayName })
                    row.append(HtmlTagName.span { textContent = person.displayName })
                    componentEntry(row)
                }
                .toTypedArray()
        val presentMenu = VaadinTagName.contextMenu()
        presentMenu.items =
            arrayOf(
                menuItem("vaadin:file-search") { it.open },
                componentEntry(
                    VaadinTagName.contextMenuItem().apply {
                        append(VaadinTagName.icon { icon = "vaadin:user-check" })
                        val assignLabel = HtmlTagName.span()
                        contextMenuTexts.bind(assignLabel) { assignLabel.textContent = it.assign }
                        append(assignLabel)
                    },
                    children = assignChildren,
                ),
                divider(),
                menuItem("vaadin:trash") { it.delete },
            )
        val presentTable = personGrid(people(4))
        presentTable.bindHeaders(contextMenuTexts, { it.firstNameHeader }, { it.lastNameHeader }, { it.emailHeader }, { it.professionHeader })
        presentMenu.append(presentTable.grid)
        customItems.body.append(ExampleBox.NAME { add(presentMenu) })
        body.append(customItems.root)

        val tooltips = SectionBlock.NAME { show() }
        contextMenuTexts.bind(tooltips.heading) { textContent = it.tooltipsHeading }
        contextMenuTexts.bind(tooltips.hint) { textContent = it.tooltipsHint }
        menus += tooltipMenu to { copy ->
            arrayOf(
                entry(copy.edit, tooltip = copy.tooltipEdit),
                entry(
                    copy.share,
                    children =
                        arrayOf(
                            entry(copy.copyLink, tooltip = copy.tooltipCopyLink),
                            entry(copy.email, tooltip = copy.tooltipEmail, tooltipPosition = "end"),
                        ),
                ),
            )
        }
        tooltipMenu.append(VaadinTagName.tooltip().also { it.slot = MenuBarSlots.tooltip })
        val tooltipTable = personGrid(people(4))
        tooltipTable.bindHeaders(contextMenuTexts, { it.firstNameHeader }, { it.lastNameHeader }, { it.emailHeader }, { it.professionHeader })
        tooltipMenu.append(tooltipTable.grid)
        tooltips.body.append(ExampleBox.NAME { add(tooltipMenu) })
        body.append(tooltips.root)

        val bestPractice = SectionBlock.NAME { show() }
        contextMenuTexts.bind(bestPractice.heading) { textContent = it.bestPracticeHeading }
        contextMenuTexts.bind(bestPractice.hint) { textContent = it.bestPracticeHint }
        val filesMenu = VaadinTagName.contextMenu()
        menus += filesMenu to fileItemsBuilder
        contextMenuTexts.bind(fileColumn) { fileColumn.header = it.fileHeader }
        contextMenuTexts.bind(sizeColumn) { sizeColumn.header = it.sizeHeader }
        val filesGrid = VaadinTagName.grid()
        filesGrid.allRowsVisible = true
        filesGrid.items =
            jsArray<JsAny>(
                """
                [
                  {"name": "Annual Report.docx", "size": "24 MB"},
                  {"name": "Financials.xlsx", "size": "42 MB"}
                ]
                """.trimIndent(),
            )
        filesGrid.append(
            fileColumn,
            sizeColumn,
            VaadinTagName.gridColumn {
                width = "4rem"
                flexGrow = 0.0
                renderer = { container, _, _ ->
                    val menuBar = VaadinTagName.menuBar { addTheme(MenuBarVariants.tertiary) }
                    menuBar.items = fileItemsBuilder(contextMenuTexts.current).unsafeCast<Array<MenuBarItem>>()
                    container.append(menuBar)
                }
            },
        )
        filesMenu.append(filesGrid)
        bestPractice.body.append(ExampleBox.NAME { add(filesMenu) })
        body.append(bestPractice.root)

        contextMenuTexts.bind(this) { showCopy(it) }
    }

    private fun showAssignee() {
        assigneeReadout.set(contextMenuTexts.current.assigneePrefix, assigneeValue.textContent ?: "")
    }

    private fun showCopied() {
        val value = copied
        copyReadout.set(if (value == null) contextMenuTexts.current.nothingCopied else contextMenuTexts.current.copiedPrefix + value)
    }

    /** Writes the page's copy into the nodes that are not bound one by one. */
    private fun showCopy(copy: ContextMenuTexts) {
        val meta = ENTRY.meta
        setTitle(meta.titleFor(copy.i18nLang))
        setSummary(meta.summaryFor(copy.i18nLang))

        menus.forEach { (menuNode, fill) -> menuNode.items = fill(contextMenuTexts.current) }
        showAssignee()
        showCopied()
        log.replay("selected")
    }

    companion object : ContextMenuPageDefaultReference() {
        val ENTRY: CatalogEntry =
            CatalogEntry(
                id = "context-menu",
                group = Groups.OVERLAYS,
                meta =
                    PageMeta(
                        title = bi("Context Menu", "Context Menu"),
                        summary =
                            bi(
                                "右键 / 点击菜单：items 是树形结构，选择后触发 item-selected。",
                                "Right-click or click menu: items form a tree and choosing one fires item-selected.",
                            ),
                        docsUrl = "${Catalog.DOCS_BASE}/context-menu",
                        sourcePath = "pages/overlays/ContextMenuPage.kt",
                    ),
                kitPage = { ContextMenuPage.NAME() },
            )

        // endregion

        // region Context menu

        /**
         * The class this page puts on the "delete" item through the menu data.
         *
         * `className` from the menu items API lands on the light-DOM item element, so the rule is a plain
         * attribute class selector inside the page's shadow tree.
         */
        private val CUSTOM: ClassName = ClassName("custom")
        private val english: ContextMenuTexts =
            ContextMenuTexts(
                i18nLang = Langs.EN,
                rightClickHeading = "Open on right-click",
                rightClickHint = "openOn defaults to contextmenu; listenOn points at the element that receives " +
                    "the event.",
                surface = "Right-click in this area",
                view = "View",
                copy = "Copy",
                paste = "Paste",
                more = "More",
                exportCsv = "Export as CSV",
                exportJson = "Export as JSON",
                selectedLine = "item-selected",
                openedLine = { "opened-changed · $it" },
                gridRowsHeading = "Menu on grid rows",
                gridRowsHint = "Put a grid inside a context-menu; right-clicking any row opens the menu for that " +
                    "area.",
                edit = "Edit",
                delete = "Delete",
                checkableHeading = "Checkable items",
                checkableHint = "checked marks the current item; the selection is read back after item-selected " +
                    "updates it.",
                assigneePrefix = "Assignee: ",
                classNamesHeading = "Custom class name",
                classNamesHint = "className lands on the item element, which page styles can use for destructive " +
                    "actions.",
                share = "Share",
                duplicate = "Duplicate",
                actions = "Actions",
                customDataHeading = "Custom item data",
                customDataHint = "An item can carry any extra fields; detail.value of item-selected is the " +
                    "clicked item object.",
                nothingCopied = "Nothing copied yet",
                copiedPrefix = "Copied: ",
                copyAsPlain = "Copy as plain text",
                copyAsHtml = "Copy as HTML",
                copyAsMarkdown = "Copy as Markdown",
                copyTextHint = "Right-click this text to copy it in a format.",
                dividersHeading = "Dividers and hierarchy",
                dividersHint = "An item whose component is \"hr\" renders a divider; children open a submenu.",
                preview = "Preview",
                export = "Export",
                copyLink = "Copy link",
                email = "Email",
                leftClickHeading = "Open on click",
                leftClickHint = "With openOn set to click the menu opens on a left click, which suits an actions " +
                    "button.",
                customItemsHeading = "Custom item rendering",
                customItemsHint = "component takes an element, so icons and avatars can be used directly.",
                open = "Open",
                assign = "Assign",
                tooltipsHeading = "Item tooltips",
                tooltipsHint = "The tooltip / tooltipPosition fields of the items work together with the tooltip " +
                    "slot of the context menu.",
                tooltipEdit = "Edit selected person",
                tooltipCopyLink = "Copy a shareable link to the clipboard",
                tooltipEmail = "Send the contact details by email",
                bestPracticeHeading = "Actions inside a grid",
                bestPracticeHint = "An inline actions button uses a Menu Bar; the same items array drives both " +
                    "the context menu and the inline button.",
                fileHeader = "File",
                sizeHeader = "Size",
                firstNameHeader = "First name",
                lastNameHeader = "Last name",
                emailHeader = "Email",
                professionHeader = "Profession",
            )
        private val chinese: ContextMenuTexts =
            ContextMenuTexts(
                i18nLang = Langs.ZH_HANS,
                rightClickHeading = "右键打开",
                rightClickHint = "openOn 默认是 contextmenu；listenOn 指向接收事件的元素。",
                surface = "在这个区域点击右键",
                view = "查看",
                copy = "复制",
                paste = "粘贴",
                more = "更多",
                exportCsv = "导出为 CSV",
                exportJson = "导出为 JSON",
                selectedLine = "item-selected",
                openedLine = { "opened-changed · $it" },
                gridRowsHeading = "表格行菜单",
                gridRowsHint = "把 grid 放进 context-menu，右键任意一行都能对这个区域设置菜单。",
                edit = "编辑",
                delete = "删除",
                checkableHeading = "勾选条目",
                checkableHint = "items 里的 checked 表示当前选中项；item-selected 里更新后在界面上回读。",
                assigneePrefix = "负责人：",
                classNamesHeading = "自定义类名",
                classNamesHint = "className 加到条目元素上，配合页面样式表达危险操作。",
                share = "分享",
                duplicate = "复制副本",
                actions = "操作",
                customDataHeading = "自定义条目数据",
                customDataHint = "条目可以带任意字段；item-selected 的 detail.value 就是被点击的条目对象。",
                nothingCopied = "尚未复制",
                copiedPrefix = "已复制：",
                copyAsPlain = "复制为纯文本",
                copyAsHtml = "复制为 HTML",
                copyAsMarkdown = "复制为 Markdown",
                copyTextHint = "右键这段文字复制它的格式。",
                dividersHeading = "分隔线与层级",
                dividersHint = "component 设成 \"hr\" 的条目渲染成分隔线；children 生成子菜单。",
                preview = "预览",
                export = "导出",
                copyLink = "复制链接",
                email = "邮件",
                leftClickHeading = "左键打开",
                leftClickHint = "openOn 设为 click 时用左键展开，适合做「操作」按钮。",
                customItemsHeading = "自定义条目呈现",
                customItemsHint = "component 接受元素，可以直接放图标和头像。",
                open = "打开",
                assign = "指派",
                tooltipsHeading = "条目提示",
                tooltipsHint = "条目数据里的 tooltip / tooltipPosition 配合 context-menu 里的 tooltip 插槽生效。",
                tooltipEdit = "编辑选中的人",
                tooltipCopyLink = "把可分享的链接复制到剪贴板",
                tooltipEmail = "用邮件发送联系人信息",
                bestPracticeHeading = "表格中的操作",
                bestPracticeHint = "行内操作按钮用 Menu Bar 表达，同一个 items 数组既服务右键菜单也服务行内按钮。",
                fileHeader = "文件",
                sizeHeader = "大小",
                firstNameHeader = "名",
                lastNameHeader = "姓",
                emailHeader = "邮箱",
                professionHeader = "职务",
            )
        private fun copyMenuItem(text: String, value: String): CopyMenuItem =
            unsafeJso<CopyMenuItem> {
                this.text = text
                this.value = value
            }
        private val MENU_SHEET: CSSStyleSheet = cssSheet {
            compound(tag(VaadinTagName.contextMenuItem), className(CUSTOM)).invoke { color = `var`(LumoCustomProperties.ERROR_TEXT_COLOR) }
        }
        /** An entry whose content is a node the caller assembled. */
        private fun componentEntry(
            node: HTMLElement,
            children: Array<ContextMenuItemData>? = null,
        ): ContextMenuItemData =
            unsafeJso {
                component = HTMLElementOrString(node)
                this.children = children
            }

        /** One menu entry: a label, optionally disabled, with a submenu, a class or a tooltip. */
        private fun entry(
            text: String,
            disabled: Boolean = false,
            children: Array<ContextMenuItemData>? = null,
            className: String? = null,
            tooltip: String? = null,
            tooltipPosition: String? = null,
        ): ContextMenuItemData =
            unsafeJso {
                this.text = text
                this.disabled = disabled
                this.children = children
                this.className = className
                this.tooltip = tooltip
                this.tooltipPosition = tooltipPosition
            }

        /** A divider entry. */
        private fun divider(): ContextMenuItemData =
            unsafeJso { component = HTMLElementOrString("hr") }

        private val contextMenuTexts: Translations<ContextMenuTexts> = Translations(
            english,
            chinese,
        )
    }
}

// endregion
