package demo.pages.layout

import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.dom.element.inlineStyle
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.webcomponent.CustomElementAdapter
import io.github.shijianjs.ktjs.dom.webcomponent.attachShadowRoot
import io.github.shijianjs.ktjs.vaadin.sidenav.SideNavItemSlots
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.lumostyles.LumoCustomProperties
import io.github.shijianjs.ktjs.vaadin.sidenav.SideNavElement
import io.github.shijianjs.ktjs.vaadin.sidenav.SideNavItemElement
import web.cssom.functions.`var`
import web.html.HtmlTagName

/**
 * `<demo-app-side-nav>`: the seven top-level destinations the app layout examples share.
 *
 * A side navigation item carries no `path`: the demo is a hash-routed single page, so items render as
 * plain text instead of links that would navigate away. The items are the element's own, which keeps the
 * list of destinations — and their copy — in one place instead of in every layout example that draws a
 * drawer.
 */
internal class AppSideNav : CustomElementAdapter() {

    private val nav: SideNavElement =
        VaadinTagName.sideNav().apply {
            inlineStyle.margin = `var`(LumoCustomProperties.SPACE_S)
            append(
                item("vaadin:dashboard") { it.dashboard },
                item("vaadin:cart") { it.orders },
                item("vaadin:user-heart") { it.customers },
                item("vaadin:package") { it.products },
                item("vaadin:records") { it.documents },
                item("vaadin:list") { it.tasks },
                item("vaadin:chart") { it.analytics },
            )
        }

    init {
        attachShadowRoot().append(nav)
    }

    private fun item(iconName: String, copy: (AppSideNavTexts) -> String): SideNavItemElement =
        VaadinTagName.sideNavItem().apply {
            val label = HtmlTagName.span()
            appSideNavTexts.bind(label) { label.textContent = copy(it) }
            append(VaadinTagName.icon { icon = iconName }.apply { slot = SideNavItemSlots.prefix }, label)
        }

    companion object : AppSideNavDefaultReference(name = "demo-app-side-nav") {
        private val english: AppSideNavTexts =
            AppSideNavTexts(
                i18nLang = Langs.EN,
                dashboard = "Dashboard",
                orders = "Orders",
                customers = "Customers",
                products = "Products",
                documents = "Documents",
                tasks = "Tasks",
                analytics = "Analytics",
            )
        private val chinese: AppSideNavTexts =
            AppSideNavTexts(
                i18nLang = Langs.ZH_HANS,
                dashboard = "仪表盘",
                orders = "订单",
                customers = "客户",
                products = "产品",
                documents = "文档",
                tasks = "任务",
                analytics = "分析",
            )
        private val appSideNavTexts: Translations<AppSideNavTexts> = Translations(
            english,
            chinese,
        )
    }
}
