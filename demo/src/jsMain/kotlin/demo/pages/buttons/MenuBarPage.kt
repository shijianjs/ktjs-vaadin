package demo.pages.buttons

import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.demo.page.Row
import io.github.shijianjs.ktjs.demo.page.Col
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.vaadin.menubar.MenuBarSlots
import io.github.shijianjs.ktjs.vaadin.themablemixin.addTheme
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.demo.marker.dataTestAttr
import demo.CatalogEntry
import demo.Catalog
import demo.Groups
import demo.bi
import demo.ui.EventLog
import demo.ui.PageFrame
import demo.ui.PageMeta
import demo.ui.Readout
import demo.ui.jsObject
import demo.ui.listen
import js.objects.unsafeJso
import kotlin.js.unsafeCast
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.icons.registerVaadinIcons
import io.github.shijianjs.ktjs.vaadin.menubar.HTMLElementOrString
import io.github.shijianjs.ktjs.vaadin.menubar.MenuBarElement
import io.github.shijianjs.ktjs.vaadin.menubar.MenuBarEvents
import io.github.shijianjs.ktjs.dom.element.inlineStyle
import io.github.shijianjs.ktjs.vaadin.VaadinSharedCustomProperties
import io.github.shijianjs.ktjs.vaadin.menubar.MenuBarI18n
import io.github.shijianjs.ktjs.vaadin.menubar.MenuBarItem
import io.github.shijianjs.ktjs.vaadin.menubar.MenuBarItemElement
import io.github.shijianjs.ktjs.vaadin.menubar.SubMenuItem
import io.github.shijianjs.ktjs.vaadin.menubar.createMenuBarItem
import io.github.shijianjs.ktjs.vaadin.switch.SwitchEvents
import web.cssom.pct
import web.dom.document
import web.cssom.functions.`var`
import web.cssom.rem
import web.html.HTMLElement
import web.html.HtmlTagName
import io.github.shijianjs.ktjs.vaadin.menubar.MenuBarVariants
import io.github.shijianjs.ktjs.vaadin.menubar.MenuBarVariant

internal class MenuBarPage : DemoPage() {

    private val frame = PageFrame(ENTRY)

    private val log = EventLog(6)

    private val readout = Readout("")

    private val copied = Readout("")

    /** The value last written to the clipboard; `null` until nothing has been copied. */
    private var copiedValue: String? = null

    /** The item last chosen in the basic example; `null` means nothing has been chosen. */
    private var selectedText: String? = null

    /** Menus whose `items` tree is rebuilt whenever the language changes. */
    private val menuFills: MutableList<Pair<MenuBarElement, (MenuBarTexts) -> Array<MenuBarItem>>> = mutableListOf()

    private fun items(menuBar: MenuBarElement, fill: (MenuBarTexts) -> Array<MenuBarItem>) {
        menuFills += menuBar to fill
    }

    /** The tree the checkable example currently shows, rebuilt from its builder. */
    private fun itemsFor(menuBar: MenuBarElement): Array<MenuBarItem> =
        menuFills.firstOrNull { it.first == menuBar }?.second?.invoke(menuBarTexts.current) ?: emptyArray()

    /** Whether the "Save automatically" entry of the checkable example is ticked. */
    private var checkedState: Boolean = true

    /** The menu bar whose `moreOptions` text is translated separately from its items. */
    private var localizedBarI18n: MenuBarElement? = null

    private val hoverSwitch = VaadinTagName.switch()
    private val tabSwitch = VaadinTagName.switch()
    private val disabledSwitch = VaadinTagName.switch()
    private val switchReadout = Readout("openOnHover=false · tabNavigation=true · disabled=false")
    private val reactiveBar = VaadinTagName.menuBar()

    private fun sync() {
        reactiveBar.openOnHover = hoverSwitch.checked
        reactiveBar.tabNavigation = tabSwitch.checked
        reactiveBar.disabled = disabledSwitch.checked
        switchReadout.set(
            "openOnHover=${hoverSwitch.checked} · tabNavigation=${tabSwitch.checked} · " +
                "disabled=${disabledSwitch.checked}",
        )
    }

