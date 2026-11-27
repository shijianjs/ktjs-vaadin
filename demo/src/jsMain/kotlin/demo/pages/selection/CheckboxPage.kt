package demo.pages.selection

import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.demo.page.Row
import io.github.shijianjs.ktjs.demo.page.Col
import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.demo.marker.dataTestAttr
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.vaadin.themablemixin.addTheme
import demo.CatalogEntry
import demo.Catalog
import demo.Groups
import demo.bi
import demo.pages.fixtures.people
import demo.ui.PageFrame
import demo.ui.PageMeta
import demo.ui.RecordedLog
import demo.ui.Readout
import demo.ui.joinValues
import demo.ui.listen
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.checkbox.CheckboxEvents
import io.github.shijianjs.ktjs.vaadin.checkboxgroup.CheckboxGroupEvents
import web.dom.clickEvent
import web.events.addHandler
import io.github.shijianjs.ktjs.vaadin.checkboxgroup.CheckboxGroupVariants

internal class CheckboxPage : DemoPage() {

    private val frame = PageFrame(ENTRY)

    private val log = RecordedLog<Pair<Boolean, Boolean>>(6)

    private val terms = VaadinTagName.checkbox()

    private val stateReadout = Readout("")

    private var lastValidation: Boolean? = null

    private val requiredResult = Readout("")

    private val exportGroup = VaadinTagName.checkboxGroup().addTheme(CheckboxGroupVariants.vertical)

    private val exportReadout = Readout("")

