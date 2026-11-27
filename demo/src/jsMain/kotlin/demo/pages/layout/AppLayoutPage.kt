package demo.pages.layout

import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.demo.page.Row
import io.github.shijianjs.ktjs.demo.page.Col
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.dom.element.inlineStyle
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.element.setCustomProperty
import io.github.shijianjs.ktjs.vaadin.lumostyles.LumoCustomProperties
import io.github.shijianjs.ktjs.vaadin.themablemixin.addTheme
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.demo.marker.dataTestAttr
import demo.CatalogEntry
import demo.Catalog
import demo.Groups
import demo.bi
import demo.pages.data.gridItems
import demo.pages.fixtures.people
import demo.ui.PageFrame
import demo.ui.PageMeta
import demo.ui.Readout
import demo.ui.listen
import kotlin.js.unsafeCast
import io.github.shijianjs.ktjs.vaadin.applayout.AppLayoutCustomProperties
import io.github.shijianjs.ktjs.vaadin.applayout.AppLayoutElement
import io.github.shijianjs.ktjs.vaadin.applayout.AppLayoutEvents
import io.github.shijianjs.ktjs.vaadin.applayout.AppLayoutPrimarySections
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.grid.GridElement
import io.github.shijianjs.ktjs.vaadin.icons.registerVaadinIcons
import web.cssom.AlignItems
import web.cssom.Border
import web.cssom.Contain
import web.cssom.JustifyContent
import web.cssom.Length
import web.cssom.LineStyle
import web.cssom.Margin
import web.cssom.Overflow
import web.cssom.Padding
import web.cssom.number
import web.cssom.pct
import web.cssom.px
import web.cssom.rem
import web.cssom.`var`
import web.dom.clickEvent
import web.events.addHandler
import web.html.HTMLElement
import web.html.HTMLParagraphElement
import web.html.HtmlTagName
import io.github.shijianjs.ktjs.vaadin.button.ButtonVariants
import io.github.shijianjs.ktjs.vaadin.grid.GridVariants

private val english: AppLayoutTexts =
    AppLayoutTexts(
        i18nLang = Langs.EN,
        basicHeading = "Basic usage",
        basicHint = "An application consists of a content area, a navbar and a drawer; the drawer is a " +
            "fixed column on wide screens and a toggleable overlay on narrow ones.",
        myApp = "MyApp",
        contentText = "The content area is filled through the default slot.",
        navbarHeading = "Navbar",
        navbarHint = "The navbar is the header above the content area; it can hold the application title, " +
            "primary actions or secondary navigation.",
        dashboard = "Dashboard",
        orders = "Orders",
        customers = "Customers",
        products = "Products",
        contentArea = "Content area",
        placementHeading = "Navbar placement",
        placementHint = "By default the navbar sits on top; with primarySection set to drawer the drawer " +
            "takes the full height and the navbar moves above the content on the right, where it usually " +
            "holds the title and actions of the current view.",
        dashboardContent = "Dashboard content",
        togglePrimary = "Toggle primarySection",
        scrollingHeading = "Scrolling behavior",
        scrollingHint = "The layout grows with its content by default and the page scrolls. Give the " +
            "layout a fixed height and let the content area fill it to scroll inside the content area " +
            "instead.",
        autoHeight = "Auto height",
        fixedHeight = "Full height",
        bottomHeading = "Bottom navbar on small touchscreens",
        bottomHint = "With --vaadin-app-layout-touch-optimized enabled, the navbar touch-optimized slot " +
            "is shown at the bottom of the screen, as fitted for a handful of primary destinations on " +
            "mobile.",
        viewTitleContent = "View title and content",
        secondaryHeading = "Secondary navigation",
        secondaryHint = "The drawer holds the main navigation while the navbar carries the title of the " +
            "current view and the secondary navigation that belongs to it.",
        all = "All",
        open = "Open",
        completed = "Completed",
        cancelled = "Cancelled",
        orderList = "Order list",
    )

