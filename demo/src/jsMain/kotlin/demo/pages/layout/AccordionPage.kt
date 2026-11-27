package demo.pages.layout

import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.demo.page.Col
import io.github.shijianjs.ktjs.dom.element.hidden
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.vaadin.accordion.AccordionPanelSlots
import web.html.HtmlTagName
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.vaadin.themablemixin.addTheme
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.demo.marker.dataTestAttr
import demo.CatalogEntry
import demo.Catalog
import demo.Groups
import demo.bi
import demo.ui.PageFrame
import demo.ui.PageMeta
import io.github.shijianjs.ktjs.vaadin.accordion.AccordionElement
import io.github.shijianjs.ktjs.vaadin.accordion.AccordionPanelElement
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.button.ButtonElement
import io.github.shijianjs.ktjs.vaadin.icons.registerVaadinIcons
import io.github.shijianjs.ktjs.vaadin.textfield.TextFieldElement
import web.dom.clickEvent
import web.events.addHandler
import web.html.HTMLElement
import io.github.shijianjs.ktjs.vaadin.button.ButtonVariants
import io.github.shijianjs.ktjs.vaadin.horizontallayout.HorizontalLayoutVariants
import io.github.shijianjs.ktjs.vaadin.verticallayout.VerticalLayoutVariants
import io.github.shijianjs.ktjs.vaadin.details.DetailsVariants
import io.github.shijianjs.ktjs.vaadin.theme.ThemeVariant

internal class AccordionPage : DemoPage() {

    private val frame = PageFrame(ENTRY)

    init {
        frame.mount(this)
        registerVaadinIcons()

        val basic = SectionBlock.NAME { show() }
        accordionTexts.bind(basic.heading) { textContent = it.basicHeading }
        accordionTexts.bind(basic.hint) { textContent = it.basicHint }
        val accordion = infoAccordion()
        accordion.headingLevel = 3.0
        accordion.dataTestAttr.value = "accordion"
        basic.body.append(ExampleBox.NAME { add(accordion) })
        body.append(basic.root)

        val summarySection = SectionBlock.NAME { show() }
        accordionTexts.bind(summarySection.heading) { textContent = it.summaryHeading }
        accordionTexts.bind(summarySection.hint) { textContent = it.summaryHint }
        val wizard = VaadinTagName.accordion { opened = 0.0 }
        wizard.dataTestAttr.value = "accordion-wizard"
        val customerIcon = CompletionIcon.NAME()
        val billingIcon = CompletionIcon.NAME()
        val paymentIcon = CompletionIcon.NAME()

        fun step(
            icon: HTMLElement,
            copy: (AccordionTexts) -> String,
            action: (AccordionTexts) -> String,
            form: HTMLElement,
            onAction: () -> Unit,
        ): AccordionPanelElement {
            val panel = VaadinTagName.accordionPanel()
            val headingNode = VaadinTagName.accordionHeading()
            headingNode.slot = AccordionPanelSlots.summary
            val titleNode = HtmlTagName.span()
            accordionTexts.bind(titleNode) { titleNode.textContent = copy(it) }
            headingNode.append(VaadinTagName.horizontalLayout { addTheme(HorizontalLayoutVariants.spacing) }.apply { append(titleNode, icon) })
            val button: ButtonElement = VaadinTagName.button { }.addTheme(ButtonVariants.primary)
            accordionTexts.bind(button) { button.textContent = action(it) }
            button.clickEvent.addHandler { onAction() }
            panel.append(headingNode, VaadinTagName.verticalLayout { addTheme(VerticalLayoutVariants.spacing) }.apply { append(form, button) })
            return panel
        }

        fun field(label: (AccordionTexts) -> String): TextFieldElement = VaadinTagName.textField().also { field ->
            accordionTexts.bind(field) { field.label = label(it) }
        }

        val customerForm =
            WizardLayout.NAME { add(field { it.firstName },
                field { it.lastName },
                emailField("").apply { setAttribute("colspan", "2") }.also { email ->
                    accordionTexts.bind(email) { email.label = it.emailAddress }
                },
                field { it.phoneNumber }.apply { setAttribute("colspan", "2") },) }
        val billingForm =
            WizardLayout.NAME { add(field { it.address }.apply { setAttribute("colspan", "2") },
                field { it.zip },
                field { it.city },
                countryComboBox(""),) }
        val paymentForm =
            WizardLayout.NAME { add(field { it.cardNumber }.apply { setAttribute("colspan", "2") },
                field { it.expiry },
                textField("CVV"),) }
        wizard.append(
            step(customerIcon, { it.customerStep }, { it.continueLabel }, customerForm) {
                customerIcon.hidden = hidden(false)
                wizard.opened = 1.0
            },
            step(billingIcon, { it.billingStep }, { it.continueLabel }, billingForm) {
                billingIcon.hidden = hidden(false)
                wizard.opened = 2.0
            },
            step(paymentIcon, { it.paymentStep }, { it.finish }, paymentForm) {
                paymentIcon.hidden = hidden(false)
                wizard.opened = -1.0
            },
        )
        summarySection.body.append(ExampleBox.NAME { add(wizard) })
        body.append(summarySection.root)

        val contentSection = SectionBlock.NAME { show() }
        accordionTexts.bind(contentSection.heading) { textContent = it.contentHeading }
        accordionTexts.bind(contentSection.hint) { textContent = it.contentHint }
        contentSection.body.append(ExampleBox.NAME { add(linksAccordion()) })
        body.append(contentSection.root)

        val disabledSection = SectionBlock.NAME { show() }
        accordionTexts.bind(disabledSection.heading) { textContent = it.disabledHeading }
        accordionTexts.bind(disabledSection.hint) { textContent = it.disabledHint }
        disabledSection.body.append(ExampleBox.NAME { add(infoAccordion(disabledIndexes = intArrayOf(1, 2))) })
        body.append(disabledSection.root)

        val themes = SectionBlock.NAME { show() }
        accordionTexts.bind(themes.heading) { textContent = it.themesHeading }
        accordionTexts.bind(themes.hint) { textContent = it.themesHint }
        themes.body.append(
            ExampleBox.NAME { show("filled"); add(infoAccordion(theme = DetailsVariants.filled)) },
            ExampleBox.NAME { show("no-padding"); add(infoAccordion(theme = DetailsVariants.noPadding)) },
            ExampleBox.NAME { show("reverse"); add(infoAccordion(theme = DetailsVariants.reverse)) },
            ExampleBox.NAME { show("small"); add(infoAccordion(theme = DetailsVariants.small)) },
        )
        body.append(themes.root)

        accordionTexts.bind(this) { showCopy(it) }
    }

