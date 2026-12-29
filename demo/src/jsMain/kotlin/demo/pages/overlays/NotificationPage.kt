package demo.pages.overlays

import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.demo.page.Row
import io.github.shijianjs.ktjs.demo.page.Col
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.vaadin.horizontallayout.HorizontalLayoutSlots
import web.cssom.AlignItems
import web.cssom.center
import web.cssom.px
import web.cssom.rem
import web.html.HtmlTagName
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.vaadin.themablemixin.addTheme
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import demo.CatalogEntry
import demo.Catalog
import demo.Groups
import demo.bi
import demo.ui.PageFrame
import demo.ui.PageMeta
import demo.ui.RecordedLog
import demo.ui.listen
import js.objects.unsafeJso
import io.github.shijianjs.ktjs.dom.element.inlineStyle
import io.github.shijianjs.ktjs.vaadin.VaadinSharedCustomProperties
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.notification.Notification
import io.github.shijianjs.ktjs.vaadin.notification.NotificationShowOptions
import web.dom.clickEvent
import web.cssom.functions.`var`
import web.dom.document
import web.events.addHandler
import web.html.HTMLElement
import web.keyboard.KeyboardEvent
import io.github.shijianjs.ktjs.vaadin.button.ButtonVariants
import io.github.shijianjs.ktjs.vaadin.horizontallayout.HorizontalLayoutVariants
import io.github.shijianjs.ktjs.vaadin.notification.NotificationVariants
import io.github.shijianjs.ktjs.vaadin.notification.NotificationVariant
import io.github.shijianjs.ktjs.vaadin.theme.name

internal class NotificationPage : DemoPage() {

    private val frame = PageFrame(ENTRY)

    private val actionLog = RecordedLog<String>(5)

    private val persistentBar = bar()

    private val successBar = bar()

    private val failedBar = bar()

    private val mentionBar = bar()

    private val undoBar = bar()

    private val linkBar = bar()

    private val retryBar = bar()

    private val keyboardBar = bar()

    private val goodBar = bar()

    private val badBar = bar()

    /** Bars whose content is rebuilt on every language switch. */
    private val bars: MutableList<Pair<HTMLElement, (NotificationTexts) -> Unit>> = mutableListOf()

    private val persistentNote = VaadinTagName.notification()

    private val successNote = VaadinTagName.notification()

    private val failedNote = VaadinTagName.notification()

    private val mentionNote = VaadinTagName.notification()

    private val undoNote = VaadinTagName.notification()

    private val linkNote = VaadinTagName.notification()

    private val retryNote = VaadinTagName.notification()

    private val keyboardNote = VaadinTagName.notification()

    private val goodNote = VaadinTagName.notification()

    private val badNote = VaadinTagName.notification()

    private val undoRow = HtmlTagName.div()

    private val retryRow = HtmlTagName.div()

    private val recommendedCaption = HtmlTagName.p()
    private val discouragedCaption = HtmlTagName.p()

    /** Adds a filled row to [bar] and registers it for rebuilds. */
    private fun row(bar: HTMLElement, fill: (NotificationTexts, HTMLElement) -> Unit) {
        bars += bar to { copy -> bar.replaceChildren(); fill(copy, bar) }
    }

    private fun closeButton(bar: HTMLElement, copy: NotificationTexts, onClick: () -> Unit) {
        bar.append(CloseIcon.NAME { show(copy.close, onClick) }.also { it.slot = HorizontalLayoutSlots.end })
    }

    private fun actionButton(
        bar: HTMLElement,
        label: String,
        slotEnd: Boolean = true,
        onClick: () -> Unit,
    ) {
        val button = VaadinTagName.button { textContent = label }
        if (slotEnd) button.slot = HorizontalLayoutSlots.end
        button.clickEvent.addHandler { onClick() }
        bar.append(button)
    }

    private fun mutedSpan(text: String): HTMLElement =
        HtmlTagName.span().apply {
            textContent = text
            inlineStyle.fontSize = 0.875.rem
            inlineStyle.color = `var`(VaadinSharedCustomProperties.TEXT_COLOR_SECONDARY)
        }