private val chinese: AppLayoutTexts =
    AppLayoutTexts(
        i18nLang = Langs.ZH_HANS,
        basicHeading = "基本用法",
        basicHint = "应用由内容区、导航栏与抽屉组成：抽屉在宽屏上是固定栏，窄屏时变成由抽屉开关控制的浮层。",
        myApp = "我的应用",
        contentText = "内容区由默认插槽填充。",
        navbarHeading = "导航栏",
        navbarHint = "navbar 是内容区上方的头部，可以放应用名、主工具栏或次级导航。",
        dashboard = "仪表盘",
        orders = "订单",
        customers = "客户",
        products = "产品",
        contentArea = "内容区",
        placementHeading = "导航栏位置",
        placementHint = "默认导航栏在顶部；把 primarySection 设为 drawer 后抽屉占满整个高度，导航栏移到右侧内容区上方，" +
            "常用来放当前视图的标题与次级操作。",
        dashboardContent = "仪表盘内容",
        togglePrimary = "切换 primarySection",
        scrollingHeading = "滚动行为",
        scrollingHint = "布局默认随内容增高，页面自己滚动；给布局设固定高度并让内容区撑满，长内容就在内容区内部滚动。",
        autoHeight = "自动高度",
        fixedHeight = "固定高度",
        bottomHeading = "小屏底部导航栏",
        bottomHint = "打开 --vaadin-app-layout-touch-optimized 后，放在 navbar touch-optimized 插槽里的导航会显示在" +
            "屏幕底部，适合移动端的少数几个主目的地。",
        viewTitleContent = "视图标题与内容",
        secondaryHeading = "次级导航",
        secondaryHint = "抽屉放大类导航，navbar 里放当前视图的标题与只与该视图相关的次级导航。",
        all = "全部",
        open = "进行中",
        completed = "已完成",
        cancelled = "已取消",
        orderList = "订单列表",
    )

private val appLayoutTexts: Translations<AppLayoutTexts> = Translations(
    english,
    chinese,
)

internal class AppLayoutPage : DemoPage() {

    private val frame = PageFrame(ENTRY)

    /** Every drawer built on this page, so a switch can rewrite their shared navigation. */
    private val drawers = mutableListOf<AppDrawer>()

