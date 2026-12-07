package demo.pages.layout

import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.dom.element.inlineStyle
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.vaadin.card.CardSlots
import io.github.shijianjs.ktjs.vaadin.themablemixin.addTheme
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.demo.page.Grid
import demo.CatalogEntry
import demo.Catalog
import demo.Groups
import demo.bi
import demo.ui.PageMeta
import demo.ui.PageFrame
import io.github.shijianjs.ktjs.dom.css.cssSheet
import web.cssom.CSSStyleSheet
import web.cssom.number
import web.cssom.rem
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.icons.registerVaadinIcons
import web.html.HTMLElement
import web.html.HtmlTagName
import web.cssom.ClassName
import io.github.shijianjs.ktjs.dom.css.dsl.className
import io.github.shijianjs.ktjs.vaadin.badge.BadgeVariants
import io.github.shijianjs.ktjs.vaadin.card.CardVariants
import io.github.shijianjs.ktjs.dom.css.dsl.invoke

internal class CardPage : DemoPage() {

    private val frame: PageFrame = PageFrame(ENTRY)

    /** Card elements that own a text table of their own and want the current language. */

    init {
        frame.mount(this)
        addSheet(CARD_SHEET)
        registerVaadinIcons()

        val content = SectionBlock.NAME { show() }
        CardTexts.translations.bind(content.heading) { content.heading.textContent = it.contentHeading }
        CardTexts.translations.bind(content.hint) { content.hint.textContent = it.contentHint }
        val contentCard = VaadinTagName.card()
        contentCard.append(HtmlTagName.p(), HtmlTagName.p())
        val contentParagraphs = contentCard.children
        CardTexts.translations.bind(contentParagraphs.item(0) as HTMLElement) { (contentParagraphs.item(0) as HTMLElement).textContent = it.longText }
        CardTexts.translations.bind(contentParagraphs.item(1) as HTMLElement) { (contentParagraphs.item(1) as HTMLElement).textContent = it.samiText }
        content.body.append(ExampleBox.NAME { add(contentCard) })
        body.append(content.root)

        val titles = SectionBlock.NAME { show() }
        CardTexts.translations.bind(titles.heading) { titles.heading.textContent = it.titlesHeading }
        CardTexts.translations.bind(titles.hint) { titles.hint.textContent = it.titlesHint }
        val slotTitles = VaadinTagName.card()
        slotTitles.append(
            CardSlotText.NAME { show(CardSlots.title, "") }.also { node -> CardTexts.translations.bind(node) { node.textContent = it.lapland } },
            CardSlotText.NAME { show(CardSlots.subtitle, "") }.also { node -> CardTexts.translations.bind(node) { node.textContent = it.exoticNorth } },
            HtmlTagName.div().also { node -> CardTexts.translations.bind(node) { node.textContent = it.shortText } },
        )
        val propertyTitle = VaadinTagName.card {
            titleHeadingLevel = 3.0
        }
        CardTexts.translations.bind(propertyTitle) { propertyTitle.cardTitle = it.lapland }
        propertyTitle.append(HtmlTagName.div().also { node -> CardTexts.translations.bind(node) { node.textContent = it.shortText } })
        slotTitles.className = CARD_DEMO
        propertyTitle.className = CARD_DEMO
        titles.body.append(ExampleBox.NAME { add(Grid.NAME { show(260); add(slotTitles, propertyTitle) }) })
        body.append(titles.root)

        val header = SectionBlock.NAME { show() }
        CardTexts.translations.bind(header.heading) { header.heading.textContent = it.headerHeading }
        CardTexts.translations.bind(header.hint) { header.hint.textContent = it.headerHint }
        val headerCard = CardHeader.NAME()
        headerCard.append(HtmlTagName.div().also { node -> CardTexts.translations.bind(node) { node.textContent = it.shortText } })
        val prefixCard = VaadinTagName.card()
        prefixCard.append(
            VaadinTagName.avatar {}.apply {
                slot = CardSlots.headerPrefix
                CardTexts.translations.bind(this) { name = it.lapland }
            },
            CardSlotText.NAME { show(CardSlots.title, "") }.also { node -> CardTexts.translations.bind(node) { node.textContent = it.lapland } },
            CardSlotText.NAME { show(CardSlots.subtitle, "") }.also { node -> CardTexts.translations.bind(node) { node.textContent = it.exoticNorth } },
            HtmlTagName.div().also { node -> CardTexts.translations.bind(node) { node.textContent = it.shortText } },
        )
        val suffixCard = VaadinTagName.card()
        suffixCard.append(
            CardSlotText.NAME { show(CardSlots.title, "") }.also { node -> CardTexts.translations.bind(node) { node.textContent = it.lapland } },
            CardSlotText.NAME { show(CardSlots.subtitle, "") }.also { node -> CardTexts.translations.bind(node) { node.textContent = it.exoticNorth } },
            VaadinTagName.badge().addTheme(BadgeVariants.success).apply {
                slot = CardSlots.headerSuffix
                CardTexts.translations.bind(this) { textContent = it.arctic }
            },
            HtmlTagName.div().also { node -> CardTexts.translations.bind(node) { node.textContent = it.shortText } },
        )
        header.body.append(ExampleBox.NAME { add(Grid.NAME { show(260); add(headerCard, prefixCard, suffixCard) }) })
        body.append(header.root)

        val media = SectionBlock.NAME { show() }
        CardTexts.translations.bind(media.heading) { media.heading.textContent = it.mediaHeading }
        CardTexts.translations.bind(media.hint) { media.hint.textContent = it.mediaHint }
        val imageCard = VaadinTagName.card()
        imageCard.append(
            CardMediaImage.NAME { show(100) },
            HtmlTagName.div().also { node -> CardTexts.translations.bind(node) { node.textContent = it.shortText } },
        )
        val iconCard = VaadinTagName.card()
        iconCard.append(
            CardMediaIcon.NAME(),
            HtmlTagName.div().also { node -> CardTexts.translations.bind(node) { node.textContent = it.shortText } },
        )
        val avatarCard = VaadinTagName.card()
        avatarCard.append(
            VaadinTagName.avatar {}.apply {
                slot = CardSlots.media
                CardTexts.translations.bind(this) { name = it.lapland }
            },
            HtmlTagName.div().also { node -> CardTexts.translations.bind(node) { node.textContent = it.shortText } },
        )
        media.body.append(ExampleBox.NAME { add(Grid.NAME { show(260); add(imageCard, iconCard, avatarCard) }) })
        body.append(media.root)

        val footer = SectionBlock.NAME { show() }
        CardTexts.translations.bind(footer.heading) { footer.heading.textContent = it.footerHeading }
        CardTexts.translations.bind(footer.hint) { footer.hint.textContent = it.footerHint }
        val footerCard = VaadinTagName.card()
        footerCard.inlineStyle.height = 15.rem
        footerCard.append(
            CardSlotText.NAME { show(CardSlots.title, "") }.also { node -> CardTexts.translations.bind(node) { node.textContent = it.lapland } },
            HtmlTagName.div().also { node -> CardTexts.translations.bind(node) { node.textContent = it.shortText } },
            VaadinTagName.button().apply {
                slot = CardSlots.footer
                CardTexts.translations.bind(this) { textContent = it.bookVacation }
            },
            VaadinTagName.button().apply {
                slot = CardSlots.footer
                CardTexts.translations.bind(this) { textContent = it.learnMore }
            },
        )
        footerCard.className = CARD_DEMO
        footer.body.append(ExampleBox.NAME { add(footerCard) })
        body.append(footer.root)

        val variants = SectionBlock.NAME { show() }
        CardTexts.translations.bind(variants.heading) { variants.heading.textContent = it.variantsHeading }
        CardTexts.translations.bind(variants.hint) { variants.hint.textContent = it.variantsHint }
        variants.body.append(
            ExampleBox.NAME { add(Grid.NAME { show(260); add(VaadinTagName.card { cardTitle = "Default" }.apply {
                        append(HtmlTagName.div().also { node -> CardTexts.translations.bind(node) { node.textContent = it.defaultCardText } })
                    }, VaadinTagName.card { cardTitle = "Outlined" }.addTheme(CardVariants.outlined).apply {
                        append(HtmlTagName.div().also { node -> CardTexts.translations.bind(node) { node.textContent = it.outlinedCardText } })
                    }, VaadinTagName.card { cardTitle = "Elevated" }.addTheme(CardVariants.elevated).apply {
                        append(HtmlTagName.div().also { node -> CardTexts.translations.bind(node) { node.textContent = it.elevatedCardText } })
                    }) }) },
        )
        body.append(variants.root)

        val combined = SectionBlock.NAME { show() }
        CardTexts.translations.bind(combined.heading) { combined.heading.textContent = it.combinedHeading }
        CardTexts.translations.bind(combined.hint) { combined.hint.textContent = it.combinedHint }
        val combinedCard = VaadinTagName.card()
        combinedCard.addTheme(CardVariants.outlined, CardVariants.elevated, CardVariants.horizontal, CardVariants.coverMedia)
        combinedCard.inlineStyle.maxWidth = 34.rem
        combinedCard.append(
            CardMediaImage.NAME { show(null) },
            CardSlotText.NAME { show(CardSlots.title, "") }.also { node -> CardTexts.translations.bind(node) { node.textContent = it.lapland } },
            CardSlotText.NAME { show(CardSlots.subtitle, "") }.also { node -> CardTexts.translations.bind(node) { node.textContent = it.exoticNorth } },
            HtmlTagName.div().also { node -> CardTexts.translations.bind(node) { node.textContent = it.shortText } },
        )
        val stretchCard = VaadinTagName.card()
        stretchCard.addTheme(CardVariants.stretchMedia)
        stretchCard.append(
            CardMediaImage.NAME { show(null) },
            CardSlotText.NAME { show(CardSlots.title, "") }.also { node -> CardTexts.translations.bind(node) { node.textContent = it.lapland } },
            CardSlotText.NAME { show(CardSlots.subtitle, "") }.also { node -> CardTexts.translations.bind(node) { node.textContent = it.exoticNorth } },
            HtmlTagName.div().also { node -> CardTexts.translations.bind(node) { node.textContent = it.shortText } },
        )
        val horizontalCard = VaadinTagName.card()
        horizontalCard.addTheme(CardVariants.horizontal)
        horizontalCard.append(
            VaadinTagName.avatar {}.apply {
                slot = CardSlots.media
                CardTexts.translations.bind(this) { name = it.lapland }
            },
            CardSlotText.NAME { show(CardSlots.title, "") }.also { node -> CardTexts.translations.bind(node) { node.textContent = it.lapland } },
            CardSlotText.NAME { show(CardSlots.subtitle, "") }.also { node -> CardTexts.translations.bind(node) { node.textContent = it.exoticNorth } },
            HtmlTagName.div().also { node -> CardTexts.translations.bind(node) { node.textContent = it.shortText } },
        )
        combined.body.append(ExampleBox.NAME { add(Grid.NAME { show(260); add(combinedCard, stretchCard, horizontalCard) }) })
        body.append(combined.root)

        val playgroundSection = SectionBlock.NAME { show() }
        CardTexts.translations.bind(playgroundSection.heading) { playgroundSection.heading.textContent = it.playgroundHeading }
        CardTexts.translations.bind(playgroundSection.hint) { playgroundSection.hint.textContent = it.playgroundHint }
        val playground = CardPlayground.NAME()
        playgroundSection.body.append(ExampleBox.NAME { add(playground) })
        body.append(playgroundSection.root)

        CardTexts.translations.bind(this) { showCopy(it) }
    }