    init {
        frame.mount(this)

        fun check(label: (CheckboxTexts) -> String): io.github.shijianjs.ktjs.vaadin.checkbox.CheckboxElement =
            VaadinTagName.checkbox().also { node -> checkboxTexts.bind(node) { node.label = label(it) } }

        val basic = SectionBlock.NAME { show() }
        checkboxTexts.bind(basic.heading) { textContent = it.basicHeading }
        checkboxTexts.bind(basic.hint) { textContent = it.basicHint }
        checkboxTexts.bind(terms) { terms.label = it.acceptTerms }
        terms.dataTestAttr.value = "checkbox-basic"
        // `change` only fires for user interaction, so the event stream stays readable; the read-out
        // shows `checked-changed` working for programmatic updates as well.
        terms.listen(CheckboxEvents.change) {
            log.add(false to terms.checked) { (fromCode, value) ->
                if (fromCode) checkboxTexts.current.codeLine(value) else checkboxTexts.current.changeLine(value)
            }
        }
        terms.listen(CheckboxEvents.checkedChanged) { showChecked() }
        val toggleFromCode = VaadinTagName.button()
        checkboxTexts.bind(toggleFromCode) { textContent = it.toggleFromCode }
        toggleFromCode.clickEvent.addHandler {
            terms.checked = !terms.checked
            log.add(true to terms.checked) { (fromCode, value) ->
                if (fromCode) checkboxTexts.current.codeLine(value) else checkboxTexts.current.changeLine(value)
            }
        }
        basic.body.append(ExampleBox.NAME { add(Col.NAME { add(terms, Row.NAME { add(toggleFromCode, stateReadout.root) }, log.root) }) })
        body.append(basic.root)

        val labeling = SectionBlock.NAME { show() }
        checkboxTexts.bind(labeling.heading) { textContent = it.labelingHeading }
        checkboxTexts.bind(labeling.hint) { textContent = it.labelingHint }
        val agree = check { it.agree }
        val releases = check { it.releases }
        checkboxTexts.bind(releases) { releases.helperText = it.oneEmail }
        labeling.body.append(ExampleBox.NAME { add(Col.NAME { add(agree, releases) }) })
        body.append(labeling.root)

        val required = SectionBlock.NAME { show() }
        checkboxTexts.bind(required.heading) { textContent = it.requiredHeading }
        checkboxTexts.bind(required.hint) { textContent = it.requiredHint }
        val grant = check { it.grantView }
        grant.required = true
        checkboxTexts.bind(grant) { grant.errorMessage = it.fieldRequired }
        val submit = VaadinTagName.button()
        checkboxTexts.bind(submit) { textContent = it.validate }
        submit.clickEvent.addHandler {
            lastValidation = grant.validate()
            showValidation()
        }
        required.body.append(ExampleBox.NAME { add(Col.NAME { add(grant, Row.NAME { add(submit, requiredResult.root) }) }) })
        body.append(required.root)

        val indeterminate = SectionBlock.NAME { show() }
        checkboxTexts.bind(indeterminate.heading) { textContent = it.indeterminateHeading }
        checkboxTexts.bind(indeterminate.hint) { textContent = it.indeterminateHint }
        val users = people(3)
        val selectAll = check { it.notifyUsers }
        val userGroup = VaadinTagName.checkboxGroup().addTheme(CheckboxGroupVariants.vertical)
        checkboxTexts.bind(userGroup) { userGroup.label = it.usersToNotify }
        userGroup.append(
            *users.map { person ->
                VaadinTagName.checkbox {
                    value = person.displayName
                    textContent = person.displayName
                }
            }.toTypedArray(),
        )
        fun syncSelectAll() {
            val count = userGroup.value.size
            selectAll.checked = count == users.size
            selectAll.indeterminate = count in 1 until users.size
        }
        userGroup.value = arrayOf(users[0].displayName, users[2].displayName)
        syncSelectAll()
        selectAll.listen(CheckboxEvents.change) {
            userGroup.value = if (selectAll.checked) users.map { it.displayName }.toTypedArray() else arrayOf()
            syncSelectAll()
        }
        userGroup.listen(CheckboxGroupEvents.valueChanged) { syncSelectAll() }
        indeterminate.body.append(ExampleBox.NAME { add(Col.NAME { add(selectAll, userGroup) }) })
        body.append(indeterminate.root)

        val orientation = SectionBlock.NAME { show() }
        checkboxTexts.bind(orientation.heading) { textContent = it.orientationHeading }
        checkboxTexts.bind(orientation.hint) { textContent = it.orientationHint }
        val permissions = VaadinTagName.checkboxGroup().addTheme(CheckboxGroupVariants.horizontal)
        checkboxTexts.bind(permissions) { permissions.label = it.permissions }
        permissions.append(
            option("read") { it.read },
            option("edit") { it.edit },
            option("delete") { it.delete },
        )
        val days = VaadinTagName.checkboxGroup().addTheme(CheckboxGroupVariants.vertical)
        checkboxTexts.bind(days) { days.label = it.workingDays }
        listOf(
            "monday" to { copy: CheckboxTexts -> copy.monday },
            "tuesday" to { copy: CheckboxTexts -> copy.tuesday },
            "wednesday" to { copy: CheckboxTexts -> copy.wednesday },
            "thursday" to { copy: CheckboxTexts -> copy.thursday },
            "friday" to { copy: CheckboxTexts -> copy.friday },
            "saturday" to { copy: CheckboxTexts -> copy.saturday },
            "sunday" to { copy: CheckboxTexts -> copy.sunday },
        ).forEach { (value, copy) ->
            val node = VaadinTagName.checkbox { this.value = value }
            checkboxTexts.bind(node) { node.textContent = copy(it) }
            days.append(node)
        }
        val manufacturers = VaadinTagName.checkboxGroup().addTheme(CheckboxGroupVariants.vertical)
        checkboxTexts.bind(manufacturers) { manufacturers.label = it.manufacturer }
        manufacturers.append(
            *listOf("Akuchi", "Broek", "Wulf").mapIndexed { index, name ->
                VaadinTagName.checkbox {
                    value = "$index"
                    textContent = name
                }
            }.toTypedArray(),
        )
        val statuses = VaadinTagName.checkboxGroup().addTheme(CheckboxGroupVariants.vertical)
        checkboxTexts.bind(statuses) { statuses.label = it.status }
        statuses.append(
            option("0") { it.inProgress },
            option("1") { it.done },
            option("2") { it.cancelled },
        )
        val adjacent = Col.NAME { add(manufacturers, statuses) }
        orientation.body.append(
            ExampleBox.NAME { add(permissions) },
            ExampleBox.NAME { add(days) },
            ExampleBox.NAME { add(adjacent) },
        )
        body.append(orientation.root)

        val preset = SectionBlock.NAME { show() }
        checkboxTexts.bind(preset.heading) { textContent = it.presetHeading }
        checkboxTexts.bind(preset.hint) { textContent = it.presetHint }
        checkboxTexts.bind(exportGroup) { exportGroup.label = it.exportData }
        exportGroup.value = arrayOf("0", "2")
        exportGroup.append(
            option("0") { it.orderId },
            option("1") { it.productName },
            option("2") { it.customer },
            option("3") { it.statusColumn },
        )
        exportGroup.listen(CheckboxGroupEvents.valueChanged) { showExport() }
        preset.body.append(ExampleBox.NAME { add(Col.NAME { add(exportGroup, exportReadout.root) }) })
        body.append(preset.root)

        val styles = SectionBlock.NAME { show() }
        checkboxTexts.bind(styles.heading) { textContent = it.stylesHeading }
        checkboxTexts.bind(styles.hint) { textContent = it.stylesHint }
        val styled = VaadinTagName.checkboxGroup().addTheme(CheckboxGroupVariants.helperAbove, CheckboxGroupVariants.vertical)
        checkboxTexts.bind(styled) { styled.label = it.label }
        checkboxTexts.bind(styled) { styled.helperText = it.helperText }
        styled.append(
            *listOf("Item 1", "Item 2", "Item 3").map { label ->
                VaadinTagName.checkbox {
                    value = label
                    textContent = label
                }
            }.toTypedArray(),
        )
        styles.body.append(ExampleBox.NAME { add(styled) })
        body.append(styles.root)

        checkboxTexts.bind(this) { showCopy(it) }
    }

