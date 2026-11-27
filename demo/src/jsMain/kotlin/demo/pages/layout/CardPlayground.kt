package demo.pages.layout

import demo.ui.listen
import io.github.shijianjs.ktjs.dom.element.inlineStyle
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.webcomponent.CustomElementAdapter
import io.github.shijianjs.ktjs.dom.webcomponent.attachShadowRoot
import io.github.shijianjs.ktjs.vaadin.card.CardSlots
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.card.CardElement
import io.github.shijianjs.ktjs.vaadin.checkboxgroup.CheckboxGroupEvents
import io.github.shijianjs.ktjs.vaadin.select.SelectEvents
import io.github.shijianjs.ktjs.vaadin.themablemixin.addTheme
import web.cssom.rem
import web.html.HTMLElement
import web.html.HtmlTagName
import io.github.shijianjs.ktjs.vaadin.badge.BadgeVariants
import io.github.shijianjs.ktjs.vaadin.card.CardVariants
import io.github.shijianjs.ktjs.vaadin.checkboxgroup.CheckboxGroupVariants
import io.github.shijianjs.ktjs.vaadin.card.CardVariant
import io.github.shijianjs.ktjs.demo.marker.dataTestAttr

/**
 * `<demo-card-playground>`: the interactive card of the card page — the preview on the left, the slot,
 * media, content and theme controls on the right.
 *
 * The playground owns both the card it edits and the controls that edit it: ticking a slot detaches or
 * reattaches nodes, changing the media or content swaps the node in the same slot, and the theme check
 * boxes rewrite the card's theme list. Nothing is rebuilt, so a language switch keeps every node where
 * the reader left it.
 */
internal class CardPlayground : CustomElementAdapter() {
    private val preview: HTMLElement = HtmlTagName.div()

    private val playground: CardElement = VaadinTagName.card().apply {
        dataTestAttr.value = "card-playground"
        addTheme(CardVariants.outlined, CardVariants.elevated, CardVariants.coverMedia)
        inlineStyle.maxWidth = 24.rem
    }

    private val mediaNodes: Array<HTMLElement> = arrayOf(CardMediaImage.NAME { show(null) }, CardMediaIcon.NAME(), CardMediaAvatar.NAME { show("L") })

    private val contentNodes: Array<HTMLElement> =
        arrayOf(CardContentText.NAME(), CardContentScroller.NAME(), CardContentImage.NAME())

    private var mediaNode: HTMLElement = mediaNodes[0]

    private var contentNode: HTMLElement = contentNodes[0]

    private val header = CardHeader.NAME()

    private val titleNode = CardSlotText.NAME { show(CardSlots.title, "") }

    private val subtitleNode = CardSlotText.NAME { show(CardSlots.subtitle, "") }

    private val suffixBadge = VaadinTagName.badge().addTheme(BadgeVariants.success).apply { slot = CardSlots.headerSuffix }

    private val footerButton = VaadinTagName.button().apply { slot = CardSlots.footer }

    init {
        preview.style.apply {
            setProperty("flex", "1 1 20rem")
            setProperty("min-width", "18rem")
        }
        preview.append(playground)

        CardTexts.translations.bind(titleNode) { titleNode.textContent = it.lapland }
        CardTexts.translations.bind(subtitleNode) { subtitleNode.textContent = it.exoticNorth }
        CardTexts.translations.bind(suffixBadge) { suffixBadge.textContent = it.arctic }
        CardTexts.translations.bind(footerButton) { footerButton.textContent = it.bookVacation }

        attachShadowRoot().append(preview, controls())
    }

    override fun connectedCallback() {
        style.apply {
            setProperty("display", "flex")
            setProperty("flex-wrap", "wrap")
            setProperty("align-items", "flex-start")
            setProperty("column-gap", "24px")
            setProperty("row-gap", "24px")
        }
    }

