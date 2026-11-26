package io.github.shijianjs.ktjs.vaadin.themablemixin

import io.github.shijianjs.ktjs.dom.attribute.TokenListAttribute
import io.github.shijianjs.ktjs.dom.attribute.tokenListAttribute
import io.github.shijianjs.ktjs.dom.attribute.types.TokenCodec
import io.github.shijianjs.ktjs.vaadin.theme.ThemeVariant
import io.github.shijianjs.ktjs.vaadin.theme.name
import js.reflect.unsafeCast
import web.html.HTMLElement

/**
 * Reading and editing the `theme` attribute of a themable Vaadin component.
 *
 * Upstream `ThemePropertyMixin` only *observes* the attribute: there is no public `theme` property
 * to assign, the value is propagated into the component's shadow DOM as the read-only `_theme`
 * helper. That is why the CRUD operations are declared here — on the marker interface itself — and
 * not on `HTMLElement`: a plain element has no `theme`, only the components that mix the interface
 * in do (buttons, layouts, cards, fields, overlays…).
 *
 * There is one storage, [themeAttr], built on the kit's `TokenListAttribute` with a
 * [ThemeVariantTokenCodec]; [addTheme] / [removeTheme] / [setTheme] / [hasTheme] are shorthand over
 * it. Every vocabulary is a [ThemeVariant]: a component's `XxxVariants` constant where Vaadin
 * documents one, `ThemeVariant("some-token")` for anything else (a hand written or third-party
 * token). Nothing here takes or returns a bare `String` — that would put the token vocabulary back
 * into the type-unsafe world the typed wrappers exist to leave.
 */
private const val THEME = "theme"

/** Every implementor is a Vaadin element: upstream applies the mixin to element classes only. */
private val ThemePropertyMixin.host: HTMLElement get() = this.unsafeCast<HTMLElement>()

/**
 * A variant *is* its token (`ThemeVariant` is an opaque string at runtime), so decoding accepts every
 * token and encoding just spells the variant: the typed view covers the whole attribute, custom and
 * third-party tokens included.
 */
private object ThemeVariantTokenCodec : TokenCodec<ThemeVariant> {

    override fun encode(value: ThemeVariant): String = value.name

    override fun decode(token: String): ThemeVariant = ThemeVariant(token)
}

/**
 * The `theme` attribute as a typed [TokenListAttribute], and the single place the attribute is
 * read or written.
 *
 * `values` hands back [ThemeVariant]s, `tokens` the raw strings — one attribute, two views, so
 * `hasTheme`, `addTheme`, `removeTheme` and `setTheme` below are all shorthand over this object. It
 * is declared on the mixin, not on `HTMLElement`, because only implementations render the attribute.
 */
val ThemePropertyMixin.themeAttr: TokenListAttribute<ThemeVariant>
    get() = host.tokenListAttribute(THEME, ThemeVariantTokenCodec)

/** Whether [variant] is part of the current theme. */
fun ThemePropertyMixin.hasTheme(variant: ThemeVariant): Boolean = themeAttr.contains(variant)

/**
 * Replaces the whole theme with [variants]; calling it without variants removes the attribute.
 *
 * Typed assignment replaces *the whole* list, so a custom token that is not among the values handed
 * over is dropped — use [addTheme] to keep the tokens already set.
 */
fun <T : ThemePropertyMixin> T.setTheme(vararg variants: ThemeVariant): T {
    themeAttr.value = variants.toList()
    return this
}

/** Adds the missing of [variants] and keeps the existing ones; applying it twice changes nothing. */
fun <T : ThemePropertyMixin> T.addTheme(vararg variants: ThemeVariant): T {
    themeAttr.add(*variants)
    return this
}

/** Removes [variants]; tokens that are not set are ignored. */
fun <T : ThemePropertyMixin> T.removeTheme(vararg variants: ThemeVariant): T {
    themeAttr.remove(*variants)
    return this
}
