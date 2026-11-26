package io.github.shijianjs.ktjs.vaadin.theme

import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import web.dom.document

/**
 * Covers [PageTheme] and [pageTheme]: the three states Lumo's `color-scheme.css` keys off
 * (`[theme~='dark']`, `[theme~='light-dark']`, and no attribute at all), plus what a read returns.
 *
 * The document element is shared by every test in this suite, so each test restores the plain light
 * state afterwards.
 */
class PageThemeTest {
    private val root = document.documentElement

    @AfterTest
    fun clearTheme() {
        root.removeAttribute("theme")
    }

    @Test
    fun lightRemovesTheAttribute() {
        root.setAttribute("theme", "dark")

        root.pageTheme = PageTheme.LIGHT

        assertEquals(null, root.getAttribute("theme"))
        assertEquals(PageTheme.LIGHT, root.pageTheme)
    }

    @Test
    fun darkWritesTheDarkToken() {
        root.pageTheme = PageTheme.DARK

        assertEquals("dark", root.getAttribute("theme"))
        assertEquals(PageTheme.DARK, root.pageTheme)
    }

    @Test
    fun systemWritesLightDark() {
        root.pageTheme = PageTheme.SYSTEM

        assertEquals("light-dark", root.getAttribute("theme"))
        assertEquals(PageTheme.SYSTEM, root.pageTheme)
    }

    @Test
    fun anAttributeWithSeveralTokensReadsAsLight() {
        // The attribute allows a list; a *page* theme is one colour scheme, so anything else reads as
        // the default rather than guessing which token won.
        root.setAttribute("theme", "dark compact")

        assertEquals(PageTheme.LIGHT, root.pageTheme)
    }

    @Test
    fun tokensAreTheOnesColorSchemeCssMatches() {
        assertEquals(null, PageTheme.LIGHT.token)
        assertEquals("dark", PageTheme.DARK.token)
        assertEquals("light-dark", PageTheme.SYSTEM.token)
    }
}
