package demo.pages.data

import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.demo.page.Col
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.demo.marker.dataTestAttr
import io.github.shijianjs.ktjs.dom.element.invoke
import demo.CatalogEntry
import demo.Catalog
import demo.Groups
import demo.bi
import demo.ui.EventLog
import demo.ui.PageMeta
import demo.ui.PageFrame
import demo.ui.Readout
import demo.ui.listen
import js.objects.unsafeJso
import io.github.shijianjs.ktjs.vaadin.messageinput.MessageInputEvents
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.notification.Notification
import io.github.shijianjs.ktjs.vaadin.notification.NotificationShowOptions

// ---------------------------------------------------------------------------------------------
// Message Input
//
// docs: messages/message-input-component.ts (Notification on submit) and message-basic.ts
// (Message List + Message Input).
// ---------------------------------------------------------------------------------------------

internal class MessageInputPage : DemoPage() {

    private val frame = PageFrame(ENTRY)

    /** The single example's state lines; kept so a language switch can rewrite what is still untouched. */
    private val readout = Readout(english.notSentYet)

    private val log = EventLog(4, english.noEvents)

    private val liveList = VaadinTagName.messageList()

    private val liveLog = EventLog(4, english.noEvents)

    private var sent = false

    init {
        frame.mount(this)

        val basic = SectionBlock.NAME { show() }
        messageInputTexts.bind(basic.heading) { textContent = it.basicHeading }
        messageInputTexts.bind(basic.hint) { textContent = it.basicHint }

        val input = VaadinTagName.messageInput()
        input.dataTestAttr.value = "message-input"
        input.listen(MessageInputEvents.submit) {
            val text = input.value
            val copy = messageInputTexts.current
            sent = text.isNotEmpty()
            if (sent) readout.set(copy.sentPrefix, text) else readout.set(copy.notSentYet)
            log.add("submit · $text")
            Notification.show(
                copy.receivedPrefix + text,
                unsafeJso<NotificationShowOptions> { position = "middle" },
            )
            input.value = ""
        }
        basic.body.append(ExampleBox.NAME { add(Col.NAME { add(input, readout.root, log.root) }) })
        body.append(basic.root)

        val combined = SectionBlock.NAME { show() }
        messageInputTexts.bind(combined.heading) { textContent = it.combinedHeading }
        messageInputTexts.bind(combined.hint) { textContent = it.combinedHint }

        liveList.items = arrayOf(seed(english))
        val liveInput = VaadinTagName.messageInput()
        liveInput.listen(MessageInputEvents.submit) {
            val text = liveInput.value
            if (text.isNotEmpty()) {
                val copy = messageInputTexts.current
                liveList.items =
                    appendMessage(
                        liveList.items,
                        message(
                            text = text,
                            time = copy.rightNow,
                            userName = copy.milla,
                            userAbbr = "MS",
                            userColorIndex = 3,
                        ),
                    )
                liveLog.add("submit · $text")
                liveInput.value = ""
            }
        }
        combined.body.append(ExampleBox.NAME { add(Col.NAME { add(liveList, liveInput, liveLog.root) }) })
        body.append(combined.root)

        val disabled = SectionBlock.NAME { show() }
        messageInputTexts.bind(disabled.heading) { textContent = it.disabledHeading }
        messageInputTexts.bind(disabled.hint) { textContent = it.disabledHint }
        val disabledInput = VaadinTagName.messageInput()
        disabledInput.disabled = true
        disabled.body.append(ExampleBox.NAME { add(disabledInput) })
        body.append(disabled.root)

        messageInputTexts.bind(this) { showCopy(it) }
    }

    /** The one message the live list starts with; rewritten while nothing has been submitted. */
    private fun seed(copy: MessageInputTexts) =
        message(
            text = copy.saySomething,
            time = "09:00",
            userName = "System",
            userAbbr = "SY",
        )

    /** Writes the page's copy into the nodes that are not bound one by one. */
    private fun showCopy(copy: MessageInputTexts) {
        val meta = ENTRY.meta
        setTitle(meta.titleFor(copy.i18nLang))
        setSummary(meta.summaryFor(copy.i18nLang))

        if (!sent) readout.set(copy.notSentYet)
        log.placeholder(copy.noEvents)
        liveLog.placeholder(copy.noEvents)
        // A list the reader has not typed into holds this page's own seed line, not their content.
        if ((liveList.items?.size ?: 0) <= 1) liveList.items = arrayOf(seed(copy))
    }

    companion object : MessageInputPageDefaultReference() {
        val ENTRY: CatalogEntry =
            CatalogEntry(
                id = "message-input",
                group = Groups.DATA,
                meta =
                    PageMeta(
                        title = bi("Message Input", "Message Input"),
                        summary =
                            bi(
                                "消息输入框：value 与 submit 事件，适合与 Message List 组合。",
                                "Message input field: value and the submit event, designed to pair with Message List.",
                            ),
                        docsUrl = "${Catalog.DOCS_BASE}/message-input",
                        sourcePath = "pages/data/MessageInputPage.kt",
                    ),
                kitPage = { MessageInputPage.NAME() },
            )

        private val english: MessageInputTexts = MessageInputTexts(
            i18nLang = Langs.EN,
            basicHeading = "Basic usage",
            basicHint = "Enter or the send button fires submit; value is not cleared automatically and the caller " +
                "decides. The docs show the received value in a Notification.",
            notSentYet = "Not sent yet",
            sentPrefix = "Sent: ",
            receivedPrefix = "Message received: ",
            combinedHeading = "With a message list",
            combinedHint = "items is a plain array and replacing it updates the list in place; this appends what the " +
                "input submits, which is the basic chat interface of the docs' Message List + Message Input example.",
            saySomething = "Say something.",
            rightNow = "seconds ago",
            milla = "Milla Sting",
            disabledHeading = "Disabled",
            disabledHint = "disabled locks both the text area and the send button.",
            noEvents = "No events yet",
        )
        private val chinese: MessageInputTexts = MessageInputTexts(
            i18nLang = Langs.ZH_HANS,
            basicHeading = "基本用法",
            basicHint = "回车或点击发送触发 submit；value 不会自动清空，由调用方决定。文档示例把收到的内容用 " +
                "Notification 弹出来。",
            notSentYet = "尚未发送",
            sentPrefix = "已发送：",
            receivedPrefix = "收到消息：",
            combinedHeading = "与消息列表组合",
            combinedHint = "items 是普通数组，替换后列表局部更新；这里把输入框提交的内容追加进列表，" +
                "就是文档里 Message List + Message Input 的基本聊天界面。",
            saySomething = "说点什么吧。",
            rightNow = "刚刚",
            milla = "米拉",
            disabledHeading = "禁用",
            disabledHint = "disabled 同时锁住文本域和发送按钮。",
            noEvents = "尚未触发事件",
        )
        private val messageInputTexts: Translations<MessageInputTexts> = Translations(
            english,
            chinese,
        )
    }
}
