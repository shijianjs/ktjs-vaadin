package demo.pages.display

import io.github.shijianjs.ktjs.dom.i18n.Langs
import io.github.shijianjs.ktjs.dom.i18n.Translations
import io.github.shijianjs.ktjs.demo.page.DemoPage
import io.github.shijianjs.ktjs.demo.page.ExampleBox
import io.github.shijianjs.ktjs.demo.page.Row
import io.github.shijianjs.ktjs.demo.page.SectionBlock
import io.github.shijianjs.ktjs.demo.marker.dataTestAttr
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.vaadin.avatar.AvatarElement
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.themablemixin.addTheme
import demo.CatalogEntry
import demo.Catalog
import demo.Groups
import demo.bi
import demo.ui.Images
import demo.ui.PageFrame
import demo.ui.PageMeta
import io.github.shijianjs.ktjs.vaadin.avatar.AvatarVariants

internal class AvatarPage : DemoPage() {

    private val frame = PageFrame(ENTRY)

    /** The colour row, kept so a language switch rewrites the names the tooltips read. */
    private val colourAvatars: List<AvatarElement> =
        (0..6).map { index ->
            VaadinTagName.avatar {
                name = avatarTexts.current.user(index)
                abbr = "U$index"
                colorIndex = index.toDouble()
            }
        }

    init {
        frame.mount(this)

        // --- Basic usage (avatar/avatar-basic.ts) ---------------------------------------------------
        val basic = SectionBlock.NAME { show() }
        avatarTexts.bind(basic.heading) { textContent = it.basicHeading }
        avatarTexts.bind(basic.hint) { textContent = it.basicHint }
        val anonymous = VaadinTagName.avatar()
        anonymous.dataTestAttr.value = "avatar-anonymous"
        basic.body.append(
            ExampleBox.NAME { add(Row.NAME { add(anonymous, VaadinTagName.avatar { name = "Ada Lovelace" }, VaadinTagName.avatar {
                        name = "Grace Hopper"
                        img = Images.portrait(3)
                    }) }) },
        )
        body.append(basic.root)

        // --- Name and abbreviation (avatar/avatar-name.ts, avatar/avatar-abbreviation.ts) -----------
        val naming = SectionBlock.NAME { show() }
        avatarTexts.bind(naming.heading) { textContent = it.namingHeading }
        avatarTexts.bind(naming.hint) { textContent = it.namingHint }
        naming.body.append(
            ExampleBox.NAME {
                show()
                avatarTexts.bind(caption) { textContent = it.namingCaption }
                add(
                    Row.NAME {
                        add(
                            VaadinTagName.avatar {
                                name = "Augusta Ada King"
                                withTooltip = true
                            },
                            VaadinTagName.avatar {
                                name = "Augusta Ada King"
                                abbr = "AK"
                                withTooltip = true
                            },
                        )
                    },
                )
            },
        )
        body.append(naming.root)

        // --- Image (avatar/avatar-image.ts) ---------------------------------------------------------
        val image = SectionBlock.NAME { show() }
        avatarTexts.bind(image.heading) { textContent = it.imageHeading }
        avatarTexts.bind(image.hint) { textContent = it.imageHint }
        image.body.append(
            ExampleBox.NAME { add(Row.NAME { add(VaadinTagName.avatar {
                        name = "Ada Lovelace"
                        img = Images.portrait(1)
                    }, VaadinTagName.avatar {
                        name = "Company Inc."
                        img = Images.companyLogo
                    }) }) },
        )
        body.append(image.root)

        // --- Sizes (avatar/avatar-sizes.ts) ---------------------------------------------------------
        val sizes = SectionBlock.NAME { show() }
        avatarTexts.bind(sizes.heading) { textContent = it.sizesHeading }
        avatarTexts.bind(sizes.hint) { textContent = it.sizesHint }
        sizes.body.append(
            ExampleBox.NAME { add(Row.NAME { add(VaadinTagName.avatar { name = "Ada Lovelace" }.addTheme(AvatarVariants.xlarge), VaadinTagName.avatar { name = "Ada Lovelace" }.addTheme(AvatarVariants.large), VaadinTagName.avatar { name = "Ada Lovelace" }, VaadinTagName.avatar { name = "Ada Lovelace" }.addTheme(AvatarVariants.small), VaadinTagName.avatar { name = "Ada Lovelace" }.addTheme(AvatarVariants.xsmall)) }) },
        )
        body.append(sizes.root)

        // --- Background colour (wrapper extra, see avatar-group-bg-color.ts) ------------------------
        val colours = SectionBlock.NAME { show() }
        avatarTexts.bind(colours.heading) { textContent = it.coloursHeading }
        avatarTexts.bind(colours.hint) { textContent = it.coloursHint }
        colours.body.append(ExampleBox.NAME { add(Row.NAME { add(*colourAvatars.toTypedArray()) }) })
        body.append(colours.root)

        avatarTexts.bind(this) { showCopy(it) }
    }