    /** Writes the page's copy into the nodes that are not bound one by one. */
    private fun showCopy(copy: AccordionTexts) {
        val meta = ENTRY.meta
        setTitle(meta.titleFor(copy.i18nLang))
        setSummary(meta.summaryFor(copy.i18nLang))
    }

    /** Three information panels with the content of the upstream basic example. */
    private fun infoAccordion(theme: ThemeVariant? = null, disabledIndexes: IntArray = intArrayOf()): AccordionElement =
        VaadinTagName.accordion().apply {
            for (index in 0..2) {
                val panel = VaadinTagName.accordionPanel()
                val summary = when (index) {
                    0 -> { copy: AccordionTexts -> copy.personalInfo }
                    1 -> { copy: AccordionTexts -> copy.billingAddressSummary }
                    else -> { copy: AccordionTexts -> copy.paymentSummary }
                }
                accordionTexts.bind(panel) { panel.summary = summary(it) }
                if (theme != null) panel.addTheme(theme)
                panel.disabled = index in disabledIndexes
                val lines = Col.NAME { }
                when (index) {
                    0 -> listOf("Sophia Williams", "sophia.williams@company.com", "(501) 555-9128")
                    1 -> listOf("4027 Amber Lake Canyon", "72333-5884 Cozy Nook", "Arkansas")
                    else -> listOf("MasterCard", "1234 5678 9012 3456")
                }.forEach { line -> lines.append(HtmlTagName.span { textContent = line }) }
                if (index == 2) {
                    val expires = HtmlTagName.span()
                    accordionTexts.bind(expires) { textContent = it.expiresAt }
                    lines.append(expires)
                }
                panel.append(lines)
                append(panel)
            }
        }

    /** Three panels whose content is a list of links, as in the upstream content example. */
    private fun linksAccordion(): AccordionElement =
        VaadinTagName.accordion().apply {
            val entries =
                listOf(
                    ({ copy: AccordionTexts -> copy.analytics }) to
                        listOf<((AccordionTexts) -> String)>(
                            { copy -> copy.dashboard },
                            { copy -> copy.reports },
                            { copy -> copy.dataSources },
                        ),
                    ({ copy: AccordionTexts -> copy.customers }) to
                        listOf<((AccordionTexts) -> String)>(
                            { copy -> copy.accounts },
                            { copy -> copy.contacts },
                        ),
                    ({ copy: AccordionTexts -> copy.finances }) to
                        listOf<((AccordionTexts) -> String)>(
                            { copy -> copy.invoices },
                            { copy -> copy.transactions },
                            { copy -> copy.statements },
                        ),
                )
            for ((summary, links) in entries) {
                val panel = VaadinTagName.accordionPanel()
                accordionTexts.bind(panel) { panel.summary = summary(it) }
                val column = Col.NAME { }
                links.forEach { link ->
                    val anchor = HtmlTagName.a { textContent = ""; href = "#/accordion" }
                    accordionTexts.bind(anchor) { anchor.textContent = link(it) }
                    column.append(anchor)
                }
                panel.append(column)
                append(panel)
            }
        }