    /** Writes the page's copy into the nodes that are not bound one by one. */
    private fun showCopy(copy: CardTexts) {
        val meta = ENTRY.meta
        setTitle(meta.titleFor(copy.i18nLang))
        setSummary(meta.summaryFor(copy.i18nLang))
    }

    companion object : CardPageDefaultReference() {
        val ENTRY: CatalogEntry =
            CatalogEntry(
                id = "card",
                group = Groups.LAYOUT,
                meta =
                    PageMeta(
                        title = bi("Card", "Card"),
                        summary =
                            bi(
                                "内容卡片：标题层级、elevated / outlined / stretch-media 变体。",
                                "Content card: title heading level plus the elevated / outlined / stretch-media " +
                                    "variants.",
                            ),
                        docsUrl = "${Catalog.DOCS_BASE}/card",
                        sourcePath = "pages/layout/CardPage.kt",
                    ),
                kitPage = { CardPage.NAME() },
            )

        /** The single-card width the docs examples use; the sheet keys on this same object. */
        private val CARD_DEMO: ClassName = ClassName("card-demo")
        /**
         * The page's own layout: a single card keeps the width the documentation examples use instead of
         * filling the box. The multi-card examples use the kit's grid block and need no rule of their own.
         */
        private val CARD_SHEET: CSSStyleSheet = cssSheet {
            CARD_DEMO { maxWidth = 20.rem }
        }
    }
}
