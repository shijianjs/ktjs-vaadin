package demo.pages.layout

import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.webcomponent.CustomElementAdapter
import io.github.shijianjs.ktjs.dom.webcomponent.attachShadowRoot
import io.github.shijianjs.ktjs.vaadin.avatar.AvatarElement
import io.github.shijianjs.ktjs.vaadin.card.CardSlots
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.themablemixin.addTheme
import io.github.shijianjs.ktjs.vaadin.avatar.AvatarVariants

/**
 * `<demo-card-media-avatar>`: the card example's media slot, filled with a large initials avatar.
 *
 * The slot name sits on the host, because that is what the card reads; the avatar itself is the shadow
 * child, so the element hides which component the slot was filled with.
 */
internal class CardMediaAvatar : CustomElementAdapter() {
    private val avatar: AvatarElement = VaadinTagName.avatar().addTheme(AvatarVariants.large)

    init {
        attachShadowRoot().append(avatar)
    }

    /** The host is the slot the card reads; an attribute may not be set before the element connects. */
    override fun connectedCallback() {
        slot = CardSlots.media
    }

    /** Sets the initials the avatar shows. */
    fun show(abbr: String) {
        avatar.abbr = abbr
    }

    companion object : CardMediaAvatarDefaultReference(name = "demo-card-media-avatar")
}