    /** The right-hand column: slot checkboxes, the two selects and the theme checkboxes. */
    private fun controls(): HTMLElement {
        val nodes =
            linkedMapOf(
                "media" to mediaNode,
                "header-prefix" to VaadinTagName.avatar { abbr = "L" }.apply { slot = CardSlots.headerPrefix },
                "header" to header,
                "title" to titleNode,
                "subtitle" to subtitleNode,
                "header-suffix" to suffixBadge,
                "content" to contentNode,
                "footer" to footerButton,
            )
        playground.append(*nodes.values.toTypedArray())

        val slotGroup = VaadinTagName.checkboxGroup().addTheme(CheckboxGroupVariants.vertical)
        CardTexts.translations.bind(slotGroup) { slotGroup.label = it.slotsLabel }
        val mediaSlotBox = playgroundCheckbox("media", "")
        CardTexts.translations.bind(mediaSlotBox) { mediaSlotBox.label = it.mediaSlot }
        val contentSlotBox = playgroundCheckbox("content", "")
        CardTexts.translations.bind(contentSlotBox) { contentSlotBox.label = it.contentSlot }
        slotGroup.append(
            mediaSlotBox,
            playgroundCheckbox("header-prefix", "Header Prefix"),
            playgroundCheckbox("header", "Header"),
            playgroundCheckbox("title", "Title"),
            playgroundCheckbox("subtitle", "Subtitle"),
            playgroundCheckbox("header-suffix", "Header Suffix"),
            contentSlotBox,
            playgroundCheckbox("footer", "Footer"),
        )

        val mediaSelect =
            VaadinTagName.select {
                items = selectOptions("Image", "Icon", "Avatar")
                value = "0"
            }
        CardTexts.translations.bind(mediaSelect) { mediaSelect.label = it.mediaLabel }
        val contentSelect =
            VaadinTagName.select {
                items = selectOptions("Text", "Scroller", "Image & Text")
                value = "0"
            }
        CardTexts.translations.bind(contentSelect) { contentSelect.label = it.contentLabel }

        val themeGroup = VaadinTagName.checkboxGroup().addTheme(CheckboxGroupVariants.vertical)
        CardTexts.translations.bind(themeGroup) { themeGroup.label = it.themeLabel }
        themeGroup.append(
            playgroundCheckbox("outlined", "Outlined"),
            playgroundCheckbox("elevated", "Elevated"),
            playgroundCheckbox("horizontal", "Horizontal"),
            playgroundCheckbox("stretch-media", "Stretch Media"),
            playgroundCheckbox("cover-media", "Cover Media"),
        )
        themeGroup.value = arrayOf("outlined", "elevated", "cover-media")

        fun syncSlots() {
            val checked = slotGroup.value.toSet()
            nodes.forEach { (key, node) ->
                if (key in checked) {
                    if (node.parentNode == null) playground.append(node)
                } else if (node.parentNode === playground) {
                    node.remove()
                }
            }
            contentSelect.disabled = "content" !in checked
            mediaSelect.disabled = "media" !in checked
        }

        slotGroup.value = arrayOf("media", "content", "title", "subtitle", "header-suffix", "footer")
        slotGroup.listen(CheckboxGroupEvents.valueChanged) { syncSlots() }
        syncSlots()

        themeGroup.listen(CheckboxGroupEvents.valueChanged) {
            playground.addTheme(*themeGroup.value.map(::CardVariant).toTypedArray())
        }

        mediaSelect.listen(SelectEvents.valueChanged) {
            val next = mediaNodes[mediaSelect.value.toIntOrNull() ?: 0]
            if (mediaNode.parentNode === playground) mediaNode.remove()
            mediaNode = next
            nodes["media"] = next
            if ("media" in slotGroup.value) playground.append(next)
        }
        contentSelect.listen(SelectEvents.valueChanged) {
            val next = contentNodes[contentSelect.value.toIntOrNull() ?: 0]
            if (contentNode.parentNode === playground) contentNode.remove()
            contentNode = next
            nodes["content"] = next
            if ("content" in slotGroup.value) playground.append(next)
        }

        return HtmlTagName.div().apply {
            style.apply {
                setProperty("display", "flex")
                setProperty("flex-direction", "column")
                setProperty("row-gap", "16px")
                setProperty("min-width", "14rem")
            }
            append(slotGroup, mediaSelect, contentSelect, themeGroup)
        }
    }

    companion object : CardPlaygroundDefaultReference(name = "demo-card-playground")
}