    init {
        frame.mount(this)
        registerVaadinIcons()

        fun drawer(): AppDrawer = AppDrawer.NAME().also { drawers += it }

        fun content(copy: (AppLayoutTexts) -> String): AppContent =
            AppContent.NAME().also { node -> appLayoutTexts.bind(node) { node.show(copy(it)) } }

        fun link(icon: String? = null, copy: (AppLayoutTexts) -> String): NavLink =
            NavLink.NAME().also { node -> appLayoutTexts.bind(node) { node.show(copy(it), icon) } }

        fun navTitle(copy: (AppLayoutTexts) -> String): HTMLElement {
            val node = HtmlTagName.h3()
            appLayoutTexts.bind(node) { node.textContent = copy(it) }
            node.slot = "navbar"
            node.inlineStyle.margin = Margin(0.px, 0.px)
            return node
        }

        val basic = SectionBlock.NAME { show() }
        appLayoutTexts.bind(basic.heading) { textContent = it.basicHeading }
        appLayoutTexts.bind(basic.hint) { textContent = it.basicHint }
        val layout = boxedAppLayout(22.rem)
        layout.dataTestAttr.value = "app-layout"
        val navbar = AppNavbar.NAME()
        appLayoutTexts.bind(navbar.captionNode) { textContent = it.myApp }
        layout.append(navbar, drawer(), content { it.contentText })
        val readout = Readout("drawerOpened = false")
        layout.listen(AppLayoutEvents.drawerOpenedChanged) {
            readout.set("drawerOpened = ${layout.drawerOpened}")
        }
        basic.body.append(ExampleBox.NAME { add(Col.NAME { add(layout, readout.root) }) })
        body.append(basic.root)

        val navbarSection = SectionBlock.NAME { show() }
        appLayoutTexts.bind(navbarSection.heading) { textContent = it.navbarHeading }
        appLayoutTexts.bind(navbarSection.hint) { textContent = it.navbarHint }
        val navbarLayout = boxedAppLayout(12.rem)
        navbarLayout.dataTestAttr.value = "app-layout-navbar"
        val navLinks = VaadinTagName.horizontalLayout().apply {
            slot = "navbar"
            inlineStyle.flex = number(1.0)
            inlineStyle.height = 2.25.rem
            inlineStyle.justifyContent = JustifyContent.center
            inlineStyle.gap = 0.5.rem
            append(
                link { it.dashboard },
                link { it.orders },
                link { it.customers },
                link { it.products },
            )
        }
        navbarLayout.append(navTitle { it.myApp }, navLinks, content { it.contentArea })
        navbarSection.body.append(ExampleBox.NAME { add(navbarLayout) })
        body.append(navbarSection.root)

        val placement = SectionBlock.NAME { show() }
        appLayoutTexts.bind(placement.heading) { textContent = it.placementHeading }
        appLayoutTexts.bind(placement.hint) { textContent = it.placementHint }
        val sideLayout = boxedAppLayout(20.rem) { primarySection = AppLayoutPrimarySections.drawer }
        sideLayout.dataTestAttr.value = "app-layout-placement"
        val sideNavbar = AppNavbar.NAME()
        appLayoutTexts.bind(sideNavbar.captionNode) { textContent = it.dashboard }
        sideLayout.append(sideNavbar, drawer(), content { it.dashboardContent })
        val placementReadout = Readout("primarySection = drawer")
        val placementButton = VaadinTagName.button().addTheme(ButtonVariants.tertiary).apply {
            clickEvent.addHandler {
                val next =
                    if (sideLayout.primarySection == AppLayoutPrimarySections.drawer) {
                        AppLayoutPrimarySections.navbar
                    } else {
                        AppLayoutPrimarySections.drawer
                    }
                sideLayout.primarySection = next
                placementReadout.set("primarySection = ${next.unsafeCast<String>()}")
            }
        }
        appLayoutTexts.bind(placementButton) { textContent = it.togglePrimary }
        placement.body.append(ExampleBox.NAME { add(Col.NAME { add(sideLayout, Row.NAME { add(placementButton, placementReadout.root) }) }) })
        body.append(placement.root)

        val scrolling = SectionBlock.NAME { show() }
        appLayoutTexts.bind(scrolling.heading) { textContent = it.scrollingHeading }
        appLayoutTexts.bind(scrolling.hint) { textContent = it.scrollingHint }
        val autoFrame = HtmlTagName.div().apply {
            inlineStyle.border = Border(1.px, LineStyle.solid, `var`(LumoCustomProperties.CONTRAST_20PCT))
            inlineStyle.borderRadius = `var`(LumoCustomProperties.BORDER_RADIUS_L)
            inlineStyle.overflow = Overflow.hidden
        }
        val autoLayout = boxedAppLayout()
        autoLayout.append(
            navTitle { it.autoHeight },
            appPeopleGrid(5, allRowsVisible = true),
        )
        autoFrame.append(autoLayout)

        val fullFrame = HtmlTagName.div().apply {
            inlineStyle.border = Border(1.px, LineStyle.solid, `var`(LumoCustomProperties.CONTRAST_20PCT))
            inlineStyle.borderRadius = `var`(LumoCustomProperties.BORDER_RADIUS_L)
            inlineStyle.height = 18.rem
            inlineStyle.overflow = Overflow.hidden
        }
        val fullLayout = boxedAppLayout(100.pct)
        val fullGrid = appPeopleGrid(20, allRowsVisible = false).apply {
            inlineStyle.height = 100.pct
            addTheme(GridVariants.noBorder)
        }
        fullLayout.append(
            navTitle { it.fixedHeight },
            fullGrid,
        )
        fullFrame.append(fullLayout)
        val autoCard = ExampleBox.NAME { add(autoFrame) }
        appLayoutTexts.bind(autoCard) { setCaption(it.autoHeight) }
        val fullCard = ExampleBox.NAME { add(fullFrame) }
        appLayoutTexts.bind(fullCard) { setCaption(it.fixedHeight) }
        scrolling.body.append(autoCard, fullCard)
        body.append(scrolling.root)

        val bottomNavbar = SectionBlock.NAME { show() }
        appLayoutTexts.bind(bottomNavbar.heading) { textContent = it.bottomHeading }
        appLayoutTexts.bind(bottomNavbar.hint) { textContent = it.bottomHint }
        val bottomLayout = boxedAppLayout(18.rem)
        bottomLayout.dataTestAttr.value = "app-layout-bottom"
        bottomLayout.setCustomProperty(AppLayoutCustomProperties.TOUCH_OPTIMIZED, "true")
        val bottomNav = VaadinTagName.horizontalLayout().apply {
            slot = "navbar touch-optimized"
            inlineStyle.width = 100.pct
            inlineStyle.justifyContent = JustifyContent.spaceEvenly
            append(
                link("vaadin:dashboard") { it.dashboard },
                link("vaadin:cart") { it.orders },
                link("vaadin:user-heart") { it.customers },
                link("vaadin:package") { it.products },
            )
        }
        bottomLayout.append(
            navTitle { it.myApp },
            bottomNav,
            content { it.viewTitleContent },
        )
        bottomNavbar.body.append(ExampleBox.NAME { add(bottomLayout) })
        body.append(bottomNavbar.root)

        val secondary = SectionBlock.NAME { show() }
        appLayoutTexts.bind(secondary.heading) { textContent = it.secondaryHeading }
        appLayoutTexts.bind(secondary.hint) { textContent = it.secondaryHint }
        val secondaryLayout = boxedAppLayout(22.rem) { primarySection = AppLayoutPrimarySections.drawer }
        secondaryLayout.dataTestAttr.value = "app-layout-secondary"
        val drawerTitle = HtmlTagName.h3()
        appLayoutTexts.bind(drawerTitle) { textContent = it.myApp }
        drawerTitle.slot = "drawer"
        drawerTitle.inlineStyle.margin = `var`(LumoCustomProperties.SPACE_M)
        val secondaryNavbar = VaadinTagName.verticalLayout().apply {
            slot = "navbar"
            inlineStyle.padding = Padding(`var`(LumoCustomProperties.SPACE_S), `var`(LumoCustomProperties.SPACE_M))
        }
        val orderHeading = HtmlTagName.h4()
        appLayoutTexts.bind(orderHeading) { textContent = it.orders }
        orderHeading.inlineStyle.margin = Margin(0.px, 0.px)
        secondaryNavbar.append(
            VaadinTagName.horizontalLayout().apply {
                inlineStyle.alignItems = AlignItems.center
                append(
                    VaadinTagName.drawerToggle().apply { inlineStyle.marginInlineEnd = `var`(LumoCustomProperties.SPACE_S) },
                    orderHeading,
                )
            },
            VaadinTagName.horizontalLayout().apply {
                inlineStyle.height = 2.25.rem
                inlineStyle.justifyContent = JustifyContent.center
                inlineStyle.gap = 0.5.rem
                append(
                    link { it.all },
                    link { it.open },
                    link { it.completed },
                    link { it.cancelled },
                )
            },
        )
        secondaryLayout.append(
            drawerTitle,
            drawer(),
            secondaryNavbar,
            content { it.orderList },
        )
        secondary.body.append(ExampleBox.NAME { add(secondaryLayout) })
        body.append(secondary.root)

        appLayoutTexts.bind(this) { showCopy(it) }
    }

