package io.github.shijianjs.ktjs.vaadin.theme

import web.html.HTMLElement

/**
 * The page-level Lumo colour scheme: the `theme` attribute on the document element.
 *
 * Lumo 25's `color-scheme.css` has exactly three states, and `color-scheme` is what its `light-dark()`
 * tokens read: no attribute is `color-scheme: light`, `dark` flips the whole token set, and
 * `light-dark` lets the browser's `prefers-color-scheme` decide. Everything below the document
 * element — every component, every shadow root — only inherits those custom properties, so the
 * switch is one attribute on `<html>`, not a `[theme]` selector per wrapper.
 *
 * The attribute is the same one a component's `ThemeVariant`s go into, but a page carries one of
 * these three rather than a combination: hence an enum, and one typed property to read and write it.
 *
 * ```kotlin
 * document.documentElement.pageTheme = PageTheme.DARK
 * if (document.documentElement.pageTheme == PageTheme.SYSTEM) …
 * ```
 */
enum class PageTheme(val token: String?) {
    /** No `theme` attribute: Lumo's light palette. */
    LIGHT(null),

    /** `theme="dark"`: the dark token set. */
    DARK("dark"),

    /** `theme="light-dark"`: `color-scheme: light dark`, i.e. follow the browser. */
    SYSTEM("light-dark"),
}

/**
 * The page's [PageTheme], read from and written to the `theme` attribute.
 *
 * The attribute name and its tokens are strings to the DOM, which has no typed attribute API; they
 * are spelled once here, and callers only see the enum. A `theme` attribute that lists several
 * tokens (the attribute allows it) reads back as [PageTheme.LIGHT], because a *page* theme is one
 * colour scheme — variant lists belong to components (`addTheme`).
 */
var HTMLElement.pageTheme: PageTheme
    get() = PageTheme.entries.firstOrNull { it.token == getAttribute(THEME_ATTRIBUTE) } ?: PageTheme.LIGHT
    set(value) {
        val token = value.token
        if (token == null) {
            removeAttribute(THEME_ATTRIBUTE)
        } else {
            setAttribute(THEME_ATTRIBUTE, token)
        }
    }

/** `theme` — the attribute name CSSOM does not type, so it is spelled exactly here. */
private const val THEME_ATTRIBUTE = "theme"
