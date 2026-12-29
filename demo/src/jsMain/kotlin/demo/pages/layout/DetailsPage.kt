package demo.pages.layout

import io.github.shijianjs.ktjs.demo.page.bullets
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.demo.page.Col
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.dom.element.inlineStyle
import io.github.shijianjs.ktjs.vaadin.badge.BadgeSlots
import io.github.shijianjs.ktjs.vaadin.details.DetailsSlots
import web.cssom.AlignItems
import web.cssom.center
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
import demo.ui.jsArray
import js.objects.unsafeJso
import kotlin.js.JsAny
import io.github.shijianjs.ktjs.vaadin.badge.BadgeElement
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.combobox.ComboBoxElement
import io.github.shijianjs.ktjs.vaadin.details.DetailsElement
import io.github.shijianjs.ktjs.vaadin.formlayout.FormLayoutResponsiveStep
import io.github.shijianjs.ktjs.vaadin.formlayout.StringOrDouble
import io.github.shijianjs.ktjs.vaadin.icons.registerVaadinIcons
import io.github.shijianjs.ktjs.vaadin.textfield.TextFieldElement
import web.html.HTMLSpanElement
import io.github.shijianjs.ktjs.vaadin.badge.BadgeVariants
import io.github.shijianjs.ktjs.vaadin.horizontallayout.HorizontalLayoutVariants
import io.github.shijianjs.ktjs.vaadin.details.DetailsVariants

/** A combo box over a fixed list of countries, labelled through `item-label-path`. */
internal fun countryComboBox(label: String): ComboBoxElement =
    VaadinTagName.comboBox {
        this.label = label
        itemLabelPath = "name"
        itemValuePath = "name"
        items =
            jsArray<JsAny>(
                """
                [{"name": "Finland"}, {"name": "Sweden"}, {"name": "Norway"},
                 {"name": "Denmark"}, {"name": "Iceland"}, {"name": "Estonia"}]
                """,
            )
    }

internal class DetailsPage : DemoPage() {

    private val frame = PageFrame(ENTRY)

    private val basicDetails: DetailsElement = VaadinTagName.details()

    private val analytics = linkGroup(3)

    private val customers = linkGroup(2)

    private val finances = linkGroup(3)

    /** The custom-summary example: its heading text and the badge suffix. */
    private val customDetails: DetailsElement = VaadinTagName.details { opened = true }

    private val summaryHeading: HTMLSpanElement = HtmlTagName.span()

    private val errorsSuffix: HTMLSpanElement = HtmlTagName.span()

    private val errorBadge: BadgeElement = VaadinTagName.badge { number = 2.0 }

    private val addressField: TextFieldElement = VaadinTagName.textField()

    private val zipField: TextFieldElement = VaadinTagName.textField()

    private val cityField: TextFieldElement = VaadinTagName.textField()

    private val countryField: ComboBoxElement = countryComboBox("Country")

    private val disabledDetails: DetailsElement = VaadinTagName.details()

    /** The three themed blocks; their only copy is the summary. */
    private val themedDetails: List<DetailsElement> = listOf(VaadinTagName.details(), VaadinTagName.details(), VaadinTagName.details())

