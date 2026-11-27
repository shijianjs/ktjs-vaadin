package demo.pages.overlays

import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.demo.page.Row
import io.github.shijianjs.ktjs.demo.page.Col
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.dom.element.invoke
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
import demo.ui.RecordedLog
import demo.ui.listen
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.confirmdialog.ConfirmDialogEvents
import web.dom.clickEvent
import web.events.addHandler
import io.github.shijianjs.ktjs.vaadin.button.ButtonVariants
import web.html.HtmlTagName

internal class ConfirmDialogPage : DemoPage() {

    private val frame = PageFrame(ENTRY)

    private val status = Readout("")

    private val deleteStatus = Readout("")

    private val exportStatus = Readout("")

    private var lastStatus: ((ConfirmDialogTexts) -> String)? = null

    private var lastDeleteStatus: ((ConfirmDialogTexts) -> String)? = null

    private var lastExportStatus: ((ConfirmDialogTexts) -> String)? = null

    /** The three-outcome dialog's history: every line is copy, so it is replayed on a switch. */
    private val threeLog = RecordedLog<ConfirmDialogTexts>(4)

    init {
        frame.mount(this)

        val basic = SectionBlock.NAME { show() }
        confirmDialogTexts.bind(basic.heading) { textContent = it.basicHeading }
        confirmDialogTexts.bind(basic.hint) { textContent = it.basicHint }
        val log = EventLog(6)
        val confirm = VaadinTagName.confirmDialog()
        confirm.dataTestAttr.value = "confirm-dialog-basic"
        confirmDialogTexts.bind(confirm) { confirm.header = it.deleteHeader }
        confirmDialogTexts.bind(confirm) { confirm.message = it.deleteMessage }
        confirmDialogTexts.bind(confirm) { confirm.confirmText = it.delete }
        confirmDialogTexts.bind(confirm) { confirm.cancelText = it.keep }
        confirmDialogTexts.bind(confirm) { confirm.rejectText = it.rejectButton }
        confirm.cancelButtonVisible = true
        confirm.listen(ConfirmDialogEvents.confirm) {
            log.add("confirm")
            lastStatus = { copy -> copy.deleted }
            showStatus()
        }
        confirm.listen(ConfirmDialogEvents.cancel) {
            log.add("cancel")
            lastStatus = { copy -> copy.canceled }
            showStatus()
        }
        confirm.listen(ConfirmDialogEvents.closed) { log.add("closed") }

        val openButton = VaadinTagName.button().addTheme(ButtonVariants.error).apply {
            clickEvent.addHandler {
                confirm.opened = true
                lastStatus = null
                showStatus()
            }
        }
        confirmDialogTexts.bind(openButton) { textContent = it.deleteRecord }
        basic.body.append(ExampleBox.NAME { add(Col.NAME { add(Row.NAME { add(openButton, status.root) }, confirm, log.root) }) })
        body.append(basic.root)

        val threeWay = SectionBlock.NAME { show() }
        confirmDialogTexts.bind(threeWay.heading) { textContent = it.threeHeading }
        confirmDialogTexts.bind(threeWay.hint) { textContent = it.threeHint }
        val threeWayDialog = VaadinTagName.confirmDialog()
        confirmDialogTexts.bind(threeWayDialog) { threeWayDialog.header = it.saveHeader }
        confirmDialogTexts.bind(threeWayDialog) { threeWayDialog.message = it.saveMessage }
        confirmDialogTexts.bind(threeWayDialog) { threeWayDialog.confirmText = it.save }
        confirmDialogTexts.bind(threeWayDialog) { threeWayDialog.rejectText = it.discard }
        confirmDialogTexts.bind(threeWayDialog) { threeWayDialog.cancelText = it.back }
        threeWayDialog.cancelButtonVisible = true
        threeWayDialog.rejectButtonVisible = true
        threeWayDialog.rejectTheme = "error tertiary"
        threeWayDialog.listen(ConfirmDialogEvents.confirm) {
            threeLog.add(confirmDialogTexts.current, { copy -> copy.logConfirmSave })
        }
        threeWayDialog.listen(ConfirmDialogEvents.reject) {
            threeLog.add(confirmDialogTexts.current, { copy -> copy.logRejectDiscard })
        }
        threeWayDialog.listen(ConfirmDialogEvents.cancel) {
            threeLog.add(confirmDialogTexts.current, { copy -> copy.logCancelBack })
        }

        val openThree = VaadinTagName.button().addTheme(ButtonVariants.tertiary).apply {
            clickEvent.addHandler { threeWayDialog.opened = true }
        }
        confirmDialogTexts.bind(openThree) { textContent = it.openThree }
        threeWay.body.append(
            ExampleBox.NAME { add(Col.NAME { add(openThree, threeWayDialog, threeLog.root) }) },
        )
        body.append(threeWay.root)

        val cancelSection = SectionBlock.NAME { show() }
        confirmDialogTexts.bind(cancelSection.heading) { textContent = it.cancelHeading }
        confirmDialogTexts.bind(cancelSection.hint) { textContent = it.cancelHint }
        val deleteDialog = VaadinTagName.confirmDialog()
        confirmDialogTexts.bind(deleteDialog) { deleteDialog.header = it.deleteReportHeader }
        confirmDialogTexts.bind(deleteDialog) { deleteDialog.message = it.deleteReportMessage }
        confirmDialogTexts.bind(deleteDialog) { deleteDialog.confirmText = it.delete }
        confirmDialogTexts.bind(deleteDialog) { deleteDialog.cancelText = it.cancelButton }
        confirmDialogTexts.bind(deleteDialog) { deleteDialog.rejectText = it.rejectButton }
        deleteDialog.confirmTheme = "error primary"
        deleteDialog.cancelButtonVisible = true
        deleteDialog.listen(ConfirmDialogEvents.confirm) {
            lastDeleteStatus = { copy -> copy.deleted }
            showDeleteStatus()
        }
        deleteDialog.listen(ConfirmDialogEvents.cancel) {
            lastDeleteStatus = { copy -> copy.canceled }
            showDeleteStatus()
        }
        val deleteReport = VaadinTagName.button().addTheme(ButtonVariants.error).apply {
            clickEvent.addHandler { deleteDialog.opened = true }
        }
        confirmDialogTexts.bind(deleteReport) { textContent = it.deleteReport }
        cancelSection.body.append(
            ExampleBox.NAME { add(Col.NAME { add(Row.NAME { add(deleteReport, deleteStatus.root) }, deleteDialog) }) },
        )
        body.append(cancelSection.root)

        val confirmOnlySection = SectionBlock.NAME { show() }
        confirmDialogTexts.bind(confirmOnlySection.heading) { textContent = it.confirmOnlyHeading }
        confirmDialogTexts.bind(confirmOnlySection.hint) { textContent = it.confirmOnlyHint }
        val exportDialog = VaadinTagName.confirmDialog()
        confirmDialogTexts.bind(exportDialog) { exportDialog.header = it.exportHeader }
        confirmDialogTexts.bind(exportDialog) { exportDialog.confirmText = it.ok }
        confirmDialogTexts.bind(exportDialog) { exportDialog.cancelText = it.cancelButton }
        confirmDialogTexts.bind(exportDialog) { exportDialog.rejectText = it.rejectButton }
        exportDialog.cancelButtonVisible = false
        exportDialog.listen(ConfirmDialogEvents.confirm) {
            lastExportStatus = { copy -> copy.acknowledged }
            showExportStatus()
        }
        val exportMessage = HtmlTagName.p()
        confirmDialogTexts.bind(exportMessage) { textContent = it.exportMessage }
        exportDialog.append(exportMessage)
        val exportReport = VaadinTagName.button().addTheme(ButtonVariants.tertiary).apply {
            clickEvent.addHandler { exportDialog.opened = true }
        }
        confirmDialogTexts.bind(exportReport) { textContent = it.exportReport }
        confirmOnlySection.body.append(
            ExampleBox.NAME { add(Col.NAME { add(Row.NAME { add(exportReport, exportStatus.root) }, exportDialog) }) },
        )
        body.append(confirmOnlySection.root)

        confirmDialogTexts.bind(this) { showCopy(it) }
    }