    private fun option(
        value: String,
        copy: (CheckboxTexts) -> String,
    ) = VaadinTagName.checkbox { this.value = value }.also { node ->
        checkboxTexts.bind(node) { node.textContent = copy(it) }
    }

    /** Writes the page's copy into the nodes that are not bound one by one. */
    private fun showCopy(copy: CheckboxTexts) {
        val meta = ENTRY.meta
        setTitle(meta.titleFor(copy.i18nLang))
        setSummary(meta.summaryFor(copy.i18nLang))

        showChecked()
        showValidation()
        showExport()
        log.replay(false to false)
    }

    private fun showChecked() {
        stateReadout.set(checkboxTexts.current.checkedPrefix + terms.checked)
    }

    private fun showValidation() {
        val copy = checkboxTexts.current
        val result = lastValidation
        requiredResult.set(
            if (result == null) copy.notValidated
            else copy.validationPrefix + (if (result) copy.passed else copy.failed),
        )
    }

    private fun showExport() {
        exportReadout.set("value = ", joinValues(exportGroup.value).ifEmpty { checkboxTexts.current.emptyValue })
    }

    companion object : CheckboxPageDefaultReference() {
        val ENTRY: CatalogEntry =
            CatalogEntry(
                id = "checkbox",
                group = Groups.SELECTION,
                meta =
                    PageMeta(
                        title = bi("Checkbox", "Checkbox"),
                        summary =
                            bi(
                                "单个勾选框：checked / indeterminate 三态、只读、禁用与 change 事件。",
                                "Single checkbox: checked / indeterminate tri-state, read-only, disabled and " +
                                    "change events.",
                            ),
                        docsUrl = "${Catalog.DOCS_BASE}/checkbox",
                        sourcePath = "pages/selection/CheckboxPage.kt",
                    ),
                kitPage = { CheckboxPage.NAME() },
            )

        private val english: CheckboxTexts =
            CheckboxTexts(
                i18nLang = Langs.EN,
                basicHeading = "Basic usage",
                basicHint = "checked reflects the tick state; change only fires for user interaction, while " +
                    "checked-changed also fires when code sets the property.",
                acceptTerms = "I accept the terms and conditions",
                toggleFromCode = "Toggle from code",
                checkedPrefix = "checked = ",
                changeLine = { "change · $it" },
                codeLine = { "checked-changed (from code) · $it" },
                labelingHeading = "Label and helper text",
                labelingHint = "label is the visible caption; helper-text explains the expected input. Both are " +
                    "set through properties.",
                agree = "Yes, I agree",
                releases = "Receive release notifications",
                oneEmail = "At most one email per day",
                requiredHeading = "Required",
                requiredHint = "required makes an empty value invalid; error-message is shown below the field " +
                    "when validation fails.",
                grantView = "Grant view permissions",
                fieldRequired = "This field is required",
                notValidated = "Not validated yet",
                validate = "Validate",
                validationPrefix = "Validation: ",
                passed = "passed",
                failed = "failed",
                indeterminateHeading = "Indeterminate",
                indeterminateHint = "The \"select all\" checkbox uses indeterminate for a partial selection; it " +
                    "is derived from the number of selected items together with checked.",
                notifyUsers = "Notify users",
                usersToNotify = "Users to notify",
                orientationHeading = "Orientation",
                orientationHint = "theme=\"horizontal\" lays the options out in a row, vertical stacks them; " +
                    "adjacent groups read better with a gap between them.",
                permissions = "Permissions",
                read = "Read",
                edit = "Edit",
                delete = "Delete",
                workingDays = "Working days",
                monday = "Monday",
                tuesday = "Tuesday",
                wednesday = "Wednesday",
                thursday = "Thursday",
                friday = "Friday",
                saturday = "Saturday",
                sunday = "Sunday",
                manufacturer = "Manufacturer",
                status = "Status",
                inProgress = "In progress",
                done = "Done",
                cancelled = "Cancelled",
                presetHeading = "Preset value",
                presetHint = "value can be assigned directly; value-changed reports the new array after user edits.",
                exportData = "Export data",
                orderId = "Order ID",
                productName = "Product name",
                customer = "Customer",
                statusColumn = "Status",
                emptyValue = "[]",
                stylesHeading = "Style variants",
                stylesHint = "helper-above-field moves the helper text between the label and the options.",
                label = "Label",
                helperText = "Helper text",
            )
        private val chinese: CheckboxTexts =
            CheckboxTexts(
                i18nLang = Langs.ZH_HANS,
                basicHeading = "基本用法",
                basicHint = "checked 反映勾选状态；change 只在用户操作时触发，checked-changed 在属性被代码设置时也会触发。",
                acceptTerms = "我接受条款与条件",
                toggleFromCode = "程序化切换",
                checkedPrefix = "checked = ",
                changeLine = { "change · $it" },
                codeLine = { "checked-changed（程序设置）· $it" },
                labelingHeading = "标签与辅助信息",
                labelingHint = "label 是可见标签；helper-text 提示填写方式，两者都通过 property 设置。",
                agree = "我同意",
                releases = "接收发布通知",
                oneEmail = "每天最多一封邮件",
                requiredHeading = "必填",
                requiredHint = "required 让空值无法通过校验；error-message 是失败时显示在字段下方的文案。",
                grantView = "授予查看权限",
                fieldRequired = "此项为必填",
                notValidated = "尚未校验",
                validate = "校验",
                validationPrefix = "校验：",
                passed = "通过",
                failed = "失败",
                indeterminateHeading = "不确定态",
                indeterminateHint = "「全选」勾选框用 indeterminate 表示部分选中；它与组件的 checked 一起由选中数量派生。",
                notifyUsers = "通知所有用户",
                usersToNotify = "接收通知的用户",
                orientationHeading = "方向",
                orientationHint = "theme=\"horizontal\" 让选项横排，vertical 让选项竖排；相邻的两个组之间留出间距更易读。",
                permissions = "权限",
                read = "读取",
                edit = "编辑",
                delete = "删除",
                workingDays = "工作日",
                monday = "周一",
                tuesday = "周二",
                wednesday = "周三",
                thursday = "周四",
                friday = "周五",
                saturday = "周六",
                sunday = "周日",
                manufacturer = "制造商",
                status = "状态",
                inProgress = "进行中",
                done = "已完成",
                cancelled = "已取消",
                presetHeading = "预设值",
                presetHint = "value 可以直接赋值；value-changed 报告用户改动后的数组。",
                exportData = "导出数据",
                orderId = "订单号",
                productName = "产品名称",
                customer = "客户",
                statusColumn = "状态",
                emptyValue = "[]",
                stylesHeading = "样式变体",
                stylesHint = "helper-above-field 把辅助信息放到标签与选项之间。",
                label = "标签",
                helperText = "辅助信息",
            )
        private val checkboxTexts: Translations<CheckboxTexts> = Translations(
            english,
            chinese,
        )
    }
}