    companion object : AccordionPageDefaultReference() {
        val ENTRY: CatalogEntry =
            CatalogEntry(
                id = "accordion",
                group = Groups.LAYOUT,
                meta =
                    PageMeta(
                        title = bi("Accordion", "Accordion"),
                        summary =
                            bi(
                                "可折叠面板组，支持多开与指定展开下标。",
                                "Group of collapsible panels; several can stay open and the open indexes can be set " +
                                    "directly.",
                            ),
                        docsUrl = "${Catalog.DOCS_BASE}/accordion",
                        sourcePath = "pages/layout/AccordionPage.kt",
                    ),
                kitPage = { AccordionPage.NAME() },
            )

        private val english: AccordionTexts =
            AccordionTexts(
                i18nLang = Langs.EN,
                basicHeading = "Basic usage",
                basicHint = "Each panel defines its header through summary and the children are the expanded " +
                    "content; only one panel stays open at a time.",
                summaryHeading = "Custom summary",
                summaryHint = "The summary slot takes an accordion-heading with any content; the wizard below " +
                    "marks completed steps with a vaadin:check icon and opens the next one from its buttons.",
                customerStep = "Customer details",
                billingStep = "Billing address",
                paymentStep = "Payment",
                continueLabel = "Continue",
                finish = "Finish",
                firstName = "First name",
                lastName = "Last name",
                emailAddress = "Email address",
                phoneNumber = "Phone number",
                address = "Address",
                zip = "ZIP code",
                city = "City",
                country = "Country",
                cardNumber = "Card number",
                expiry = "Expiry date",
                contentHeading = "Content",
                contentHint = "Panel content can be any nodes, such as a list of links; opened controls the " +
                    "expanded state.",
                disabledHeading = "Disabled panels",
                disabledHint = "A disabled panel cannot be toggled by pointer, keyboard or programmatic changes.",
                themesHeading = "Theme variants",
                themesHint = "filled, no-padding, reverse and small are panel theme variants and are set per panel.",
                personalInfo = "Personal information",
                billingAddressSummary = "Billing address",
                paymentSummary = "Payment",
                expiresAt = "Expires 06/21",
                analytics = "Analytics",
                dashboard = "Dashboard",
                reports = "Reports",
                dataSources = "Data sources",
                customers = "Customers",
                accounts = "Accounts",
                contacts = "Contacts",
                finances = "Finances",
                invoices = "Invoices",
                transactions = "Transactions",
                statements = "Statements",
            )
        private val chinese: AccordionTexts =
            AccordionTexts(
                i18nLang = Langs.ZH_HANS,
                basicHeading = "基本用法",
                basicHint = "每个 panel 用 summary 定义标题，子节点是展开后的内容；同一时间只展开一个面板（手风琴模式）。",
                summaryHeading = "自定义 summary",
                summaryHint = "summary 插槽里可以放 accordion-heading 与任意节点；下方向导用 vaadin:check 图标标记已完成的步骤，" +
                    "并在点击按钮后展开下一步。",
                customerStep = "客户信息",
                billingStep = "账单地址",
                paymentStep = "付款方式",
                continueLabel = "继续",
                finish = "完成",
                firstName = "名",
                lastName = "姓",
                emailAddress = "邮箱地址",
                phoneNumber = "电话号码",
                address = "地址",
                zip = "邮政编码",
                city = "城市",
                country = "国家",
                cardNumber = "卡号",
                expiry = "有效期",
                contentHeading = "内容",
                contentHint = "面板内容可以是链接列表之类的任意节点，展开状态由 opened 控制。",
                disabledHeading = "禁用面板",
                disabledHint = "给 panel 设 disabled 后标题不可点击，也无法通过键盘或程序展开。",
                themesHeading = "主题变体",
                themesHint = "filled、no-padding、reverse、small 是 panel 上的主题变体，可以逐面板设置。",
                personalInfo = "个人信息",
                billingAddressSummary = "账单地址",
                paymentSummary = "付款方式",
                expiresAt = "到期 06/21",
                analytics = "分析",
                dashboard = "仪表盘",
                reports = "报表",
                dataSources = "数据源",
                customers = "客户",
                accounts = "账户",
                contacts = "联系人",
                finances = "财务",
                invoices = "发票",
                transactions = "交易",
                statements = "对账单",
            )
        private val accordionTexts: Translations<AccordionTexts> = Translations(
            english,
            chinese,
        )
    }
}
