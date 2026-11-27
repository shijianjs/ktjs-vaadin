package demo.pages.selection

import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.demo.page.Row
import io.github.shijianjs.ktjs.demo.page.Col
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.demo.marker.dataTestAttr
import io.github.shijianjs.ktjs.dom.element.invoke
import demo.CatalogEntry
import demo.Catalog
import demo.Groups
import demo.bi
import demo.ui.PageFrame
import demo.ui.PageMeta
import demo.ui.Readout
import demo.ui.listen
import io.github.shijianjs.ktjs.vaadin.button.ButtonElement
import io.github.shijianjs.ktjs.vaadin.switch.SwitchSlots
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.switch.SwitchElement
import io.github.shijianjs.ktjs.vaadin.switch.SwitchEvents
import io.github.shijianjs.ktjs.vaadin.tooltip.TooltipElement
import web.dom.clickEvent
import web.events.addHandler

internal class SwitchPage : DemoPage() {

    private val frame = PageFrame(ENTRY)

    private val notifications: SwitchElement = VaadinTagName.switch()

    private val autosave: SwitchElement = VaadinTagName.switch()

    private val autosaveTooltip: TooltipElement = VaadinTagName.tooltip()

    private val twoFactor: SwitchElement = VaadinTagName.switch()

    private val auditLog: SwitchElement = VaadinTagName.switch()

    private val dailyDigest: SwitchElement = VaadinTagName.switch()

    private val validateButton: ButtonElement = VaadinTagName.button()

    private val readout = Readout(english.on)

    private val result = Readout(english.notValidated)

    /** Whether the required switch passed its last validation; null before the first click. */
    private var lastValidation: Boolean? = null

    init {
        frame.mount(this)

        val basic = SectionBlock.NAME { show() }
        switchTexts.bind(basic.heading) { textContent = it.basicHeading }
        switchTexts.bind(basic.hint) { textContent = it.basicHint }
        notifications.checked = true
        notifications.dataTestAttr.value = "switch-basic"
        notifications.listen(SwitchEvents.checkedChanged) { renderState() }
        basic.body.append(ExampleBox.NAME { add(Col.NAME { add(notifications, readout.root) }) })
        body.append(basic.root)

        val features = SectionBlock.NAME { show() }
        switchTexts.bind(features.heading) { textContent = it.featuresHeading }
        switchTexts.bind(features.hint) { textContent = it.featuresHint }
        autosaveTooltip.slot = SwitchSlots.tooltip
        autosave.append(autosaveTooltip)
        features.body.append(ExampleBox.NAME { add(autosave) })
        body.append(features.root)

        val validation = SectionBlock.NAME { show() }
        switchTexts.bind(validation.heading) { textContent = it.validationHeading }
        switchTexts.bind(validation.hint) { textContent = it.validationHint }
        twoFactor.required = true
        twoFactor.checked = true
        validateButton.clickEvent.addHandler {
            lastValidation = twoFactor.validate()
            renderResult()
        }
        validation.body.append(ExampleBox.NAME { add(Col.NAME { add(twoFactor, Row.NAME { add(validateButton, result.root) }) }) })
        body.append(validation.root)

        val states = SectionBlock.NAME { show() }
        switchTexts.bind(states.heading) { textContent = it.statesHeading }
        switchTexts.bind(states.hint) { textContent = it.statesHint }
        auditLog.readonly = true
        auditLog.checked = true
        dailyDigest.disabled = true
        states.body.append(ExampleBox.NAME { add(Col.NAME { add(auditLog, dailyDigest) }) })
        body.append(states.root)

        switchTexts.bind(this) { showCopy(it) }
    }

    private fun renderState() {
        val copy = switchTexts.current
        readout.set(copy.statePrefix, if (notifications.checked) copy.on else copy.off)
    }

    private fun renderResult() {
        val copy = switchTexts.current
        val outcome = lastValidation ?: return result.set(copy.notValidated)
        result.set(copy.validationPrefix, if (outcome) copy.passed else copy.failed)
    }

