package demo.pages.overlays

import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.demo.page.Row
import io.github.shijianjs.ktjs.demo.page.Col
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.vaadin.login.LoginOverlaySlots
import web.cssom.Color
import web.cssom.TextAlign
import web.cssom.center
import web.cssom.deg
import web.cssom.functions.linearGradient
import web.cssom.pct
import web.cssom.stop
import web.cssom.functions.`var`
import web.html.HtmlTagName
import io.github.shijianjs.ktjs.dom.element.inlineStyle
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.vaadin.lumostyles.LumoCustomProperties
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
import demo.ui.listen
import js.objects.unsafeJso
import kotlin.js.js
import io.github.shijianjs.ktjs.vaadin.button.ButtonElement
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.login.LoginFormEvents
import io.github.shijianjs.ktjs.vaadin.login.LoginI18n
import io.github.shijianjs.ktjs.vaadin.login.LoginI18nErrorMessage
import io.github.shijianjs.ktjs.vaadin.login.LoginI18nForm
import io.github.shijianjs.ktjs.vaadin.login.LoginI18nHeader
import io.github.shijianjs.ktjs.vaadin.login.LoginOverlayElement
import io.github.shijianjs.ktjs.vaadin.switch.SwitchEvents
import web.dom.clickEvent
import web.events.addHandler
import io.github.shijianjs.ktjs.vaadin.button.ButtonVariants
import io.github.shijianjs.ktjs.vaadin.theme.ThemeVariant

internal class LoginPage : DemoPage() {

    private val frame = PageFrame(ENTRY)

    /** The field status line, and which of the two states it is showing. */
    private val slowStatus = Readout("")

    private var slowState: (LoginTexts) -> String = { it.ready }

    /** Carries a localizable `additionalInformation`, so a switch has to rebuild its bundle. */
    private val infoOverlay: LoginOverlayElement = VaadinTagName.loginOverlay { opened = false }