    /** Writes the page's copy into the nodes that are not bound one by one. */
    private fun showCopy(copy: ConfirmDialogTexts) {
        val meta = ENTRY.meta
        setTitle(meta.titleFor(copy.i18nLang))
        setSummary(meta.summaryFor(copy.i18nLang))

        showStatus()
        showDeleteStatus()
        showExportStatus()
        threeLog.replay(confirmDialogTexts.current)
    }

    private fun showStatus() {
        val copy = confirmDialogTexts.current
        status.set(copy.statusPrefix, lastStatus?.invoke(copy) ?: "")
    }

    private fun showDeleteStatus() {
        val copy = confirmDialogTexts.current
        deleteStatus.set(copy.statusPrefix, lastDeleteStatus?.invoke(copy) ?: "")
    }

    private fun showExportStatus() {
        val copy = confirmDialogTexts.current
        exportStatus.set(copy.statusPrefix, lastExportStatus?.invoke(copy) ?: "")
    }

    companion object : ConfirmDialogPageDefaultReference() {
        val ENTRY: CatalogEntry =
            CatalogEntry(
                id = "confirm-dialog",
                group = Groups.OVERLAYS,
                meta =
                    PageMeta(
                        title = bi("Confirm Dialog", "Confirm Dialog"),
                        summary =
                            bi(
                                "确认对话框：确认 / 取消 / 拒绝三种结果与对应事件。",
                                "Confirmation dialog: the confirm / cancel / reject outcomes and their events.",
                            ),
                        docsUrl = "${Catalog.DOCS_BASE}/confirm-dialog",
                        sourcePath = "pages/overlays/ConfirmDialogPage.kt",
                    ),
                kitPage = { ConfirmDialogPage.NAME() },
            )

        private val english: ConfirmDialogTexts =
            ConfirmDialogTexts(
                i18nLang = Langs.EN,
                basicHeading = "Basic usage",
                basicHint = "Confirm / cancel fire confirm and cancel respectively, followed by closed.",
                statusPrefix = "Status: ",
                deleted = "Deleted",
                canceled = "Canceled",
                deleteRecord = "Delete record",
                deleteHeader = "Delete this record?",
                deleteMessage = "This cannot be undone.",
                delete = "Delete",
                keep = "Keep",
                cancelButton = "Cancel",
                rejectButton = "Reject",
                threeHeading = "Three outcomes",
                threeHint = "rejectButtonVisible adds a third button, which fires reject.",
                saveHeader = "Save changes?",
                saveMessage = "You can save, discard or go back to keep editing.",
                save = "Save",
                discard = "Discard",
                back = "Back",
                logConfirmSave = "confirm → Save",
                logRejectDiscard = "reject → Discard",
                logCancelBack = "cancel → Back",
                openThree = "Open three-button dialog",
                cancelHeading = "Cancel button",
                cancelHint = "cancelButtonVisible shows the cancel button; confirmTheme marks the confirm action " +
                    "as destructive.",
                deleteReportHeader = "Delete \"Report Q4\"?",
                deleteReportMessage = "Are you sure you want to permanently delete this item?",
                deleteReport = "Delete report",
                confirmOnlyHeading = "Confirm only",
                confirmOnlyHint = "With only a confirm button left it acknowledges a result; the message takes " +
                    "any DOM, including bold text and links.",
                exportHeader = "Export failed",
                ok = "OK",
                exportMessage = "An error occurred while exporting Report Q4. Please try again. If the problem " +
                    "persists, contact support@company.com.",
                exportReport = "Export report",
                acknowledged = "Acknowledged",
            )
        private val chinese: ConfirmDialogTexts =
            ConfirmDialogTexts(
                i18nLang = Langs.ZH_HANS,
                basicHeading = "基本用法",
                basicHint = "确认 / 取消会分别触发 confirm 与 cancel，之后触发 closed。",
                statusPrefix = "状态：",
                deleted = "已删除",
                canceled = "已取消",
                deleteRecord = "删除记录",
                deleteHeader = "删除这条记录？",
                deleteMessage = "删除后无法恢复。",
                delete = "删除",
                keep = "保留",
                cancelButton = "取消",
                rejectButton = "拒绝",
                threeHeading = "三种结果",
                threeHint = "rejectButtonVisible 打开第三个按钮，事件为 reject。",
                saveHeader = "保存修改？",
                saveMessage = "可以保存、放弃或返回继续编辑。",
                save = "保存",
                discard = "放弃",
                back = "返回",
                logConfirmSave = "confirm → 保存",
                logRejectDiscard = "reject → 放弃",
                logCancelBack = "cancel → 返回",
                openThree = "打开三按钮对话框",
                cancelHeading = "取消按钮",
                cancelHint = "cancelButtonVisible 显示取消按钮，confirmTheme 让确认按钮表达危险操作。",
                deleteReportHeader = "删除「Q4 报告」？",
                deleteReportMessage = "确定要永久删除这一项吗？",
                deleteReport = "删除报告",
                confirmOnlyHeading = "仅确认按钮",
                confirmOnlyHint = "只保留一个确认按钮时，它用于告知结果；消息支持任意 DOM，包括粗体与链接。",
                exportHeader = "导出失败",
                ok = "好",
                exportMessage = "导出「Q4 报告」时发生错误，请重试。若问题仍然存在，请联系 support@company.com。",
                exportReport = "导出报告",
                acknowledged = "已确认",
            )
        private val confirmDialogTexts: Translations<ConfirmDialogTexts> = Translations(
            english,
            chinese,
        )
    }
}