    init {
        frame.mount(this)
        registerVaadinIcons()

        val basic = SectionBlock.NAME { show() }
        detailsTexts.bind(basic.heading) { textContent = it.basicHeading }
        detailsTexts.bind(basic.hint) { textContent = it.basicHint }
        basicDetails.opened = true
        basicDetails.dataTestAttr.value = "details"
        basicDetails.append(
            Col.NAME { add(HtmlTagName.span { textContent = "Sophia Williams" }, HtmlTagName.span { textContent = "sophia.williams@company.com" }, HtmlTagName.span { textContent = "(501) 555-9128" }) },
        )
        basic.body.append(ExampleBox.NAME { add(basicDetails) })
        body.append(basic.root)

        val contentSection = SectionBlock.NAME { show() }
        detailsTexts.bind(contentSection.heading) { textContent = it.contentHeading }
        detailsTexts.bind(contentSection.hint) { textContent = it.contentHint }

        contentSection.body.append(
            ExampleBox.NAME { add(Col.NAME { add(analytics.details, customers.details, finances.details) }) },
        )
        body.append(contentSection.root)

        val summarySection = SectionBlock.NAME { show() }
        detailsTexts.bind(summarySection.heading) { textContent = it.summaryHeading }
        detailsTexts.bind(summarySection.hint) { textContent = it.summaryHint }
        customDetails.dataTestAttr.value = "details-custom-summary"
        val summaryNode = VaadinTagName.detailsSummary()
        summaryNode.slot = DetailsSlots.summary
        errorBadge.addTheme(BadgeVariants.error)
        errorBadge.append(VaadinTagName.icon { icon = "vaadin:exclamation-circle" }.apply { slot = BadgeSlots.icon }, errorsSuffix)
        summaryNode.append(
            VaadinTagName.horizontalLayout { addTheme(HorizontalLayoutVariants.spacing) }.apply {
                inlineStyle.alignItems = AlignItems.center
                append(summaryHeading, errorBadge)
            },
        )
        addressField.value = "4027 Amber Lake Canyon"
        addressField.setAttribute("colspan", "2")
        zipField.required = true
        cityField.required = true
        val form = VaadinTagName.formLayout()
        form.responsiveSteps =
            arrayOf(
                unsafeJso<FormLayoutResponsiveStep> {
                    minWidth = StringOrDouble(0.0)
                    columns = 1.0
                },
                unsafeJso<FormLayoutResponsiveStep> {
                    minWidth = StringOrDouble("20em")
                    columns = 2.0
                },
            )
        form.append(addressField, zipField, cityField, countryField)
        customDetails.append(summaryNode, form)
        summarySection.body.append(ExampleBox.NAME { add(customDetails) })
        body.append(summarySection.root)

        val disabledSection = SectionBlock.NAME { show() }
        detailsTexts.bind(disabledSection.heading) { textContent = it.disabledHeading }
        detailsTexts.bind(disabledSection.hint) { textContent = it.disabledHint }
        disabledDetails.disabled = true
        disabledDetails.append(HtmlTagName.ul { bullets(MEMBERS) })
        disabledSection.body.append(ExampleBox.NAME { add(disabledDetails) })
        body.append(disabledSection.root)

        val themes = SectionBlock.NAME { show() }
        detailsTexts.bind(themes.heading) { textContent = it.themesHeading }
        detailsTexts.bind(themes.hint) { textContent = it.themesHint }
        val themeNames = listOf(DetailsVariants.filled, DetailsVariants.reverse, DetailsVariants.small)
        themedDetails.forEachIndexed { index, details ->
            details.opened = true
            details.addTheme(themeNames[index])
            details.append(HtmlTagName.ul { bullets(MEMBERS) })
        }
        themes.body.append(ExampleBox.NAME { show("filled"); add(themedDetails[0]) })
        themes.body.append(ExampleBox.NAME { show("reverse"); add(themedDetails[1]) })
        themes.body.append(ExampleBox.NAME { show("small"); add(themedDetails[2]) })
        body.append(themes.root)

        detailsTexts.bind(this) { showCopy(it) }
    }

    /** Writes the page's copy into the nodes that are not bound one by one. */
    private fun showCopy(copy: DetailsTexts) {
        val meta = ENTRY.meta
        setTitle(meta.titleFor(copy.i18nLang))
        setSummary(meta.summaryFor(copy.i18nLang))

        basicDetails.summary = copy.contactInformation
        summaryHeading.textContent = copy.contactInformation
        errorsSuffix.textContent = copy.errorsSuffix
        addressField.label = copy.address
        zipField.label = copy.zip
        cityField.label = copy.city
        countryField.label = copy.country
        disabledDetails.summary = copy.members
        themedDetails.forEach { it.summary = copy.members }
        bindGroup(analytics, copy.analytics, copy.analyticsLinks)
        bindGroup(customers, copy.customers, copy.customerLinks)
        bindGroup(finances, copy.finances, copy.financeLinks)
    }