    /** Writes the page's copy into the nodes that are not bound one by one. */
    private fun showCopy(copy: AvatarTexts) {
        val meta = ENTRY.meta
        setTitle(meta.titleFor(copy.i18nLang))
        setSummary(meta.summaryFor(copy.i18nLang))

        colourAvatars.forEachIndexed { index, avatar -> avatar.name = copy.user(index) }
    }

    companion object : AvatarPageDefaultReference() {
        val ENTRY: CatalogEntry =
            CatalogEntry(
                id = "avatar",
                group = Groups.DISPLAY,
                meta =
                    PageMeta(
                        title = bi("Avatar", "Avatar"),
                        summary = bi("用户头像：缩写、图片、颜色索引与悬停提示。", "User avatars: initials, images, colour index and hover tooltip."),
                        docsUrl = "${Catalog.DOCS_BASE}/avatar",
                        sourcePath = "pages/display/AvatarPage.kt",
                    ),
                kitPage = { AvatarPage.NAME() },
            )

        private val english: AvatarTexts = AvatarTexts(
            i18nLang = Langs.EN,
            basicHeading = "Basic usage",
            basicHint = "Shows the image when img is set, otherwise the abbreviation; name is the accessible name and " +
                "the tooltip text. The official example loads a person with getPeople(); the demo uses fixed local " +
                "people with the same portraits as the docs.",
            namingHeading = "Name and abbreviation",
            namingHint = "With only name the abbreviation is derived from it; abbr overrides it explicitly. " +
                "withTooltip shows name on hover or focus (i18n.anonymous when there is no name).",
            namingCaption = "Derived initials / explicit abbreviation",
            imageHeading = "Image",
            imageHint = "img accepts any image source; the official example shows a person photo and a company logo, " +
                "and the demo uses the same pictures copied from the official documentation.",
            sizesHeading = "Sizes",
            sizesHint = "The theme offers xlarge / large / small / xsmall; without a theme the default size is used.",
            coloursHeading = "Colour index",
            coloursHint = "colorIndex selects one of the seven Lumo user colours; the avatar group examples use the " +
                "same property.",
            user = { index -> "User $index" },
        )
        private val chinese: AvatarTexts = AvatarTexts(
            i18nLang = Langs.ZH_HANS,
            basicHeading = "基本用法",
            basicHint = "有 img 时显示图片，否则显示缩写；name 用作无障碍名称与提示文本。官方示例从后端的 " +
                "getPeople() 取人像，演示站使用固定的本地人物，照片与文档示例相同。",
            namingHeading = "姓名与缩写",
            namingHint = "只给 name 时缩写由姓名推导；abbr 显式覆盖。withTooltip 打开后，悬停或聚焦会显示 name " +
                "（没有名字时用 i18n.anonymous）。",
            namingCaption = "姓名推导缩写 / 显式缩写",
            imageHeading = "图片",
            imageHint = "img 可以是任意图片地址；官方示例展示人物照片与公司标志，demo 直接使用从官方文档复制来的同一组图片。",
            sizesHeading = "尺寸",
            sizesHint = "theme 提供 xlarge / large / small / xsmall 四个尺寸，未设置时使用默认尺寸。",
            coloursHeading = "颜色索引",
            coloursHint = "colorIndex 选择 Lumo 的用户色板，共 7 个颜色；avatar-group 的例子用同样的属性。",
            user = { index -> "用户 $index" },
        )
        private val avatarTexts: Translations<AvatarTexts> = Translations(
            english,
            chinese,
        )
    }
}