    /** Writes the page's copy into the nodes that are not bound one by one. */
    private fun showCopy(copy: SwitchTexts) {
        val meta = ENTRY.meta
        setTitle(meta.titleFor(copy.i18nLang))
        setSummary(meta.summaryFor(copy.i18nLang))

        notifications.label = copy.notifications
        autosave.label = copy.autosave
        autosave.helperText = copy.autosaveHelper
        autosaveTooltip.text = copy.lastSaved
        twoFactor.label = copy.twoFactor
        twoFactor.errorMessage = copy.twoFactorError
        auditLog.label = copy.auditLog
        auditLog.helperText = copy.auditLogHelper
        dailyDigest.label = copy.dailyDigest
        validateButton.textContent = copy.validate
        renderState()
        renderResult()
    }

    companion object : SwitchPageDefaultReference() {
        val ENTRY: CatalogEntry =
            CatalogEntry(
                id = "switch",
                group = Groups.SELECTION,
                meta =
                    PageMeta(
                        title = bi("Switch", "Switch"),
                        summary =
                            bi(
                                "二态开关，语义与 Checkbox 相同，视觉上表达即时生效的设置。",
                                "Two-state switch with the same semantics as Checkbox, used for settings that " +
                                    "apply immediately.",
                            ),
                        docsUrl = "${Catalog.DOCS_BASE}/switch",
                        sourcePath = "pages/selection/SwitchPage.kt",
                    ),
                kitPage = { SwitchPage.NAME() },
            )

        private val english: SwitchTexts = SwitchTexts(
            i18nLang = Langs.EN,
            basicHeading = "Basic usage",
            basicHint = "switch and checkbox share the same state model, read and written through checked.",
            notifications = "Receive release notifications",
            on = "on",
            off = "off",
            statePrefix = "State: ",
            featuresHeading = "Helper text and tooltip",
            featuresHint = "helper-text explains what the switch does; a slotted tooltip adds the details.",
            autosave = "Autosave",
            autosaveHelper = "Automatically save changes as you work",
            lastSaved = "Last saved 5 minutes ago",
            validationHeading = "Validation",
            validationHint = "The switch supports required as well: validate() fails while it is off and shows the " +
                "error-message.",
            twoFactor = "Two-factor authentication",
            twoFactorError = "Required by your workplace security policy",
            notValidated = "Not validated yet",
            validate = "Validate",
            validationPrefix = "Validation: ",
            passed = "passed",
            failed = "failed",
            statesHeading = "Read-only and disabled",
            statesHint = "readonly only displays the current state; disabled makes the whole row inert.",
            auditLog = "Audit log retention (90 days)",
            auditLogHelper = "Included on the Business plan",
            dailyDigest = "Daily digest",
        )
        private val chinese: SwitchTexts = SwitchTexts(
            i18nLang = Langs.ZH_HANS,
            basicHeading = "基本用法",
            basicHint = "switch 与 checkbox 共享状态模型，用 checked 读写。",
            notifications = "接收发布通知",
            on = "已开启",
            off = "已关闭",
            statePrefix = "状态：",
            featuresHeading = "辅助信息与提示",
            featuresHint = "helper-text 说明开关的作用；slot=\"tooltip\" 的 tooltip 补充细节。",
            autosave = "自动保存",
            autosaveHelper = "工作时自动保存改动",
            lastSaved = "上次保存于 5 分钟前",
            validationHeading = "校验",
            validationHint = "开关同样支持 required：未满足时 validate() 失败并显示 error-message。",
            twoFactor = "双因素认证",
            twoFactorError = "公司安全策略要求开启",
            notValidated = "尚未校验",
            validate = "校验",
            validationPrefix = "校验：",
            passed = "通过",
            failed = "失败",
            statesHeading = "只读与禁用",
            statesHint = "readonly 只展示当前状态；disabled 让整行不可交互。",
            auditLog = "审计日志保留（90 天）",
            auditLogHelper = "商业版套餐已包含",
            dailyDigest = "每日摘要",
        )
        private val switchTexts: Translations<SwitchTexts> = Translations(
            english,
            chinese,
        )
    }
}
