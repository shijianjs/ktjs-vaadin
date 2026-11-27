package demo.pages.display

import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Localized
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.dom.i18n.Langs

/** Every string this page shows, in one language. */
internal class BadgeTexts(
    override val i18nLang: Lang,
    val labelHeading: String,
    val labelHint: String,
    val pending: String,
    val confirmed: String,
    val warning: String,
    val denied: String,
    val colourHeading: String,
    val colourHint: String,
    val defaultCaption: String,
    val filledCaption: String,
    val iconsHeading: String,
    val iconsHint: String,
    val iconOnlyHeading: String,
    val iconOnlyHint: String,
    val name: String,
    val view: String,
    val comment: String,
    val edit: String,
    val cancelled: String,
    val permissionsCaption: String,
    val numberHeading: String,
    val numberHint: String,
    val newMessages: String,
    val completed: String,
    val failed: String,
    val numberOnlyHeading: String,
    val numberOnlyHint: String,
    val alerts: String,
    val highlightHeading: String,
    val highlightHint: String,
    val report: String,
    val dueDate: String,
    val assignee: String,
    val status: String,
    val inProgress: String,
    val onHold: String,
    val interactiveHeading: String,
    val interactiveHint: String,
    val profession: String,
    val professionName: (String) -> String,
    val noFilters: String,
    val filtersPrefix: String,
    val clearFilter: (String) -> String,
    val counterHeading: String,
    val counterHint: String,
    val unreadMessages: String,
    val inbox: String,
    val important: String,
    val spam: String,
    val archive: String,
    val dotHeading: String,
    val dotHint: String,
    val downloads: String,
    val completedLower: String,
    val liveHeading: String,
    val liveHint: String,
    val addOne: String,
) : Localized {

    companion object {

    private val english: BadgeTexts =
        BadgeTexts(
            i18nLang = Langs.EN,
            labelHeading = "Label",
            labelHint = "The default slot holds the text and the success / warning / error themes express the " +
                "state; with text only, the badge is a coloured label.",
            pending = "Pending",
            confirmed = "Confirmed",
            warning = "Warning",
            denied = "Denied",
            colourHeading = "Colour",
            colourHint = "The default is a tinted background; adding the filled variant gives a solid badge, so " +
                "both styles can be compared side by side.",
            defaultCaption = "Default",
            filledCaption = "filled",
            iconsHeading = "Icons",
            iconsHint = "slot=\"icon\" places an icon before the text; the has-icon state attribute follows the " +
                "slot content automatically.",
            iconOnlyHeading = "Icon-only",
            iconOnlyHint = "theme=\"icon-only\" hides the text but keeps it as the accessible name. The table uses " +
                "the same badges for booleans; the official example loads getUserPermissions(), this is fixed data.",
            name = "Name",
            view = "View",
            comment = "Comment",
            edit = "Edit",
            cancelled = "Cancelled",
            permissionsCaption = "Permissions table",
            numberHeading = "Number",
            numberHint = "number shows a count before the text; it is announced together with the text of the " +
                "default slot.",
            newMessages = "New messages",
            completed = "Completed",
            failed = "Failed",
            numberOnlyHeading = "Number-only",
            numberOnlyHint = "theme=\"number-only\" shows the number alone while the text stays the accessible " +
                "name — a good fit next to tabs and icons.",
            alerts = "Alerts",
            highlightHeading = "Highlighting information",
            highlightHint = "Badges turn a status column into something readable at a glance; the official column " +
                "renderer uses Lit, here a renderer lambda builds the vaadin-badge directly.",
            report = "Report",
            dueDate = "Due date",
            assignee = "Assignee",
            status = "Status",
            inProgress = "In progress",
            onHold = "On hold",
            interactiveHeading = "Interactive content",
            interactiveHint = "A badge can hold a button: picking a profession adds a badge with a clear button. " +
                "The official example loads the professions from the backend, a fixed list stands in here.",
            profession = "Profession",
            professionName = {
                when (it) {
                    "engineer" -> "Engineer"
                    "designer" -> "Designer"
                    "product-manager" -> "Product manager"
                    else -> "Researcher"
                }
            },
            noFilters = "No filters",
            filtersPrefix = "Filters: ",
            clearFilter = { "Clear filter: $it" },
            counterHeading = "Counter",
            counterHint = "Number-only badges inside tabs show unread counts; the text part is what screen " +
                "readers announce.",
            unreadMessages = "unread messages",
            inbox = "Inbox",
            important = "Important",
            spam = "Spam",
            archive = "Archive",
            dotHeading = "Dot",
            dotHint = "theme=\"dot\" shows a single dot (number and text are hidden), which is enough to say " +
                "\"there is something new\". It can also sit in the suffix slot of a button, absolutely " +
                "positioned over the icon.",
            downloads = "Downloads",
            completedLower = "completed",
            liveHeading = "Live updates",
            liveHint = "number can change at any time and the badge updates immediately; a count of 0 stays " +
                "visible (use the hidden attribute to hide the badge instead).",
            addOne = "Add one",
        )


    private val chinese: BadgeTexts =
        BadgeTexts(
            i18nLang = Langs.ZH_HANS,
            labelHeading = "标签",
            labelHint = "默认插槽放文本，theme 的 success / warning / error 表达状态；只给文本、不带数字时，徽标就是一个带底色的标签。",
            pending = "待处理",
            confirmed = "已确认",
            warning = "警告",
            denied = "已拒绝",
            colourHeading = "颜色",
            colourHint = "默认是浅色底；再加 filled 变体得到实心徽标，两种风格可以并排比较。",
            defaultCaption = "默认",
            filledCaption = "filled",
            iconsHeading = "图标",
            iconsHint = "slot=\"icon\" 在文字前面放图标；徽标的 has-icon 状态属性由插槽内容自动维护。",
            iconOnlyHeading = "只有图标",
            iconOnlyHint = "theme=\"icon-only\" 隐藏文字但保留为无障碍名称；表格里用同样的徽标表示布尔值，" +
                "官方示例的数据来自 getUserPermissions()，这里是固定数据。",
            name = "姓名",
            view = "查看",
            comment = "评论",
            edit = "编辑",
            cancelled = "已取消",
            permissionsCaption = "权限表格",
            numberHeading = "数字",
            numberHint = "number 在文字前显示计数；它和默认插槽的文本一起被朗读。",
            newMessages = "新消息",
            completed = "已完成",
            failed = "失败",
            numberOnlyHeading = "仅数字",
            numberOnlyHint = "theme=\"number-only\" 只显示数字，文本仍是可访问名称——适合放在 tab 或图标旁边。",
            alerts = "提醒",
            highlightHeading = "区分信息",
            highlightHint = "徽标最适合把状态列变成一眼可读的标记；官方示例的列渲染器用 Lit，这里用 renderer lambda " +
                "直接构造 vaadin-badge。",
            report = "报告",
            dueDate = "截止日期",
            assignee = "负责人",
            status = "状态",
            inProgress = "进行中",
            onHold = "暂缓",
            interactiveHeading = "可交互内容",
            interactiveHint = "徽标里可以放按钮：选中职业后加一个带清除按钮的徽标。官方示例的职业列表来自后端，这里用固定列表模拟。",
            profession = "职业",
            professionName = {
                when (it) {
                    "engineer" -> "工程师"
                    "designer" -> "设计师"
                    "product-manager" -> "产品经理"
                    else -> "研究员"
                }
            },
            noFilters = "没有筛选条件",
            filtersPrefix = "筛选：",
            clearFilter = { "清除筛选：$it" },
            counterHeading = "计数器",
            counterHint = "选项卡里的 number-only 徽标是未读计数；文字部分是读屏使用的说明。",
            unreadMessages = "未读消息",
            inbox = "收件箱",
            important = "重要",
            spam = "垃圾邮件",
            archive = "归档",
            dotHeading = "圆点",
            dotHint = "theme=\"dot\" 只显示一个圆点（数字与文本都隐藏），适合表达「有新内容」；也可以放进按钮的 suffix " +
                "插槽，用绝对定位压在图标角上。",
            downloads = "下载",
            completedLower = "已完成",
            liveHeading = "动态更新",
            liveHint = "number 可以随时修改，徽标立即更新；计数为 0 时仍然显示（与「不显示」用 hidden 属性区分）。",
            addOne = "加一",
        )


    val translations: Translations<BadgeTexts> = Translations(
        english,
        chinese,
    )
    }
}