    init {
        frame.mount(this)

        val positions = SectionBlock.NAME { show() }
        notificationTexts.bind(positions.heading) { textContent = it.positionsHeading }
        notificationTexts.bind(positions.hint) { textContent = it.positionsHint }
        val topEndButton = VaadinTagName.button().addTheme(ButtonVariants.tertiary)
        notificationTexts.bind(topEndButton) { textContent = it.topEnd }
        topEndButton.clickEvent.addHandler {
            Notification.show(
                notificationTexts.current.topEndMessage,
                unsafeJso<NotificationShowOptions> {
                    position = "top-end"
                    duration = 3000.0
                },
            )
        }
        val topCenterButton = VaadinTagName.button().addTheme(ButtonVariants.tertiary)
        notificationTexts.bind(topCenterButton) { textContent = it.topCenter }
        topCenterButton.clickEvent.addHandler {
            Notification.show(
                notificationTexts.current.topCenterMessage,
                unsafeJso<NotificationShowOptions> {
                    position = "top-center"
                    duration = 3000.0
                },
            )
        }
        val bottomCenterButton = VaadinTagName.button().addTheme(ButtonVariants.tertiary)
        notificationTexts.bind(bottomCenterButton) { textContent = it.bottomCenterDefault }
        bottomCenterButton.clickEvent.addHandler {
            Notification.show(notificationTexts.current.bottomCenterMessage)
        }
        positions.body.append(ExampleBox.NAME { add(Row.NAME { add(topEndButton, topCenterButton, bottomCenterButton) }) })
        body.append(positions.root)

        val allPositions = SectionBlock.NAME { show() }
        notificationTexts.bind(allPositions.heading) { textContent = it.allPositionsHeading }
        notificationTexts.bind(allPositions.hint) { textContent = it.allPositionsHint }
        val positionNames =
            listOf(
                "top-stretch",
                "top-start",
                "top-center",
                "top-end",
                "middle",
                "bottom-start",
                "bottom-center",
                "bottom-end",
                "bottom-stretch",
            )
        allPositions.body.append(
            ExampleBox.NAME { add(Row.NAME { add(*positionNames
                        .map { name ->
                            VaadinTagName.button { textContent = name }.addTheme(ButtonVariants.tertiary, ButtonVariants.small).apply {
                                clickEvent.addHandler {
                                    Notification.show(
                                        name,
                                        unsafeJso<NotificationShowOptions> { position = name },
                                    )
                                }
                            }
                        }
                        .toTypedArray()) }) },
        )
        body.append(allPositions.root)

        val themes = SectionBlock.NAME { show() }
        notificationTexts.bind(themes.heading) { textContent = it.themesHeading }
        notificationTexts.bind(themes.hint) { textContent = it.themesHint }

        // The buttons are collected into one row below.
        val themeRow = Row.NAME { }
        themes.body.append(themeRow)
        fun addThemeButton(theme: NotificationVariant, message: (NotificationTexts) -> String) {
            val button = VaadinTagName.button { textContent = theme.name }.addTheme(theme)
            button.clickEvent.addHandler {
                Notification.show(
                    message(notificationTexts.current),
                    unsafeJso<NotificationShowOptions> {
                        this.theme = theme.name
                        position = "bottom-end"
                    },
                )
            }
            themeRow.append(button)
        }
        addThemeButton(NotificationVariants.success) { it.saved }
        addThemeButton(NotificationVariants.error) { it.saveFailed }
        addThemeButton(NotificationVariants.contrast) { it.contrast }
        addThemeButton(NotificationVariants.info) { it.info }
        addThemeButton(NotificationVariants.warning) { it.warning }
        body.append(themes.root)

        val persistent = SectionBlock.NAME { show() }
        notificationTexts.bind(persistent.heading) { textContent = it.persistentHeading }
        notificationTexts.bind(persistent.hint) { textContent = it.persistentHint }
        persistentNote.duration = 0.0
        persistentNote.position = "middle"
        row(persistentBar) { copy, bar ->
            bar.append(HtmlTagName.p().apply { textContent = copy.persistentText })
            actionButton(bar, copy.close, slotEnd = false) { persistentNote.opened = false }
        }
        persistentNote.renderer = { root, _ -> root.append(persistentBar) }
        val showPersistent = VaadinTagName.button()
        notificationTexts.bind(showPersistent) { textContent = it.showPersistent }
        showPersistent.clickEvent.addHandler { persistentNote.opened = true }
        val hidePersistent = VaadinTagName.button().addTheme(ButtonVariants.tertiary)
        notificationTexts.bind(hidePersistent) { textContent = it.close }
        hidePersistent.clickEvent.addHandler { persistentNote.opened = false }
        persistent.body.append(ExampleBox.NAME { add(Row.NAME { add(showPersistent, hidePersistent, persistentNote) }) })
        body.append(persistent.root)

        val rich = SectionBlock.NAME { show() }
        notificationTexts.bind(rich.heading) { textContent = it.richHeading }
        notificationTexts.bind(rich.hint) { textContent = it.richHint }
        successNote.duration = 0.0
        successNote.position = "middle"
        successNote.addTheme(NotificationVariants.success)
        row(successBar) { copy, bar ->
            bar.append(VaadinTagName.icon { icon = "vaadin:check-circle" })
            bar.append(HtmlTagName.span { textContent = copy.submitted })
            actionButton(bar, copy.view, onClick = {})
            closeButton(bar, copy) { successNote.opened = false }
        }
        successNote.renderer = { root, _ -> root.append(successBar) }

        failedNote.duration = 0.0
        failedNote.position = "middle"
        failedNote.addTheme(NotificationVariants.error)
        row(failedBar) { copy, bar ->
            bar.append(VaadinTagName.icon { icon = "vaadin:warning" })
            bar.append(HtmlTagName.span { textContent = copy.reportFailed })
            actionButton(bar, copy.retry, onClick = {})
            closeButton(bar, copy) { failedNote.opened = false }
        }
        failedNote.renderer = { root, _ -> root.append(failedBar) }

        mentionNote.duration = 0.0
        mentionNote.position = "middle"
        row(mentionBar) { copy, bar ->
            bar.append(VaadinTagName.avatar { name = "Jason Bailey" })
            bar.append(HtmlTagName.span { textContent = copy.mentioned }.apply { append(HtmlTagName.a { textContent = copy.projectQ4; href = "#" }) })
            closeButton(bar, copy) { mentionNote.opened = false }
        }
        mentionNote.renderer = { root, _ -> root.append(mentionBar) }

        val showRich = VaadinTagName.button().addTheme(ButtonVariants.success)
        notificationTexts.bind(showRich) { textContent = it.showRich }
        showRich.clickEvent.addHandler { successNote.opened = true }
        val showFailed = VaadinTagName.button().addTheme(ButtonVariants.error)
        notificationTexts.bind(showFailed) { textContent = it.errorShort }
        showFailed.clickEvent.addHandler { failedNote.opened = true }
        val showMention = VaadinTagName.button().addTheme(ButtonVariants.tertiary)
        notificationTexts.bind(showMention) { textContent = it.mentionShort }
        showMention.clickEvent.addHandler { mentionNote.opened = true }
        rich.body.append(
            ExampleBox.NAME { add(Col.NAME { add(Row.NAME { add(showRich, showFailed, showMention) }, successNote, failedNote, mentionNote) }) },
        )
        body.append(rich.root)

        val actions = SectionBlock.NAME { show() }
        notificationTexts.bind(actions.heading) { textContent = it.actionsHeading }
        notificationTexts.bind(actions.hint) { textContent = it.actionsHint }
        undoNote.duration = 10000.0
        undoNote.position = "middle"
        row(undoBar) { copy, bar ->
            bar.append(HtmlTagName.span { textContent = copy.deletedTasks })
            actionButton(bar, copy.undo) {
                actionLog.add("undo") { _ -> notificationTexts.current.undoLine }
                undoNote.opened = false
            }
            closeButton(bar, copy) { undoNote.opened = false }
        }
        undoNote.renderer = { root, _ -> root.append(undoBar) }

        linkNote.duration = 0.0
        linkNote.position = "middle"
        row(linkBar) { copy, bar ->
            bar.append(
                HtmlTagName.span { textContent = copy.mentioned }.apply { append(HtmlTagName.a { textContent = copy.projectQ4; href = "#" }) },
            )
            closeButton(bar, copy) { linkNote.opened = false }
        }
        linkNote.renderer = { root, _ -> root.append(linkBar) }

        retryNote.duration = 0.0
        retryNote.position = "middle"
        retryNote.addTheme(NotificationVariants.error)
        row(retryBar) { copy, bar ->
            bar.append(HtmlTagName.span { textContent = copy.reportFailed })
            actionButton(bar, copy.retry) {
                actionLog.add("retry") { _ -> notificationTexts.current.retryLine }
                retryNote.opened = false
            }
            closeButton(bar, copy) { retryNote.opened = false }
        }
        retryNote.renderer = { root, _ -> root.append(retryBar) }

        val showUndo = VaadinTagName.button().addTheme(ButtonVariants.tertiary)
        notificationTexts.bind(showUndo) { textContent = it.undoNotification }
        showUndo.clickEvent.addHandler { undoNote.opened = true }
        val showLink = VaadinTagName.button().addTheme(ButtonVariants.tertiary)
        notificationTexts.bind(showLink) { textContent = it.linkNotification }
        showLink.clickEvent.addHandler { linkNote.opened = true }
        val showRetry = VaadinTagName.button().addTheme(ButtonVariants.error)
        notificationTexts.bind(showRetry) { textContent = it.retryNotification }
        showRetry.clickEvent.addHandler { retryNote.opened = true }
        actions.body.append(
            ExampleBox.NAME { add(Col.NAME { add(Row.NAME { add(showUndo, showLink, showRetry) }, undoNote, linkNote, retryNote, actionLog.root) }) },
        )
        body.append(actions.root)

        val keyboard = SectionBlock.NAME { show() }
        notificationTexts.bind(keyboard.heading) { textContent = it.keyboardHeading }
        notificationTexts.bind(keyboard.hint) { textContent = it.keyboardHint }
        keyboardNote.duration = 10000.0
        keyboardNote.position = "middle"
        row(keyboardBar) { copy, bar ->
            bar.append(HtmlTagName.span { textContent = copy.deletedTasks })
            actionButton(bar, copy.undoCtrlZ) { keyboardNote.opened = false }
        }
        keyboardNote.renderer = { root, _ -> root.append(keyboardBar) }
        // The listener lives on `document`, so it is registered once per page build and stops reacting
        // as soon as the notification is closed.
        document.listen(KEY_DOWN) { event: KeyboardEvent ->
            if (keyboardNote.opened && (event.metaKey || event.ctrlKey) && event.key == "z") {
                event.preventDefault()
                keyboardNote.opened = false
            }
        }
        val showKeyboard = VaadinTagName.button()
        notificationTexts.bind(showKeyboard) { textContent = it.showNotification }
        showKeyboard.clickEvent.addHandler { keyboardNote.opened = true }
        keyboard.body.append(ExampleBox.NAME { add(Col.NAME { add(showKeyboard, keyboardNote) }) })
        body.append(keyboard.root)

        val lengths = SectionBlock.NAME { show() }
        notificationTexts.bind(lengths.heading) { textContent = it.lengthsHeading }
        notificationTexts.bind(lengths.hint) { textContent = it.lengthsHint }
        notificationTexts.bind(recommendedCaption) { recommendedCaption.textContent = it.recommendedCaption }
        notificationTexts.bind(discouragedCaption) { discouragedCaption.textContent = it.discouragedCaption }
        goodNote.duration = 0.0
        goodNote.position = "middle"
        row(goodBar) { copy, bar ->
            bar.append(
                Col.NAME { add(HtmlTagName.span { textContent = copy.ariaName }, mutedSpan(copy.ariaText)) },
            )
            actionButton(bar, copy.view, onClick = {})
            closeButton(bar, copy) { goodNote.opened = false }
        }
        goodNote.renderer = { root, _ -> root.append(goodBar) }

        badNote.duration = 0.0
        badNote.position = "middle"
        row(badBar) { copy, bar ->
            bar.append(Col.NAME { add(HtmlTagName.span { textContent = copy.newMessageFrom }, mutedSpan(copy.longMessage)) })
            closeButton(bar, copy) { badNote.opened = false }
        }
        badNote.renderer = { root, _ -> root.append(badBar) }

        val showGood = VaadinTagName.button().addTheme(ButtonVariants.tertiary)
        notificationTexts.bind(showGood) { textContent = it.showRecommended }
        showGood.clickEvent.addHandler { goodNote.opened = true }
        val showBad = VaadinTagName.button().addTheme(ButtonVariants.tertiary)
        notificationTexts.bind(showBad) { textContent = it.showDiscouraged }
        showBad.clickEvent.addHandler { badNote.opened = true }
        lengths.body.append(
            ExampleBox.NAME { add(Col.NAME { add(recommendedCaption, showGood, goodNote) }) },
            ExampleBox.NAME { add(Col.NAME { add(discouragedCaption, showBad, badNote) }) },
        )
        body.append(lengths.root)

        notificationTexts.bind(this) { showCopy(it) }
    }