    init {
        frame.mount(this)
        registerVaadinIcons()

        // --- Basic usage ----------------------------------------------------------------------------
        val basic = SectionBlock.NAME { show() }
        menuBarTexts.bind(basic.heading) { textContent = it.basicHeading }
        menuBarTexts.bind(basic.hint) { textContent = it.basicHint }
        val menuBar = VaadinTagName.menuBar()
        items(menuBar) { sharedMenuItems(it) }
        menuBar.dataTestAttr.value = "menu-bar"
        menuBar.listen(MenuBarEvents.itemSelected) { event ->
            val text = selectedMenuItem(event).text ?: ""
            selectedText = text
            showReadouts()
            log.add("item-selected · $text")
        }
        val eventCaption = HtmlTagName.p()
        menuBarTexts.bind(eventCaption) { eventCaption.textContent = it.eventLog }
        basic.body.append(
            ExampleBox.NAME { add(Col.NAME { add(menuBar, readout.root) }) },
            ExampleBox.NAME { add(Col.NAME { add(eventCaption, log.root) }) },
        )
        body.append(basic.root)

        // --- Checkable items ------------------------------------------------------------------------
        val checkable = SectionBlock.NAME { show() }
        menuBarTexts.bind(checkable.heading) { textContent = it.checkableHeading }
        menuBarTexts.bind(checkable.hint) { textContent = it.checkableHint }
        checkedState = true
        val checkBar = VaadinTagName.menuBar()
        items(checkBar) { copy ->
            menuItems(
                """
                [
                  {"text": "${copy.options}", "children": [
                    {"text": "${copy.saveAutomatically}", "checked": $checkedState},
                    {"text": "${copy.notifyWatchers}"}
                  ]}
                ]
                """.trimIndent(),
            )
        }
        checkBar.listen(MenuBarEvents.itemSelected) {
            // The tree is rebuilt for every language, so the toggled state lives here and is applied
            // whenever the tree is handed to the menu bar again.
            checkedState = !checkedState
            checkBar.items = itemsFor(checkBar)
        }
        checkable.body.append(ExampleBox.NAME { add(checkBar) })
        body.append(checkable.root)

        // --- Dividers -------------------------------------------------------------------------------
        val dividers = SectionBlock.NAME { show() }
        menuBarTexts.bind(dividers.heading) { textContent = it.dividersHeading }
        menuBarTexts.bind(dividers.hint) { textContent = it.dividersHint }
        val dividerBar = VaadinTagName.menuBar()
        items(dividerBar) { copy ->
            menuItems(
                """
                [
                  {"text": "${copy.share}", "children": [
                    {"text": "Facebook"}, {"text": "Twitter"}, {"text": "Instagram"},
                    {"component": "hr"},
                    {"text": "${copy.byEmail}"},
                    {"text": "${copy.getLink}"},
                    {"component": "hr"},
                    {"text": "${copy.setPermissions}"}
                  ]}
                ]
                """.trimIndent(),
            )
        }
        dividers.body.append(ExampleBox.NAME { add(dividerBar) })
        body.append(dividers.root)

        // --- Drop-down ------------------------------------------------------------------------------
        val dropDown = SectionBlock.NAME { show() }
        menuBarTexts.bind(dropDown.heading) { textContent = it.dropDownHeading }
        menuBarTexts.bind(dropDown.hint) { textContent = it.dropDownHint }
        val accountBar = VaadinTagName.menuBar()
        items(accountBar) { copy ->
            menuItems(
                """
                [
                  {"text": "John Smith", "children": [
                    {"text": "${copy.profile}"},
                    {"text": "${copy.account}"},
                    {"text": "${copy.preferences}"},
                    {"component": "hr"},
                    {"text": "${copy.signOut}"}
                  ]}
                ]
                """.trimIndent(),
            )
        }
        dropDown.body.append(ExampleBox.NAME { add(accountBar) })
        body.append(dropDown.root)

        // --- Icons ----------------------------------------------------------------------------------
        val icons = SectionBlock.NAME { show() }
        menuBarTexts.bind(icons.heading) { textContent = it.iconsHeading }
        menuBarTexts.bind(icons.hint) { textContent = it.iconsHint }
        val iconBar = VaadinTagName.menuBar()
        // The component items hold their own elements, so the icons and labels are rebuilt with the tree.
        fun shareChildren(copy: MenuBarTexts): Array<SubMenuItem> =
            arrayOf<SubMenuItem>(
                unsafeJso {
                    component = HTMLElementOrString(
                        menuBarItemElement(icon = "share", text = copy.byEmail, child = true),
                    )
                },
                unsafeJso {
                    component = HTMLElementOrString(
                        menuBarItemElement(icon = "link", text = copy.getLink, child = true),
                    )
                },
            )
        items(iconBar) { copy ->
            arrayOf(
                componentItem(
                    menuBarItemElement(label = copy.share, icon = "share"),
                    children = shareChildren(copy),
                ),
                componentItem(menuBarItemElement(label = copy.duplicate, icon = "copy")),
            )
        }
        iconBar.addTheme(MenuBarVariants.icon)
        val iconOnlyBar = VaadinTagName.menuBar()
        items(iconOnlyBar) { copy ->
            arrayOf(
                componentItem(menuBarItemElement(label = copy.view, icon = "eye")),
                componentItem(menuBarItemElement(label = copy.edit, icon = "pencil")),
                componentItem(
                    menuBarItemElement(label = copy.share, icon = "share"),
                    children = shareChildren(copy),
                ),
                componentItem(
                    menuBarItemElement(label = copy.move, icon = "folder"),
                    children =
                        arrayOf(
                            unsafeJso { text = copy.toFolder },
                            unsafeJso { text = copy.toTrash },
                        ),
                ),
                componentItem(menuBarItemElement(label = copy.duplicate, icon = "copy")),
            )
        }
        iconOnlyBar.addTheme(MenuBarVariants.tertiaryInline)
        val comboBar = VaadinTagName.menuBar()
        items(comboBar) { copy ->
            arrayOf(
                unsafeJso { text = copy.save },
                componentItem(
                    menuBarItemElement(label = copy.otherSaveOptions, icon = "chevron-down"),
                    children =
                        arrayOf(
                            unsafeJso { text = copy.saveAsDraft },
                            unsafeJso { text = copy.saveAsCopy },
                            unsafeJso { text = copy.saveAndPublish },
                        ),
                ),
            )
        }
        comboBar.addTheme(MenuBarVariants.icon, MenuBarVariants.primary)
        val iconsWithTextCaption = HtmlTagName.p()
        menuBarTexts.bind(iconsWithTextCaption) { iconsWithTextCaption.textContent = it.iconsWithText }
        val iconOnlyCaption = HtmlTagName.p()
        menuBarTexts.bind(iconOnlyCaption) { iconOnlyCaption.textContent = it.iconOnly }
        val comboCaption = HtmlTagName.p()
        menuBarTexts.bind(comboCaption) { comboCaption.textContent = it.comboButtons }
        icons.body.append(
            ExampleBox.NAME { add(Col.NAME { add(iconsWithTextCaption, iconBar) }) },
            ExampleBox.NAME { add(Col.NAME { add(iconOnlyCaption, iconOnlyBar) }) },
            ExampleBox.NAME { add(Col.NAME { add(comboCaption, comboBar) }) },
        )
        body.append(icons.root)

        // --- Custom item data -----------------------------------------------------------------------
        val customData = SectionBlock.NAME { show() }
        menuBarTexts.bind(customData.heading) { textContent = it.customDataHeading }
        menuBarTexts.bind(customData.hint) { textContent = it.customDataHint }
        val copyBar = VaadinTagName.menuBar()
        items(copyBar) { copy ->
            menuItems(
                """
                [
                  {"text": "${copy.copy}", "children": [
                    {"text": "${copy.copyAsPlainText}", "value": "Menu Bar"},
                    {"text": "${copy.copyAsHtml}", "value": "<h1>Menu Bar</h1>"},
                    {"text": "${copy.copyAsMarkdown}", "value": "# Menu Bar"}
                  ]}
                ]
                """.trimIndent(),
            )
        }
        copyBar.listen(MenuBarEvents.itemSelected) { event ->
            val item = selectedMenuItem(event)
            val value = js("(item) => item.value || ''")(item) as String
            if (value.isNotEmpty()) {
                js("(text) => { try { if (navigator.clipboard) navigator.clipboard.writeText(text); } catch (e) {} }")(value)
                copiedValue = value
                showReadouts()
            }
        }
        customData.body.append(ExampleBox.NAME { add(Col.NAME { add(copyBar, copied.root) }) })
        body.append(customData.root)

        // --- Disabled items -------------------------------------------------------------------------
        val disabled = SectionBlock.NAME { show() }
        menuBarTexts.bind(disabled.heading) { textContent = it.disabledHeading }
        menuBarTexts.bind(disabled.hint) { textContent = it.disabledHint }
        val disabledBar = VaadinTagName.menuBar()
        items(disabledBar) { copy ->
            menuItems(
                """
                [
                  {"text": "${copy.view}"},
                  {"text": "${copy.edit}", "disabled": true},
                  {"text": "${copy.share}", "children": [
                    {"text": "${copy.byEmail}", "disabled": true},
                    {"text": "${copy.getLink}"}
                  ]}
                ]
                """.trimIndent(),
            )
        }
        disabled.body.append(ExampleBox.NAME { add(disabledBar) })
        body.append(disabled.root)

        // --- Class names ----------------------------------------------------------------------------
        val classNames = SectionBlock.NAME { show() }
        menuBarTexts.bind(classNames.heading) { textContent = it.classNamesHeading }
        menuBarTexts.bind(classNames.hint) { textContent = it.classNamesHint }
        val classBar = VaadinTagName.menuBar()
        items(classBar) { copy ->
            menuItems(
                """
                [
                  {"text": "${copy.view}", "className": "custom"},
                  {"text": "${copy.edit}"},
                  {"text": "${copy.share}", "children": [
                    {"text": "${copy.byEmail}", "className": "custom"},
                    {"text": "${copy.getLink}"}
                  ]}
                ]
                """.trimIndent(),
            )
        }
        classNames.body.append(ExampleBox.NAME { add(classBar) })
        body.append(classNames.root)

        // --- Drop-down indicators -------------------------------------------------------------------
        val indicators = SectionBlock.NAME { show() }
        menuBarTexts.bind(indicators.heading) { textContent = it.indicatorsHeading }
        menuBarTexts.bind(indicators.hint) { textContent = it.indicatorsHint }
        val indicatorBar = VaadinTagName.menuBar().addTheme(MenuBarVariants.dropdownIndicators)
        items(indicatorBar) { sharedMenuItems(it) }
        indicators.body.append(ExampleBox.NAME { add(indicatorBar) })
        body.append(indicators.root)

        // --- Overflow -------------------------------------------------------------------------------
        val overflow = SectionBlock.NAME { show() }
        menuBarTexts.bind(overflow.heading) { textContent = it.overflowHeading }
        menuBarTexts.bind(overflow.hint) { textContent = it.overflowHint }
        val split = VaadinTagName.splitLayout()
        split.inlineStyle.height = 6.rem
        val splitBar = VaadinTagName.menuBar()
        items(splitBar) { sharedMenuItems(it) }
        val splitHint = HtmlTagName.p()
        menuBarTexts.bind(splitHint) { splitHint.textContent = it.moveSplitter }
        split.append(splitBar, splitHint)
        overflow.body.append(ExampleBox.NAME { add(split) })
        body.append(overflow.root)

        // --- Right-aligned --------------------------------------------------------------------------
        val rightAligned = SectionBlock.NAME { show() }
        menuBarTexts.bind(rightAligned.heading) { textContent = it.rightAlignedHeading }
        menuBarTexts.bind(rightAligned.hint) { textContent = it.rightAlignedHint }
        val rightBar = VaadinTagName.menuBar().addTheme(MenuBarVariants.alignEnd)
        items(rightBar) { sharedMenuItems(it) }
        rightBar.inlineStyle.width = 100.pct
        rightAligned.body.append(ExampleBox.NAME { add(rightBar) })
        body.append(rightAligned.root)

        // --- Style variants -------------------------------------------------------------------------
        val styles = SectionBlock.NAME { show() }
        menuBarTexts.bind(styles.heading) { textContent = it.stylesHeading }
        menuBarTexts.bind(styles.hint) { textContent = it.stylesHint }
        fun menuBarVariant(copy: (MenuBarTexts) -> String, vararg variants: MenuBarVariant): HTMLElement {
            val bar = VaadinTagName.menuBar()
            items(bar) { copyTexts ->
                menuItems("""[{"text": "${copy(copyTexts)}", "children": [{"text": "${copyTexts.itemText}"}]}]""")
            }
            return bar.addTheme(*variants)
        }
        styles.body.append(
            ExampleBox.NAME { add(Row.NAME { add(menuBarVariant({ it.defaultVariant }), menuBarVariant({ it.tertiaryVariant }, MenuBarVariants.tertiary), menuBarVariant({ it.primaryVariant }, MenuBarVariants.primary), menuBarVariant({ it.smallVariant }, MenuBarVariants.small)) }) },
        )
        body.append(styles.root)

        // --- Internationalization -------------------------------------------------------------------
        val i18nSection = SectionBlock.NAME { show() }
        menuBarTexts.bind(i18nSection.heading) { textContent = it.i18nHeading }
        menuBarTexts.bind(i18nSection.hint) { textContent = it.i18nHint }
        val localizedBar = VaadinTagName.menuBar()
        items(localizedBar) { sharedMenuItems(it) }
        localizedBar.i18n = unsafeJso<MenuBarI18n> { moreOptions = menuBarTexts.current.moreActions }
        localizedBarI18n = localizedBar
        i18nSection.body.append(ExampleBox.NAME { add(localizedBar) })
        body.append(i18nSection.root)

        // --- Tooltips -------------------------------------------------------------------------------
        val tooltips = SectionBlock.NAME { show() }
        menuBarTexts.bind(tooltips.heading) { textContent = it.tooltipsHeading }
        menuBarTexts.bind(tooltips.hint) { textContent = it.tooltipsHint }
        val tooltipBar = VaadinTagName.menuBar()
        items(tooltipBar) { copy ->
            arrayOf(
                componentItem(menuBarItemElement(label = copy.view, icon = "eye"), tooltip = copy.view),
                componentItem(menuBarItemElement(label = copy.edit, icon = "pencil"), tooltip = copy.edit),
                componentItem(
                    menuBarItemElement(label = copy.move, icon = "folder"),
                    tooltip = copy.move,
                    children =
                        arrayOf(
                            unsafeJso {
                                text = copy.toFolderEllipsis
                                tooltip = copy.chooseFolder
                            },
                            unsafeJso {
                                text = copy.toArchive
                                tooltip = copy.moveToArchive
                                tooltipPosition = "end"
                            },
                        ),
                ),
                componentItem(menuBarItemElement(label = copy.duplicate, icon = "copy"), tooltip = copy.duplicate),
                unsafeJso {
                    component = HTMLElementOrString(menuBarItemElement(label = copy.delete, icon = "trash"))
                    tooltip = copy.delete
                    this.disabled = true
                },
            )
        }
        tooltipBar.addTheme(MenuBarVariants.icon)
        tooltipBar.append(VaadinTagName.tooltip().apply { slot = MenuBarSlots.tooltip })
        tooltips.body.append(ExampleBox.NAME { add(tooltipBar) })
        body.append(tooltips.root)

        // --- Behaviour switches ---------------------------------------------------------------------
        val behaviour = SectionBlock.NAME { show() }
        menuBarTexts.bind(behaviour.heading) { textContent = it.behaviourHeading }
        menuBarTexts.bind(behaviour.hint) { textContent = it.behaviourHint }
        menuBarTexts.bind(hoverSwitch) { hoverSwitch.label = it.openOnHover }
        hoverSwitch.checked = false
        menuBarTexts.bind(tabSwitch) { tabSwitch.label = it.tabNavigation }
        tabSwitch.checked = true
        menuBarTexts.bind(disabledSwitch) { disabledSwitch.label = it.disabledSwitch }
        items(reactiveBar) { sharedMenuItems(it) }
        hoverSwitch.listen(SwitchEvents.checkedChanged) { sync() }
        tabSwitch.listen(SwitchEvents.checkedChanged) { sync() }
        disabledSwitch.listen(SwitchEvents.checkedChanged) { sync() }
        sync()

        behaviour.body.append(
            ExampleBox.NAME { add(Col.NAME { add(hoverSwitch, tabSwitch, disabledSwitch, reactiveBar, switchReadout.root) }) },
        )
        body.append(behaviour.root)

        menuBarTexts.bind(this) { showCopy(it) }
    }

