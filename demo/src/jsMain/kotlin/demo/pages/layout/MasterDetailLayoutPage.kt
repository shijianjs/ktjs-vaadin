package demo.pages.layout

import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.demo.page.Row
import io.github.shijianjs.ktjs.demo.page.Col
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.vaadin.masterdetaillayout.MasterDetailLayoutSlots
import web.aria.AriaCurrent
import web.aria.`false`
import web.aria.`true`
import web.cssom.functions.`var`
import web.cssom.pct
import web.cssom.rem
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
import demo.pages.fixtures.Person
import demo.pages.fixtures.people
import demo.ui.PageFrame
import demo.ui.PageMeta
import demo.ui.Readout
import demo.ui.listen
import js.objects.unsafeJso
import kotlin.js.unsafeCast
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.button.ButtonElement
import io.github.shijianjs.ktjs.vaadin.masterdetaillayout.MasterDetailLayoutOrientations
import io.github.shijianjs.ktjs.vaadin.masterdetaillayout.MasterDetailLayoutOverlayContainments
import io.github.shijianjs.ktjs.vaadin.select.SelectEvents
import io.github.shijianjs.ktjs.vaadin.select.SelectItemData
import io.github.shijianjs.ktjs.vaadin.switch.SwitchEvents
import web.dom.clickEvent
import web.events.addHandler
import web.html.HTMLElement
import web.html.HTMLParagraphElement
import web.cssom.ClassName
import demo.ui.MUTED_SMALL
import io.github.shijianjs.ktjs.vaadin.avatar.AvatarVariants
import io.github.shijianjs.ktjs.vaadin.button.ButtonVariants

internal class MasterDetailLayoutPage : DemoPage() {

    private val frame = PageFrame(ENTRY)

    /** The placeholder example's toggle, whose label follows the state as well as the language. */
    private val detailToggle: ButtonElement = VaadinTagName.button()

    private var detailShown = false

    private var detailToggleCopy: (MasterDetailLayoutTexts) -> String = { it.showDetail }