    /**
     * The horizontal bar the notification examples put into a notification's content slot — spaced,
     * centred, with a minimum width so the text does not jitter.
     *
     * The bar itself stays a `vaadin-horizontal-layout`, because the notification reads the nodes the
     * examples append to it as its own children; it is a page method so the DOM is never assembled by
     * a function standing outside the page component.
     */
    private fun bar(): HTMLElement {
        val bar = VaadinTagName.horizontalLayout { addTheme(HorizontalLayoutVariants.spacing) }
        bar.inlineStyle.alignItems = AlignItems.center
        bar.inlineStyle.minWidth = 300.px
        return bar
    }

    /** Writes the page's copy into the nodes that are not bound one by one. */
    private fun showCopy(copy: NotificationTexts) {
        val meta = ENTRY.meta
        setTitle(meta.titleFor(copy.i18nLang))
        setSummary(meta.summaryFor(copy.i18nLang))

        bars.forEach { (bar, fill) -> fill(notificationTexts.current) }
        actionLog.replay("undo")
    }

    companion object : NotificationPageDefaultReference() {
        val ENTRY: CatalogEntry =
            CatalogEntry(
                id = "notification",
                group = Groups.OVERLAYS,
                meta =
                    PageMeta(
                        title = bi("Notification", "Notification"),
                        summary =
                            bi(
                                "轻量提示：位置、时长、主题变体，以及需要手动关闭的常驻通知。",
                                "Short messages: position, duration, theme variants and persistent notices " +
                                    "that are closed by hand.",
                            ),
                        docsUrl = "${Catalog.DOCS_BASE}/notification",
                        sourcePath = "pages/overlays/NotificationPage.kt",
                    ),
                kitPage = { NotificationPage.NAME() },
            )

        // region Notification

        private val english: NotificationTexts =
            NotificationTexts(
                i18nLang = Langs.EN,
                positionsHeading = "Position and duration",
                positionsHint = "Notification.show shows a one-off message; options can set position, duration " +
                    "and theme.",
                topEnd = "Top end",
                topEndMessage = "Message at the top end",
                topCenter = "Top center",
                topCenterMessage = "Message at the top center",
                bottomCenterDefault = "Bottom center (default)",
                bottomCenterMessage = "Message at the bottom center",
                allPositionsHeading = "Every position",
                allPositionsHint = "position takes nine values: top / middle / bottom, each with three horizontal " +
                    "alignments; stretch spans the whole row.",
                themesHeading = "Theme variants",
                themesHint = "theme propagates to the inner notification-card.",
                saved = "Saved successfully",
                saveFailed = "Save failed",
                contrast = "Contrast message",
                info = "New project plan available",
                warning = "Your session is about to expire",
                persistentHeading = "Persistent notification",
                persistentHint = "With duration set to 0 the notification stays open; put a close button in the " +
                    "renderer.",
                persistentText = "This notification stays visible until it is closed.",
                close = "Close",
                showPersistent = "Show persistent notification",
                richHeading = "Rich notifications",
                richHint = "The renderer can hold icons, avatars, links and actions; the card is shared between " +
                    "the renderer and the component.",
                submitted = "Application submitted!",
                view = "View",
                reportFailed = "Failed to generate report",
                retry = "Retry",
                mentioned = "Jason Bailey mentioned you in",
                projectQ4 = "Project Q4",
                showRich = "Show rich notification",
                errorShort = "error",
                mentionShort = "mention",
                actionsHeading = "Notifications with actions",
                actionsHint = "Undo, retry and link actions all live in the renderer; a close button is an icon " +
                    "button.",
                deletedTasks = "5 tasks deleted",
                undo = "Undo",
                undoLine = "undo",
                retryLine = "retry",
                undoNotification = "Undo notification",
                linkNotification = "Link notification",
                retryNotification = "Retry notification",
                keyboardHeading = "Keyboard shortcut",
                keyboardHint = "Ctrl-Z (⌘-Z on macOS) undoes while the notification is open; the shortcut only works " +
                    "while it is visible.",
                undoCtrlZ = "Undo Ctrl-Z",
                showNotification = "Show notification",
                lengthsHeading = "Content length",
                lengthsHint = "Keep a notification to the outcome and one primary action; details belong on the " +
                    "page, not in a long paragraph.",
                ariaName = "Aria Bailey",
                ariaText = "Yeah, I know. But could you help me with...",
                newMessageFrom = "New message from Aria Bailey",
                longMessage = "Yeah, I know. But could you help me with this. I'm not sure where the bug is in my " +
                    "CSS? The checkmark doesn't get the right color. I'm trying to use the CSS custom properties " +
                    "from our design system, but for some reason it's not working.",
                recommendedCaption = "Do: outcome plus one action",
                discouragedCaption = "Don't: a whole paragraph in a notification",
                showRecommended = "Show recommended",
                showDiscouraged = "Show discouraged",
            )
        private val chinese: NotificationTexts =
            NotificationTexts(
                i18nLang = Langs.ZH_HANS,
                positionsHeading = "位置与时长",
                positionsHint = "Notification.show 是一次性提示；options 可以指定 position、duration 与 theme。",
                topEnd = "右上角",
                topEndMessage = "右上角的提示",
                topCenter = "顶部居中",
                topCenterMessage = "顶部居中的提示",
                bottomCenterDefault = "底部居中（默认）",
                bottomCenterMessage = "底部居中的提示",
                allPositionsHeading = "全部位置",
                allPositionsHint = "position 接受九种取值：顶部 / 中间 / 底部，各三种水平对齐，stretch 占满整行。",
                themesHeading = "主题变体",
                themesHint = "theme 会传播到内部的 notification-card。",
                saved = "保存成功",
                saveFailed = "保存失败",
                contrast = "对比色提示",
                info = "新项目计划已就绪",
                warning = "会话即将过期",
                persistentHeading = "常驻通知",
                persistentHint = "duration 设为 0 时不自动关闭，需要在 renderer 里放一个关闭按钮。",
                persistentText = "这条通知会一直显示，直到点击关闭。",
                close = "关闭",
                showPersistent = "显示常驻通知",
                richHeading = "富内容通知",
                richHint = "renderer 里可以放图标、头像、链接与操作按钮；通知卡片在 renderer 与组件之间共享。",
                submitted = "申请已提交！",
                view = "查看",
                reportFailed = "报表生成失败",
                retry = "重试",
                mentioned = "Jason Bailey 在",
                projectQ4 = "项目 Q4",
                showRich = "成功通知",
                errorShort = "错误通知",
                mentionShort = "提及通知",
                actionsHeading = "带操作的通知",
                actionsHint = "撤销、重试与链接操作都放在 renderer 里；关闭按钮用图标按钮表达。",
                deletedTasks = "已删除 5 个任务",
                undo = "撤销",
                undoLine = "撤销",
                retryLine = "重试",
                undoNotification = "撤销通知",
                linkNotification = "链接通知",
                retryNotification = "重试通知",
                keyboardHeading = "键盘快捷键",
                keyboardHint = "通知打开时按 Ctrl-Z（macOS 上是 ⌘-Z）也能撤销；快捷键只在通知可见时生效。",
                undoCtrlZ = "撤销 Ctrl-Z",
                showNotification = "显示通知",
                lengthsHeading = "内容长度",
                lengthsHint = "通知只放结论与一个主要操作；细节留在页面里，避免出现长段落。",
                ariaName = "Aria Bailey",
                ariaText = "好的，不过你能帮我……",
                newMessageFrom = "来自 Aria Bailey 的新消息",
                longMessage = "我知道，不过你能帮我看看吗？我不确定我的 CSS 里 bug 在哪里：勾选标记没有显示成正确的颜色，" +
                    "我用了设计系统的 CSS 自定义属性，但好像没有生效。",
                recommendedCaption = "推荐：一行结论 + 一个操作",
                discouragedCaption = "不推荐：整段对话塞进通知",
                showRecommended = "显示推荐示例",
                showDiscouraged = "显示不推荐示例",
            )
        private val notificationTexts: Translations<NotificationTexts> = Translations(
            english,
            chinese,
        )
        /**
         * `<vaadin-demo-close-icon>`: the cross button the notification examples put into their `end` slot.
         *
         * The host is what the notification slots, so `slot="end"` stays on it; the button and its icon sit
         * in the shadow root and the action is handed in as [show]'s callback.
         */

    }
}