    /** Writes the heading and the link labels of one group; the shape of both languages is the same. */
    private fun bindGroup(group: LinkGroup, heading: String, links: List<String>) {
        group.details.summary = heading
        group.anchors.forEachIndexed { index, anchor -> anchor.textContent = links[index] }
    }

    companion object : DetailsPageDefaultReference() {
        val ENTRY: CatalogEntry =
            CatalogEntry(
                id = "details",
                group = Groups.LAYOUT,
                meta =
                    PageMeta(
                        title = bi("Details", "Details"),
                        summary =
                            bi(
                                "单个可折叠区块，summary 是标题，子节点是内容。",
                                "A single collapsible block: summary is the heading and the children are the content.",
                            ),
                        docsUrl = "${Catalog.DOCS_BASE}/details",
                        sourcePath = "pages/layout/DetailsPage.kt",
                    ),
                kitPage = { DetailsPage.NAME() },
            )

        private val english: DetailsTexts = DetailsTexts(
            i18nLang = Langs.EN,
            basicHeading = "Basic usage",
            basicHint = "summary is the header text and the children are the expanded content; opened is read/write and " +
                "starts as false.",
            contactInformation = "Contact information",
            contentHeading = "Content",
            contentHint = "The content area takes any nodes; the example shows three groups of links, all opened.",
            analytics = "Analytics",
            analyticsLinks = listOf("Dashboard", "Reports", "Data sources"),
            customers = "Customers",
            customerLinks = listOf("Accounts", "Contacts"),
            finances = "Finances",
            financeLinks = listOf("Invoices", "Transactions", "Statements"),
            summaryHeading = "Custom summary",
            summaryHint = "The summary slot takes a details-summary that can combine text, badges and icons; here an " +
                "error badge points at the missing fields.",
            errorsSuffix = " errors",
            address = "Address",
            zip = "ZIP code",
            city = "City",
            country = "Country",
            disabledHeading = "Disabling",
            disabledHint = "disabled keeps the block from expanding and the header ignores pointer and keyboard input.",
            members = "Members (8)",
            themesHeading = "Theme variants",
            themesHint = "filled, reverse and small are theme variants of details and can be combined with an opened block.",
        )
        private val chinese: DetailsTexts = DetailsTexts(
            i18nLang = Langs.ZH_HANS,
            basicHeading = "基本用法",
            basicHint = "summary 是标题文本，子节点是展开区内容；opened 可读写，默认关闭。",
            contactInformation = "联系方式",
            contentHeading = "内容",
            contentHint = "内容区可以放任意节点，示例里是三组链接列表，全部默认展开。",
            analytics = "分析",
            analyticsLinks = listOf("仪表盘", "报表", "数据源"),
            customers = "客户",
            customerLinks = listOf("账户", "联系人"),
            finances = "财务",
            financeLinks = listOf("发票", "交易", "对账单"),
            summaryHeading = "自定义 summary",
            summaryHint = "summary 插槽里放 details-summary，可以组合文本、徽标和图标；这里用错误徽标提示未填字段。",
            errorsSuffix = " 个错误",
            address = "地址",
            zip = "邮政编码",
            city = "城市",
            country = "国家",
            disabledHeading = "禁用",
            disabledHint = "disabled 让区块无法展开，标题也不会响应点击与键盘。",
            members = "成员（8）",
            themesHeading = "主题变体",
            themesHint = "filled、reverse、small 是 details 上的主题变体，可叠加在展开的区块上。",
        )
        private val detailsTexts: Translations<DetailsTexts> = Translations(
            english,
            chinese,
        )
        /** The eight fixture members shown inside the themed blocks; names, so they need no translation. */
        private val MEMBERS = listOf(
            "Blake Martin",
            "Caroline Clark",
            "Avery Torres",
            "Khloe Scott",
            "Camila Fisher",
            "Gavin Lewis",
            "Isabella Powell",
            "Zoe Wilson",
        )
        private fun linkGroup(itemCount: Int): LinkGroup {
            val anchors = List(itemCount) { HtmlTagName.a { textContent = ""; href = "#/details" } }
            val details = VaadinTagName.details { opened = true }
            details.append(Col.NAME { add(*anchors.toTypedArray()) })
            return LinkGroup(details, anchors)
        }
    }
}