    init {
        frame.mount(this)
        val crew = people(6)

        val basic = SectionBlock.NAME { show() }
        masterDetailLayoutTexts.bind(basic.heading) { textContent = it.basicHeading }
        masterDetailLayoutTexts.bind(basic.hint) { textContent = it.basicHint }
        val layout = VaadinTagName.masterDetailLayout {
            masterSize = "15rem"
            inlineStyle.height = 24.rem
        }
        layout.dataTestAttr.value = "master-detail-layout"

        val detailName = HtmlTagName.h3().apply { textContent = crew.first().displayName }
        val firstName = VaadinTagName.textField()
        masterDetailLayoutTexts.bind(firstName) { firstName.label = it.firstName }
        val lastName = VaadinTagName.textField()
        masterDetailLayoutTexts.bind(lastName) { lastName.label = it.lastName }
        val emailField = VaadinTagName.emailField()
        masterDetailLayoutTexts.bind(emailField) { emailField.label = it.email }
        val phoneField = VaadinTagName.textField()
        masterDetailLayoutTexts.bind(phoneField) { phoneField.label = it.phone }
        val detailForm = VaadinTagName.formLayout { autoResponsive = true }
        detailForm.append(firstName, lastName, emailField, phoneField)
        val detail = HtmlTagName.div().apply {
            slot = MasterDetailLayoutSlots.detail
            inlineStyle.padding = `var`(LumoCustomProperties.SPACE_M)
            append(detailName, detailForm)
        }

        val rows = mutableListOf<HTMLElement>()
        fun show(person: Person) {
            detailName.textContent = person.displayName
            firstName.value = person.firstName
            lastName.value = person.lastName
            emailField.value = person.email
            phoneField.value = person.phone
        }
        fun select(person: Person, row: HTMLElement) {
            rows.forEach { candidate ->
                candidate.ariaCurrent = if (candidate === row) AriaCurrent.`true` else AriaCurrent.`false`
            }
            show(person)
        }

        val master = HtmlTagName.div { className = MASTER_LIST }
        crew.forEach { person ->
            val row = HtmlTagName.div { className = MASTER_LIST_ITEM }
            row.append(
                VaadinTagName.avatar {
                    name = person.displayName
                    img = person.pictureUrl
                }.addTheme(AvatarVariants.small),
                Col.NAME { add(HtmlTagName.span {
                           className = MASTER_LIST_NAME
                           textContent = person.displayName
                       }, HtmlTagName.span {
                              className = MUTED_SMALL
                              textContent = person.profession
                          }) },
            )
            row.ariaCurrent = AriaCurrent.`false`
            row.clickEvent.addHandler { select(person, row) }
            rows.add(row)
            master.append(row)
        }
        select(crew.first(), rows.first())
        layout.append(master, detail)
        basic.body.append(ExampleBox.NAME { add(layout) })
        body.append(basic.root)

        val sizes = SectionBlock.NAME { show() }
        masterDetailLayoutTexts.bind(sizes.heading) { textContent = it.sizesHeading }
        masterDetailLayoutTexts.bind(sizes.hint) { textContent = it.sizesHint }
        val sized = VaadinTagName.masterDetailLayout {
            masterSize = "12rem"
            detailSize = "16rem"
            inlineStyle.height = 12.rem
        }
        sized.dataTestAttr.value = "master-detail-sizes"
        val sizedMaster = HtmlTagName.div()
        masterDetailLayoutTexts.bind(sizedMaster) { textContent = it.master12 }
        val sizedDetail = HtmlTagName.div().apply {
            slot = MasterDetailLayoutSlots.detail
            inlineStyle.padding = `var`(LumoCustomProperties.SPACE_M)
        }
        masterDetailLayoutTexts.bind(sizedDetail) { textContent = it.detail16 }
        sized.append(sizedMaster, sizedDetail)
        val expandMasterSwitch = VaadinTagName.switch { label = "expandMaster" }
        val expandDetailSwitch = VaadinTagName.switch { label = "expandDetail" }
        val sizeReadout = Readout("expandMaster = false · expandDetail = false")
        fun describeSizes() {
            sizeReadout.set("expandMaster = ${sized.expandMaster} · expandDetail = ${sized.expandDetail}")
        }
        expandMasterSwitch.listen(SwitchEvents.checkedChanged) {
            sized.expandMaster = expandMasterSwitch.checked
            describeSizes()
        }
        expandDetailSwitch.listen(SwitchEvents.checkedChanged) {
            sized.expandDetail = expandDetailSwitch.checked
            describeSizes()
        }
        sizes.body.append(ExampleBox.NAME { add(Col.NAME { add(sized, Row.NAME { add(expandMasterSwitch, expandDetailSwitch, sizeReadout.root) }) }) })
        body.append(sizes.root)

        val orientationSection = SectionBlock.NAME { show() }
        masterDetailLayoutTexts.bind(orientationSection.heading) { textContent = it.orientationHeading }
        masterDetailLayoutTexts.bind(orientationSection.hint) { textContent = it.orientationHint }
        val oriented = VaadinTagName.masterDetailLayout {
            masterSize = "10rem"
            detailSize = "8rem"
            inlineStyle.height = 16.rem
        }
        val orientedMaster = HtmlTagName.div()
        masterDetailLayoutTexts.bind(orientedMaster) { textContent = it.master }
        val orientedDetail = HtmlTagName.div().apply {
            slot = MasterDetailLayoutSlots.detail
            inlineStyle.padding = `var`(LumoCustomProperties.SPACE_M)
        }
        masterDetailLayoutTexts.bind(orientedDetail) { textContent = it.detail }
        oriented.append(orientedMaster, orientedDetail)
        val orientationReadout = Readout("orientation = horizontal")
        val orientationButton = VaadinTagName.button().addTheme(ButtonVariants.tertiary).apply {
            clickEvent.addHandler {
                oriented.orientation =
                    if (oriented.orientation == MasterDetailLayoutOrientations.horizontal) {
                        MasterDetailLayoutOrientations.vertical
                    } else {
                        MasterDetailLayoutOrientations.horizontal
                    }
                orientationReadout.set("orientation = ${oriented.orientation.unsafeCast<String>()}")
                oriented.recalculateLayout()
            }
        }
        masterDetailLayoutTexts.bind(orientationButton) { textContent = it.toggleOrientation }
        orientationSection.body.append(ExampleBox.NAME { add(Col.NAME { add(oriented, Row.NAME { add(orientationButton, orientationReadout.root) }) }) })
        body.append(orientationSection.root)

        val overlaySection = SectionBlock.NAME { show() }
        masterDetailLayoutTexts.bind(overlaySection.heading) { textContent = it.overlayHeading }
        masterDetailLayoutTexts.bind(overlaySection.hint) { textContent = it.overlayHint }
        val overlayLayout = VaadinTagName.masterDetailLayout {
            masterSize = "14rem"
            detailSize = "12rem"
            inlineStyle.height = 12.rem
        }
        overlayLayout.dataTestAttr.value = "master-detail-overlay"
        val overlayMaster = HtmlTagName.div()
        masterDetailLayoutTexts.bind(overlayMaster) { textContent = it.master }
        val overlayDetail = HtmlTagName.div().apply {
            slot = MasterDetailLayoutSlots.detail
            inlineStyle.padding = `var`(LumoCustomProperties.SPACE_M)
        }
        masterDetailLayoutTexts.bind(overlayDetail) { textContent = it.detail }
        overlayLayout.append(overlayMaster, overlayDetail)
        val forceOverlaySwitch = VaadinTagName.switch { label = "forceOverlay" }
        val fullOverlaySwitch = VaadinTagName.switch { label = "overlaySize = 100%" }
        val containmentSelect =
            VaadinTagName.select {
                label = "overlayContainment"
                items =
                    arrayOf(
                        unsafeJso<SelectItemData> {
                            this.label = "layout"
                            value = "layout"
                        },
                        unsafeJso<SelectItemData> {
                            this.label = "page"
                            value = "page"
                        },
                    )
                value = "layout"
            }
        forceOverlaySwitch.listen(SwitchEvents.checkedChanged) {
            overlayLayout.forceOverlay = forceOverlaySwitch.checked
            overlayLayout.recalculateLayout()
        }
        fullOverlaySwitch.listen(SwitchEvents.checkedChanged) {
            overlayLayout.overlaySize = if (fullOverlaySwitch.checked) "100%" else ""
            overlayLayout.recalculateLayout()
        }
        containmentSelect.listen(SelectEvents.valueChanged) {
            overlayLayout.overlayContainment =
                if (containmentSelect.value == "page") {
                    MasterDetailLayoutOverlayContainments.page
                } else {
                    MasterDetailLayoutOverlayContainments.layout
                }
        }
        val overlayCard =
            ExampleBox.NAME { add(Col.NAME { add(overlayLayout, Row.NAME { add(forceOverlaySwitch, fullOverlaySwitch, containmentSelect) }) }) }
        masterDetailLayoutTexts.bind(overlayCard) { setCaption(it.overlayCaption) }
        overlaySection.body.append(overlayCard)
        body.append(overlaySection.root)

        val placeholderSection = SectionBlock.NAME { show() }
        masterDetailLayoutTexts.bind(placeholderSection.heading) { textContent = it.placeholderHeading }
        masterDetailLayoutTexts.bind(placeholderSection.hint) { textContent = it.placeholderHint }
        val placeholderLayout = VaadinTagName.masterDetailLayout {
            masterSize = "14rem"
            inlineStyle.height = 12.rem
        }
        placeholderLayout.dataTestAttr.value = "master-detail-placeholder"
        val placeholderDetail = HtmlTagName.div().apply {
            slot = MasterDetailLayoutSlots.detail
            inlineStyle.padding = `var`(LumoCustomProperties.SPACE_M)
        }
        masterDetailLayoutTexts.bind(placeholderDetail) { textContent = it.adaDetails }
        detailToggle.addTheme(ButtonVariants.tertiary)
        masterDetailLayoutTexts.bind(detailToggle) { textContent = detailToggleCopy(it) }
        detailToggle.clickEvent.addHandler {
            detailShown = !detailShown
            detailToggleCopy = if (detailShown) { { copy -> copy.hideDetail } } else { { copy -> copy.showDetail } }
            if (detailShown) placeholderLayout.append(placeholderDetail) else placeholderDetail.remove()
            showToggleCopy()
            placeholderLayout.recalculateLayout()
        }
        val members = HtmlTagName.div { className = MASTER_LIST }
        repeat(3) { index ->
            val row = HtmlTagName.div { className = MASTER_LIST_ITEM }
            masterDetailLayoutTexts.bind(row) { row.textContent = it.member(index) }
            members.append(row)
        }
        val placeholder = HtmlTagName.div().apply {
            slot = MasterDetailLayoutSlots.detailPlaceholder
            inlineStyle.padding = `var`(LumoCustomProperties.SPACE_M)
        }
        masterDetailLayoutTexts.bind(placeholder) { textContent = it.selectMember }
        placeholderLayout.append(members, placeholder)
        placeholderSection.body.append(ExampleBox.NAME { add(Col.NAME { add(placeholderLayout, detailToggle) }) })
        body.append(placeholderSection.root)

        val nestingSection = SectionBlock.NAME { show() }
        masterDetailLayoutTexts.bind(nestingSection.heading) { textContent = it.nestingHeading }
        masterDetailLayoutTexts.bind(nestingSection.hint) { textContent = it.nestingHint }
        val inner = VaadinTagName.masterDetailLayout {
            masterSize = "8rem"
            inlineStyle.height = 100.pct
        }
        val innerMaster = HtmlTagName.div()
        masterDetailLayoutTexts.bind(innerMaster) { textContent = it.innerMaster }
        val innerDetail = HtmlTagName.div().apply {
            slot = MasterDetailLayoutSlots.detail
            inlineStyle.padding = `var`(LumoCustomProperties.SPACE_S)
        }
        masterDetailLayoutTexts.bind(innerDetail) { textContent = it.innerDetail }
        inner.append(innerMaster, innerDetail)
        val outer = VaadinTagName.masterDetailLayout {
            masterSize = "10rem"
            detailSize = "1fr"
            inlineStyle.height = 16.rem
        }
        val outerMaster = HtmlTagName.div()
        masterDetailLayoutTexts.bind(outerMaster) { textContent = it.outerMaster }
        outer.append(
            outerMaster,
            HtmlTagName.div().apply { slot = MasterDetailLayoutSlots.detail; append(inner) },
        )
        nestingSection.body.append(ExampleBox.NAME { add(outer) })
        body.append(nestingSection.root)

        masterDetailLayoutTexts.bind(this) { showCopy(it) }
    }

