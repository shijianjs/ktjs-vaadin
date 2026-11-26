package demo

import io.github.shijianjs.ktjs.vaadin.theme.PageTheme
import io.github.shijianjs.ktjs.vaadin.theme.pageTheme
import web.dom.document
import web.storage.localStorage

/**
 * The demo's Lumo colour scheme, remembered between visits.
 *
 * Lumo 25 keys its dark token set off `[theme~='dark']` and its follow-the-browser mode off
 * `[theme~='light-dark']` (`color-scheme.css`), which is exactly what [PageTheme] names; writing it is
 * `documentElement.pageTheme`. This object adds only the persistence: `index.html` re-applies the
 * stored value before the first paint, so a stored dark preference does not flash the light theme.
 */
object Theme {
    private const val STORAGE_KEY = "ktjs-vaadin-theme"

    /** The page theme the document element currently carries. */
    val mode: PageTheme
        get() = document.documentElement.pageTheme

    /** Whether the dark token set is active; `light-dark` (follow the browser) is not "dark". */
    val isDark: Boolean
        get() = mode == PageTheme.DARK

    /** Re-applies the theme stored by a previous visit. Called once by `main`. */
    fun applyStored() {
        val stored = runCatching { localStorage.getItem(STORAGE_KEY) }.getOrNull() ?: return
        PageTheme.entries.firstOrNull { it.name.lowercase() == stored }?.let(::apply)
    }

    /** Applies [mode] to the document and remembers the choice. */
    fun apply(mode: PageTheme) {
        document.documentElement.pageTheme = mode
        runCatching { localStorage.setItem(STORAGE_KEY, mode.name.lowercase()) }
    }

    /** Flips between light and dark and returns the new state. */
    fun toggle(): Boolean {
        apply(if (isDark) PageTheme.LIGHT else PageTheme.DARK)
        return isDark
    }
}