    /** Writes the page's copy into the nodes that are not bound one by one. */
    private fun showCopy(copy: AppLayoutTexts) {
        val meta = ENTRY.meta
        setTitle(meta.titleFor(copy.i18nLang))
        setSummary(meta.summaryFor(copy.i18nLang))

    }

    companion object : AppLayoutPageDefaultReference() {        val ENTRY: CatalogEntry =
            CatalogEntry(
                id = "app-layout",
                group = Groups.LAYOUT,
                meta =
                    PageMeta(
                        title = bi("App Layout", "App Layout"),
                        summary =
                            bi(
                                "应用级布局：navbar、drawer 与内容区，抽屉在窄屏上变成浮层。",
                                "Application-level layout: navbar, drawer and content area; the drawer becomes an " +
                                    "overlay on narrow screens.",
                            ),
                        docsUrl = "${Catalog.DOCS_BASE}/app-layout",
                        sourcePath = "pages/layout/AppLayoutPage.kt",
                    ),
                kitPage = { AppLayoutPage.NAME() },
            )

}

/**
 * An app layout example that stays inside its card. The layout fixes its drawer to the viewport,
 * so paint containment is what keeps the drawer and the navbar inside the example instead of over
 * the page chrome.
 */
private fun boxedAppLayout(
    height: Length? = null,
    configure: AppLayoutElement.() -> Unit = {},
): AppLayoutElement {
    val layout = VaadinTagName.appLayout(configure)
    if (height != null) layout.inlineStyle.height = height
    layout.inlineStyle.contain = Contain.paint
    return layout
}

/** A grid of demo people used by the scrolling examples of the app layout page. */private fun appPeopleGrid(rows: Int, allRowsVisible: Boolean): GridElement {
    val grid = VaadinTagName.grid()
    grid.items = gridItems(people(rows))
    grid.allRowsVisible = allRowsVisible
    grid.append(
        VaadinTagName.gridColumn { path = "firstName" },
        VaadinTagName.gridColumn { path = "lastName" },
        VaadinTagName.gridColumn { path = "email" },
        VaadinTagName.gridColumn { path = "profession" },
    )
    return grid

}
}