    /** Writes the page's copy into the nodes that are not bound one by one. */
    private fun showCopy(copy: MasterDetailLayoutTexts) {
        val meta = ENTRY.meta
        setTitle(meta.titleFor(copy.i18nLang))
        setSummary(meta.summaryFor(copy.i18nLang))

        showToggleCopy()
    }

    /** Rewrites the toggle's label from the state and the language it is currently in. */
    private fun showToggleCopy() {
        detailToggle.textContent = detailToggleCopy(masterDetailLayoutTexts.current)
    }

    companion object : MasterDetailLayoutPageDefaultReference() {
        val ENTRY: CatalogEntry =
            CatalogEntry(
                id = "master-detail-layout",
                group = Groups.LAYOUT,
                meta =
                    PageMeta(
                        title = bi("Master Detail Layout", "Master Detail Layout"),
                        summary =
                            bi(
                                "主从布局：主区在默认插槽，详情在 detail 插槽，放不下时自动切换成浮层。",
                                "Master-detail layout: the master goes into the default slot and the detail into the " +
                                    "detail slot; the detail switches to an overlay when it does not fit.",
                            ),
                        docsUrl = "${Catalog.DOCS_BASE}/master-detail-layout",
                        sourcePath = "pages/layout/MasterDetailLayoutPage.kt",
                    ),
                kitPage = { MasterDetailLayoutPage.NAME() },
            )

        private val english: MasterDetailLayoutTexts =
            MasterDetailLayoutTexts(
                i18nLang = Langs.EN,
                basicHeading = "Basic usage",
                basicHint = "The master goes into the default slot and the detail into slot=\"detail\". " +
                    "Selecting a person updates the form on the right, and the detail turns into an overlay " +
                    "when space runs out.",
                firstName = "First name",
                lastName = "Last name",
                email = "Email address",
                phone = "Phone number",
                sizesHeading = "Sizes and expansion",
                sizesHint = "masterSize defaults to 30rem, while an unset detailSize is measured from the " +
                    "detail content and cached. expandMaster / expandDetail let an area take the remaining width.",
                master12 = "master · 12rem",
                detail16 = "detail · 16rem",
                orientationHeading = "Orientation",
                orientationHint = "orientation decides whether master and detail sit side by side or stacked; " +
                    "the vertical variant needs enough available height.",
                master = "master",
                detail = "detail",
                toggleOrientation = "Toggle orientation",
                overlayHeading = "Overlay",
                overlayHint = "forceOverlay always shows the detail as an overlay, overlaySize sets its size " +
                    "separately and overlayContainment decides whether it covers the layout or the whole page.",
                overlayCaption = "The overlay covers the layout; page containment covers the viewport.",
                placeholderHeading = "Detail placeholder",
                placeholderHint = "While nothing is selected, the slot=\"detail-placeholder\" content fills the " +
                    "detail area and makes way once a detail is provided.",
                adaDetails = "The details of Ada Lovelace",
                showDetail = "Show detail",
                hideDetail = "Hide detail",
                member = { index -> "Member ${index + 1}" },
                selectMember = "Select a member to see the details",
                nestingHeading = "Nesting",
                nestingHint = "The detail area can host another master-detail layout; the outer one decides " +
                    "when the inner one falls back to an overlay.",
                innerMaster = "Inner master",
                innerDetail = "Inner detail",
                outerMaster = "Outer master",
            )
        private val chinese: MasterDetailLayoutTexts =
            MasterDetailLayoutTexts(
                i18nLang = Langs.ZH_HANS,
                basicHeading = "基本用法",
                basicHint = "主区放在默认插槽，详情放进 slot=\"detail\"。点击左侧人物会更新右侧表单；空间不足时详情自动变成浮层。",
                firstName = "名",
                lastName = "姓",
                email = "邮箱地址",
                phone = "电话号码",
                sizesHeading = "尺寸与扩展",
                sizesHint = "masterSize 默认 30rem；detailSize 未设置时按详情内容测量并缓存。expandMaster / " +
                    "expandDetail 让对应区域吃掉剩余宽度。",
                master12 = "master · 12rem",
                detail16 = "detail · 16rem",
                orientationHeading = "方向",
                orientationHint = "orientation 决定主区与详情是左右还是上下排列；纵向排列时需要足够的可用高度。",
                master = "master",
                detail = "detail",
                toggleOrientation = "切换方向",
                overlayHeading = "浮层",
                overlayHint = "forceOverlay 强制详情以浮层显示，overlaySize 单独设置浮层尺寸，overlayContainment " +
                    "决定浮层覆盖布局还是整个页面。",
                overlayCaption = "浮层只覆盖布局本身；切到 page 后会遮住整个页面。",
                placeholderHeading = "详情占位",
                placeholderHint = "没有选中项时，slot=\"detail-placeholder\" 的内容显示在详情区；详情出现后占位自动让位。",
                adaDetails = "Ada Lovelace 的详细资料",
                showDetail = "显示详情",
                hideDetail = "隐藏详情",
                member = { index -> "成员 ${index + 1}" },
                selectMember = "选择左侧成员查看详情",
                nestingHeading = "嵌套",
                nestingHint = "详情区里可以再放一个主从布局，外层决定了内层何时退化成浮层。",
                innerMaster = "二级主区",
                innerDetail = "二级详情",
                outerMaster = "一级主区",
            )
        private val MASTER_LIST: ClassName = ClassName("master-list")
        private val MASTER_LIST_ITEM: ClassName = ClassName("master-list__item")
        private val MASTER_LIST_NAME: ClassName = ClassName("master-list__name")
        private val masterDetailLayoutTexts: Translations<MasterDetailLayoutTexts> = Translations(
            english,
            chinese,
        )
    }
}