    private fun showReadouts() {
        val copy = menuBarTexts.current
        readout.set(
            copy.clickedItem,
            selectedText ?: copy.nothingSelected,
        )
        copied.set(copy.copied, copiedValue ?: "")
        if (copiedValue == null) copied.set(copy.nothingCopied)
    }

    /** Writes the page's copy into the nodes that are not bound one by one. */
    private fun showCopy(copy: MenuBarTexts) {
        val meta = ENTRY.meta
        setTitle(meta.titleFor(copy.i18nLang))
        setSummary(meta.summaryFor(copy.i18nLang))

        menuFills.forEach { (bar, fill) -> bar.items = fill(copy) }
        localizedBarI18n?.let { bar -> bar.i18n = unsafeJso<MenuBarI18n> { moreOptions = copy.moreActions } }
        showReadouts()
    }

    companion object : MenuBarPageDefaultReference() {
        val ENTRY: CatalogEntry =
            CatalogEntry(
                id = "menu-bar",
                group = Groups.BUTTONS,
                meta =
                    PageMeta(
                        title = bi("Menu Bar", "Menu Bar"),
                        summary =
                            bi(
                                "横向菜单栏，支持子菜单、禁用项、悬停展开与键盘导航。",
                                "Horizontal menu bar with submenus, disabled items, hover expansion and keyboard " +
                                    "navigation.",
                            ),
                        docsUrl = "${Catalog.DOCS_BASE}/menu-bar",
                        sourcePath = "pages/buttons/MenuBarPage.kt",
                    ),
                kitPage = { MenuBarPage.NAME() },
            )

        /** Parses a declarative menu tree into the typed `items` array. */
        private fun menuItems(json: String): Array<MenuBarItem> = jsObject(json).unsafeCast<Array<MenuBarItem>>()
        private val english: MenuBarTexts =
            MenuBarTexts(
                i18nLang = Langs.EN,
                basicHeading = "Basic usage",
                basicHint = "items takes a tree; choosing an entry from an opened submenu fires item-selected.",
                nothingSelected = "No menu item selected",
                clickedItem = "Clicked item: ",
                eventLog = "Event log",
                checkableHeading = "Checkable items",
                checkableHint = "The application owns the checked state of sub-menu items: toggle it in " +
                    "item-selected and the component renders the mark.",
                options = "Options",
                saveAutomatically = "Save automatically",
                notifyWatchers = "Notify watchers",
                dividersHeading = "Dividers",
                dividersHint = "An item with component set to \"hr\" renders as a divider that groups sub-menu entries.",
                dropDownHeading = "Drop-down menu",
                dropDownHint = "With a single button the menu bar is a plain drop-down, the usual shape of an account " +
                    "menu.",
                iconsHeading = "Icons",
                iconsHint = "The component of an item accepts any element: here a vaadin-menu-bar-item holding an icon " +
                    "and text; theme=\"icon\" keeps only the icon in the buttons.",
                iconsWithText = "Icons with text",
                iconOnly = "Icon-only buttons",
                comboButtons = "Combo buttons",
                customDataHeading = "Custom item data",
                customDataHint = "Items can carry application fields (value here) that item-selected reads back; the " +
                    "example copies the text to the clipboard.",
                nothingCopied = "Nothing copied yet",
                copied = "Copied: ",
                disabledHeading = "Disabled items",
                disabledHint = "disabled works on top-level buttons and on sub-menu entries; disabled items cannot be " +
                    "chosen.",
                classNamesHeading = "Item class names",
                classNamesHint = "className is added to the generated button for finer-grained styling.",
                indicatorsHeading = "Drop-down indicators",
                indicatorsHint = "theme=\"dropdown-indicators\" adds a chevron to the buttons that have a submenu.",
                overflowHeading = "Overflow",
                overflowHint = "Buttons that no longer fit move into the overflow menu; drag the splitter to watch it " +
                    "happen.",
                moveSplitter = "Move the splitter to see overflow",
                rightAlignedHeading = "Right-aligned",
                rightAlignedHint = "theme=\"end-aligned\" pushes the buttons to the trailing edge, as in a toolbar.",
                stylesHeading = "Style variants",
                stylesHint = "Top-level buttons use the tertiary look by default; compare primary and small below.",
                defaultVariant = "Default",
                tertiaryVariant = "Tertiary",
                primaryVariant = "Primary",
                smallVariant = "Small",
                itemText = "Item",
                i18nHeading = "Internationalization",
                i18nHint = "i18n overrides the built-in texts, such as moreOptions that screen readers announce for " +
                    "the overflow button.",
                moreActions = "More actions",
                tooltipsHeading = "Item tooltips",
                tooltipsHint = "Set tooltip on the items and add a slotted vaadin-tooltip; it shows on hover and " +
                    "keyboard focus.",
                chooseFolder = "Choose a destination folder",
                toArchive = "To archive",
                moveToArchive = "Move to archive",
                behaviourHeading = "Behaviour switches",
                behaviourHint = "openOnHover controls whether submenus open on hover; tabNavigation moves the Tab key " +
                    "between top-level items.",
                openOnHover = "openOnHover (open on hover)",
                tabNavigation = "tabNavigation (Tab key navigation)",
                disabledSwitch = "disabled (whole menu bar)",
                view = "View",
                edit = "Edit",
                share = "Share",
                onSocialMedia = "On social media",
                byEmail = "By email",
                getLink = "Get link",
                move = "Move",
                toFolder = "To folder",
                toFolderEllipsis = "To folder…",
                toTrash = "To trash",
                duplicate = "Duplicate",
                setPermissions = "Set permissions",
                profile = "Profile",
                account = "Account",
                preferences = "Preferences",
                signOut = "Sign out",
                save = "Save",
                otherSaveOptions = "Other save options",
                saveAsDraft = "Save as draft",
                saveAsCopy = "Save as copy",
                saveAndPublish = "Save and publish",
                copy = "Copy",
                copyAsPlainText = "Copy as plain text",
                copyAsHtml = "Copy as HTML",
                copyAsMarkdown = "Copy as Markdown",
                delete = "Delete",
            )
        private val chinese: MenuBarTexts =
            MenuBarTexts(
                i18nLang = Langs.ZH_HANS,
                basicHeading = "基本用法",
                basicHint = "items 接受树形结构；打开子菜单后选择一项会触发 item-selected。",
                nothingSelected = "尚未选择菜单项",
                clickedItem = "已点击：",
                eventLog = "事件流",
                checkableHeading = "可勾选项",
                checkableHint = "子菜单项的 checked 由应用自己维护：在 item-selected 里取反，组件按状态显示勾选标记。",
                options = "选项",
                saveAutomatically = "自动保存",
                notifyWatchers = "通知关注者",
                dividersHeading = "分隔线",
                dividersHint = "把 component 设为 \"hr\" 的条目渲染成分隔线，用来分组子菜单项。",
                dropDownHeading = "下拉菜单",
                dropDownHint = "只有一个按钮时，菜单栏就是普通的下拉菜单，常见于用户账户入口。",
                iconsHeading = "图标",
                iconsHint = "item 的 component 接受任意元素：这里放 vaadin-menu-bar-item，里面是图标加文字；" +
                    "theme=\"icon\" 让按钮只保留图标。",
                iconsWithText = "图标加文字",
                iconOnly = "只有图标",
                comboButtons = "组合按钮",
                customDataHeading = "自定义条目数据",
                customDataHint = "条目里可以带业务字段（这里是 value），item-selected 读出来后直接使用；示例把内容写进剪贴板。",
                nothingCopied = "尚未复制",
                copied = "已复制：",
                disabledHeading = "禁用项",
                disabledHint = "disabled 可以设在顶层按钮或子菜单项上，禁用的条目不能点击。",
                classNamesHeading = "自定义类名",
                classNamesHint = "className 加到生成的按钮上，配合主题样式做更细的定制。",
                indicatorsHeading = "展开指示器",
                indicatorsHint = "theme=\"dropdown-indicators\" 给带子菜单的按钮加上下拉箭头。",
                overflowHeading = "溢出折叠",
                overflowHint = "空间不足时，放不下的按钮收进溢出菜单；拖动分隔条可以看到折叠过程。",
                moveSplitter = "拖动分隔条观察溢出",
                rightAlignedHeading = "右对齐",
                rightAlignedHint = "theme=\"end-aligned\" 把按钮组靠右排列，适合放在工具栏末端。",
                stylesHeading = "样式变体",
                stylesHint = "顶层按钮默认使用 tertiary 外观；primary、small 与默认样式对比见下。",
                defaultVariant = "默认",
                tertiaryVariant = "三级",
                primaryVariant = "主要",
                smallVariant = "小号",
                itemText = "条目",
                i18nHeading = "本地化",
                i18nHint = "i18n 覆盖组件自带的文案，例如溢出按钮给屏幕阅读器读的 moreOptions。",
                moreActions = "更多操作",
                tooltipsHeading = "条目提示",
                tooltipsHint = "给每个条目设置 tooltip，再在菜单栏里放一个 slot=\"tooltip\" 的 vaadin-tooltip，" +
                    "悬停和键盘聚焦时都会显示。",
                chooseFolder = "选择目标文件夹",
                toArchive = "归档",
                moveToArchive = "移动到归档",
                behaviourHeading = "行为开关",
                behaviourHint = "openOnHover 决定子菜单是否悬停展开，tabNavigation 让 Tab 键在顶层项之间移动。",
                openOnHover = "openOnHover（悬停展开）",
                tabNavigation = "tabNavigation（Tab 键导航）",
                disabledSwitch = "disabled（整体禁用）",
                view = "视图",
                edit = "编辑",
                share = "共享",
                onSocialMedia = "在社交媒体上",
                byEmail = "通过邮件",
                getLink = "获取链接",
                move = "移动",
                toFolder = "到文件夹",
                toFolderEllipsis = "到文件夹…",
                toTrash = "到回收站",
                duplicate = "创建副本",
                setPermissions = "设置权限",
                profile = "个人资料",
                account = "账户",
                preferences = "偏好设置",
                signOut = "退出登录",
                save = "保存",
                otherSaveOptions = "其他保存选项",
                saveAsDraft = "存为草稿",
                saveAsCopy = "存为副本",
                saveAndPublish = "保存并发布",
                copy = "复制",
                copyAsPlainText = "复制为纯文本",
                copyAsHtml = "复制为 HTML",
                copyAsMarkdown = "复制为 Markdown",
                delete = "删除",
            )
        /** Item that was chosen in an `item-selected` event, read from the event detail. */
        private fun selectedMenuItem(event: web.events.Event): MenuBarItem =
            js("(event) => event.detail.value")(event).unsafeCast<MenuBarItem>()
        /** Builds one `vaadin-menu-bar-item` with an optional icon and text, used for `component` items. */
        private fun menuBarItemElement(
            label: String? = null,
            icon: String? = null,
            text: String? = null,
            child: Boolean = false,
        ): MenuBarItemElement {
            val item = createMenuBarItem()
            if (label != null) item.ariaLabel = label
            if (icon != null) {
                val iconElement = VaadinTagName.icon { this.icon = "vaadin:$icon" }
                if (child) {
                    iconElement.inlineStyle.width = 1.25.rem
                    iconElement.inlineStyle.height = 1.25.rem
                    iconElement.inlineStyle.marginRight = `var`(VaadinSharedCustomProperties.GAP_S)
                }
                item.append(iconElement)
            }
            if (text != null) item.append(document.createTextNode(text))
            return item
        }
        private fun componentItem(
            element: HTMLElement,
            tooltip: String? = null,
            children: Array<SubMenuItem>? = null,
        ): MenuBarItem =
            unsafeJso {
                component = HTMLElementOrString(element)
                if (tooltip != null) this.tooltip = tooltip
                if (children != null) this.children = children
            }
        private val menuBarTexts: Translations<MenuBarTexts> = Translations(
            english,
            chinese,
        )
        /** The shared "View / Edit / Share / Move / Duplicate" tree of the examples. */
        private fun sharedMenuItems(copy: MenuBarTexts): Array<MenuBarItem> =
            menuItems(
                """
                [
                  {"text": "${copy.view}"},
                  {"text": "${copy.edit}"},
                  {"text": "${copy.share}", "children": [
                    {"text": "${copy.onSocialMedia}", "children": [
                      {"text": "Facebook"}, {"text": "Twitter"}, {"text": "Instagram"}
                    ]},
                    {"text": "${copy.byEmail}"},
                    {"text": "${copy.getLink}"}
                  ]},
                  {"text": "${copy.move}", "children": [
                    {"text": "${copy.toFolder}"},
                    {"text": "${copy.toTrash}"}
                  ]},
                  {"text": "${copy.duplicate}"}
                ]
                """.trimIndent(),
            )
    }
}