    init {
        frame.mount(this)

        val formSection = SectionBlock.NAME { show() }
        loginTexts.bind(formSection.heading) { textContent = it.formHeading }
        loginTexts.bind(formSection.hint) { textContent = it.formHint }
        val log = EventLog(5)
        val loginForm = VaadinTagName.loginForm()
        loginForm.dataTestAttr.value = "login-form"
        loginForm.noAutofocus = true
        loginForm.listen(LoginFormEvents.login) { log.add("login") }
        loginForm.listen(LoginFormEvents.forgotPassword) { log.add("forgot-password") }
        // `error` starts as `false`, so only the transitions to the error state are interesting.
        loginForm.listen(LoginFormEvents.errorChanged) { if (loginForm.error) log.add("error-changed · true") }

        val errorSwitch = VaadinTagName.switch()
        loginTexts.bind(errorSwitch) { errorSwitch.label = it.showError }
        errorSwitch.listen(SwitchEvents.checkedChanged) { loginForm.error = errorSwitch.checked }
        val disabledSwitch = VaadinTagName.switch()
        loginTexts.bind(disabledSwitch) { disabledSwitch.label = it.disableForm }
        disabledSwitch.listen(SwitchEvents.checkedChanged) { loginForm.disabled = disabledSwitch.checked }

        formSection.body.append(ExampleBox.NAME { add(Row.NAME { add(loginForm, Col.NAME { add(errorSwitch, disabledSwitch, log.root) }) }) })
        body.append(formSection.root)

        val eventSection = SectionBlock.NAME { show() }
        loginTexts.bind(eventSection.heading) { textContent = it.disableHeading }
        loginTexts.bind(eventSection.hint) { textContent = it.disableHint }
        val slowForm = VaadinTagName.loginForm()
        slowForm.noAutofocus = true
        slowForm.listen(LoginFormEvents.login) {
            slowForm.disabled = true
            slowState = { copy -> copy.submitting }
            showStatus()
            js("(callback, delay) => setTimeout(callback, delay)")(
                {
                    slowForm.disabled = false
                    slowState = { copy -> copy.ready }
                    showStatus()
                },
                1000.0,
            )
        }
        eventSection.body.append(ExampleBox.NAME { add(Row.NAME { add(slowForm, Col.NAME { add(slowStatus.root) }) }) })
        body.append(eventSection.root)

        val i18nSection = SectionBlock.NAME { show() }
        loginTexts.bind(i18nSection.heading) { textContent = it.i18nHeading }
        loginTexts.bind(i18nSection.hint) { textContent = it.i18nHint }
        val finnishForm = VaadinTagName.loginForm()
        finnishForm.noAutofocus = true
        finnishForm.i18nProperty =
            unsafeJso<LoginI18n> {
                form =
                    unsafeJso<LoginI18nForm> {
                        title = "Kirjaudu sisään"
                        username = "Käyttäjänimi"
                        password = "Salasana"
                        submit = "Kirjaudu sisään"
                        forgotPassword = "Unohtuiko salasana?"
                    }
                errorMessage =
                    unsafeJso<LoginI18nErrorMessage> {
                        title = "Väärä käyttäjätunnus tai salasana"
                        message = "Tarkista että käyttäjätunnus ja salasana ovat oikein ja yritä uudestaan."
                        username = "Käyttäjätunnus vaaditaan"
                        password = "Salasana vaaditaan"
                    }
            }
        i18nSection.body.append(ExampleBox.NAME { add(finnishForm) })
        body.append(i18nSection.root)

        val overlay = SectionBlock.NAME { show() }
        loginTexts.bind(overlay.heading) { textContent = it.overlayHeading }
        loginTexts.bind(overlay.hint) { textContent = it.overlayHint }
        val loginOverlay = VaadinTagName.loginOverlay { opened = false }
        loginOverlay.dataTestAttr.value = "login-overlay"
        loginTexts.bind(loginOverlay) { loginOverlay.description = it.overlayDescription }
        loginOverlay.noAutofocus = true
        loginOverlay.listen(LoginFormEvents.login) { loginOverlay.opened = false }
        val openLogin = VaadinTagName.button { }.addTheme(ButtonVariants.primary).apply {
            clickEvent.addHandler { loginOverlay.opened = true }
        }
        loginTexts.bind(openLogin) { textContent = it.openOverlay }
        overlay.body.append(ExampleBox.NAME { add(Row.NAME { add(openLogin, loginOverlay) }) })
        body.append(overlay.root)

        val overlayParts = SectionBlock.NAME { show() }
        loginTexts.bind(overlayParts.heading) { textContent = it.partsHeading }
        loginTexts.bind(overlayParts.hint) { textContent = it.partsHint }
        val codeOverlay = VaadinTagName.loginOverlay { opened = false }
        codeOverlay.noAutofocus = true
        val codeField = VaadinTagName.integerField { slot = LoginOverlaySlots.customFormArea }
        loginTexts.bind(codeField) { codeField.label = it.oneTimeCode }
        codeOverlay.append(codeField)
        val footerOverlay = VaadinTagName.loginOverlay { opened = false }
        footerOverlay.noAutofocus = true
        val footerNote = HtmlTagName.p()
        loginTexts.bind(footerNote) { textContent = it.privacyNote }
        footerNote.slot = LoginOverlaySlots.footer
        footerNote.inlineStyle.textAlign = TextAlign.center
        footerOverlay.append(footerNote)
        val openCode = openOverlay(codeOverlay)
        loginTexts.bind(openCode) { textContent = it.openCode }
        val openFooter = openOverlay(footerOverlay)
        loginTexts.bind(openFooter) { textContent = it.openFooter }
        overlayParts.body.append(
            ExampleBox.NAME { add(Row.NAME { add(openCode, openFooter, codeOverlay, footerOverlay) }) },
        )
        body.append(overlayParts.root)

        val overlayHeader = SectionBlock.NAME { show() }
        loginTexts.bind(overlayHeader.heading) { textContent = it.headerHeading }
        loginTexts.bind(overlayHeader.hint) { textContent = it.headerHint }
        val brandedOverlay = VaadinTagName.loginOverlay { opened = false }
        brandedOverlay.noAutofocus = true
        brandedOverlay.title = "TaskMob"
        loginTexts.bind(brandedOverlay) { brandedOverlay.description = it.brandedDescription }

        val localizedOverlay = VaadinTagName.loginOverlay { opened = false }
        localizedOverlay.noAutofocus = true
        localizedOverlay.i18nProperty =
            unsafeJso<LoginI18n> {
                header =
                    unsafeJso<LoginI18nHeader> {
                        title = "Sovelluksen nimi"
                        description = "Sovelluksen kuvaus"
                    }
                form =
                    unsafeJso<LoginI18nForm> {
                        title = "Kirjaudu sisään"
                        submit = "Kirjaudu sisään"
                    }
                additionalInformation = "Jos tarvitset lisätietoja käyttäjälle."
            }
        val openBranded = openOverlay(brandedOverlay)
        loginTexts.bind(openBranded) { textContent = it.openBranded }
        val openLocalized = openOverlay(localizedOverlay)
        loginTexts.bind(openLocalized) { textContent = it.openLocalized }
        overlayHeader.body.append(
            ExampleBox.NAME { add(Row.NAME { add(openBranded, openLocalized, brandedOverlay, localizedOverlay) }) },
        )
        body.append(overlayHeader.root)

        val states = SectionBlock.NAME { show() }
        loginTexts.bind(states.heading) { textContent = it.statesHeading }
        loginTexts.bind(states.hint) { textContent = it.statesHint }
        val errorOverlay = VaadinTagName.loginOverlay { opened = false }
        errorOverlay.noAutofocus = true
        errorOverlay.error = true
        infoOverlay.noAutofocus = true
        val openError = openOverlay(errorOverlay)
        loginTexts.bind(openError) { textContent = it.openError }
        val openExtra = openOverlay(infoOverlay)
        loginTexts.bind(openExtra) { textContent = it.openExtra }
        states.body.append(
            ExampleBox.NAME { add(Row.NAME { add(openError, openExtra, errorOverlay, infoOverlay) }) },
        )
        body.append(states.root)

        val rich = SectionBlock.NAME { show() }
        loginTexts.bind(rich.heading) { textContent = it.richHeading }
        loginTexts.bind(rich.hint) { textContent = it.richHint }
        val richForm = VaadinTagName.loginForm()
        richForm.noAutofocus = true
        richForm.addTheme(ThemeVariant("dark"))
        // A full-bleed gradient behind the form: the login page's own backdrop, nothing else uses it.
        val richHost =
            HtmlTagName.div().apply {
                inlineStyle.padding = `var`(LumoCustomProperties.SPACE_L)
                inlineStyle.borderRadius = `var`(LumoCustomProperties.BORDER_RADIUS_L)
                inlineStyle.background = linearGradient(
                    135.deg,
                    stop(Color("#1f4e9c"), 0.pct),
                    stop(Color("#7a3f8f"), 100.pct),
                )
                append(richForm)
            }
        rich.body.append(ExampleBox.NAME { add(richHost) })
        body.append(rich.root)

        loginTexts.bind(this) { showCopy(it) }
    }

