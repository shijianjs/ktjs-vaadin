package demo.pages.layout

import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Localized
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.dom.i18n.Langs

/** Every string this page shows, in one language. */
internal class AppLayoutTexts(
    override val i18nLang: Lang,
    val basicHeading: String,
    val basicHint: String,
    val myApp: String,
    val contentText: String,
    val navbarHeading: String,
    val navbarHint: String,
    val dashboard: String,
    val orders: String,
    val customers: String,
    val products: String,
    val contentArea: String,
    val placementHeading: String,
    val placementHint: String,
    val dashboardContent: String,
    val togglePrimary: String,
    val scrollingHeading: String,
    val scrollingHint: String,
    val autoHeight: String,
    val fixedHeight: String,
    val bottomHeading: String,
    val bottomHint: String,
    val viewTitleContent: String,
    val secondaryHeading: String,
    val secondaryHint: String,
    val all: String,
    val open: String,
    val completed: String,
    val cancelled: String,
    val orderList: String,
) : Localized {

    companion object {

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


    val translations: Translations<AppLayoutTexts> = Translations(
        english,
        chinese,
    )
    }
}