    /** Writes the page's copy into the nodes that are not bound one by one. */
    private fun showCopy(copy: LoginTexts) {
        val meta = ENTRY.meta
        setTitle(meta.titleFor(copy.i18nLang))
        setSummary(meta.summaryFor(copy.i18nLang))

        showStatus()
        infoOverlay.i18nProperty =
            unsafeJso<LoginI18n> {
                additionalInformation = copy.contact
            }
    }

    /** Writes the status line from the state the last submit left it in. */
    private fun showStatus() {
        slowStatus.set(slowState(loginTexts.current))
    }

    /**
     * A trigger for a login overlay; the overlay itself stays closed so it does not cover the page, and
     * a successful submit closes it again because `LoginOverlay` has no close control of its own.
     */
    private fun openOverlay(overlay: LoginOverlayElement): ButtonElement =
        VaadinTagName.button { }.addTheme(ButtonVariants.tertiary).apply {
            overlay.listen(LoginFormEvents.login) { overlay.opened = false }
            clickEvent.addHandler { overlay.opened = true }
        }

    companion object : LoginPageDefaultReference() {
        val ENTRY: CatalogEntry =
            CatalogEntry(
                id = "login",
                group = Groups.OVERLAYS,
                meta =
                    PageMeta(
                        title = bi("Login", "Login"),
                        summary =
                            bi(
                                "登录表单与登录浮层：用户名 / 密码校验、错误状态与 forgot-password 事件。",
                                "Login form and login overlay: username / password validation, the error state and " +
                                    "the forgot-password event.",
                            ),
                        docsUrl = "${Catalog.DOCS_BASE}/login",
                        sourcePath = "pages/overlays/LoginPage.kt",
                    ),
                kitPage = { LoginPage.NAME() },
            )

        private val english: LoginTexts =
            LoginTexts(
                i18nLang = Langs.EN,
                formHeading = "Login form",
                formHint = "Submitting validates the fields first and then fires login (this page has no backend).",
                showError = "Show error state",
                disableForm = "Disable form",
                disableHeading = "Disabling during submit",
                disableHint = "disabled locks the submit button; a real application can disable it on login and " +
                    "re-enable it after the request returns.",
                ready = "Status: ready",
                submitting = "Status: submitting…",
                i18nHeading = "Localization",
                i18nHint = "i18n replaces the texts inside the form; the object is merged into the default " +
                    "bundle, so only the changed fields are required.",
                overlayHeading = "Login overlay",
                overlayHint = "LoginOverlay puts the same form into a full-screen overlay, which suits an app " +
                    "entry point.",
                overlayDescription = "Use any username and password to try it",
                openOverlay = "Open login overlay",
                partsHeading = "Overlay slots",
                partsHint = "custom-form-area adds fields to the form area and footer appends content below the " +
                    "buttons.",
                oneTimeCode = "One-time code",
                privacyNote = "Never tell your password to anyone",
                openCode = "Open code overlay",
                openFooter = "Open footer overlay",
                headerHeading = "Overlay header and localization",
                headerHint = "title / description override the header; i18n.header and additionalInformation join in.",
                brandedDescription = "Built with ♥ by Vaadin",
                openBranded = "Open branded overlay",
                openLocalized = "Open localized overlay",
                statesHeading = "Error state and extra information",
                statesHint = "error shows the failure banner; additionalInformation adds a note below the form.",
                contact = "Contact admin@company.com if you're experiencing issues logging into your account",
                openError = "Open error overlay",
                openExtra = "Open extra information overlay",
                richHeading = "Rich background",
                richHint = "The login form sits on any background; a dark surface pairs with theme=\"dark\" to " +
                    "keep contrast.",
            )
        private val chinese: LoginTexts =
            LoginTexts(
                i18nLang = Langs.ZH_HANS,
                formHeading = "登录表单",
                formHint = "点击提交后字段会先校验，然后触发 login 事件（本页不连后端）。",
                showError = "显示错误状态",
                disableForm = "禁用表单",
                disableHeading = "禁用与重新启用",
                disableHint = "disabled 会锁住提交按钮；真实应用可以在 login 事件里禁用，等请求返回后再放开。",
                ready = "状态：可提交",
                submitting = "状态：提交中…",
                i18nHeading = "国际化",
                i18nHint = "i18n 覆盖表单里的全部文案；只提供需要的字段时会与默认值合并。",
                overlayHeading = "登录浮层",
                overlayHint = "LoginOverlay 把同一个表单放进全屏浮层，适合应用入口。",
                overlayDescription = "使用任意用户名和密码体验交互",
                openOverlay = "打开登录浮层",
                partsHeading = "浮层插槽",
                partsHint = "custom-form-area 把额外字段放进表单区域，footer 在按钮下方追加内容。",
                oneTimeCode = "一次性验证码",
                privacyNote = "永远不要把密码告诉任何人",
                openCode = "打开验证码浮层",
                openFooter = "打开底部插槽浮层",
                headerHeading = "浮层标题与本地化",
                headerHint = "title / description 覆盖头部文案；i18n.header 与 additionalInformation 一并生效。",
                brandedDescription = "用 ♥ 构建",
                openBranded = "打开品牌浮层",
                openLocalized = "打开本地化浮层",
                statesHeading = "错误状态与附加信息",
                statesHint = "error 直接打开失败横幅；additionalInformation 在表单下方追加说明。",
                contact = "登录遇到问题时请联系 admin@company.com",
                openError = "打开错误状态浮层",
                openExtra = "打开附加信息浮层",
                richHeading = "富内容背景",
                richHint = "登录表单可以放在任意背景上；深色背景配合 theme=\"dark\" 保持对比度。",
            )
        private val loginTexts: Translations<LoginTexts> = Translations(
            english,
            chinese,
        )
    }
}
