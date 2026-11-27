package io.github.shijianjs.ktjs.vaadin.markdown

import io.github.shijianjs.ktjs.vaadin.queryAll
import io.github.shijianjs.ktjs.vaadin.query
import kotlin.js.Promise
import kotlin.js.js
import kotlin.js.unsafeCast
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import io.github.shijianjs.ktjs.vaadin.attach
import io.github.shijianjs.ktjs.vaadin.computedStyle
import io.github.shijianjs.ktjs.vaadin.detachAll
import io.github.shijianjs.ktjs.vaadin.nextUpdate
import web.dom.document
import web.html.HTMLElement
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.dom.element.invoke

/**
 * Translated from `packages/markdown/test/markdown.test.js`, `rendering.test.js` and
 * `dom-sync.test.js`.
 *
 * The upstream suites cover the same surface through the rendered light DOM, which is what the
 * assertions below read: the element renders Markdown into its own children.
 */
class MarkdownTest {
    private val attached = mutableListOf<HTMLElement>()

    private fun <T : HTMLElement> attach(element: T): T = io.github.shijianjs.ktjs.vaadin.attach(element).also { attached += it }

    @BeforeTest
    fun register() {
        registerMarkdown()
    }

    @AfterTest
    fun cleanup() {
        detachAll(attached)
        attached.clear()
    }

    private fun newMarkdown(): MarkdownElement = attach(VaadinTagName.markdown())

    private fun innerHtml(element: HTMLElement): String = js("(element) => element.innerHTML.trim()")(element) as String

    @Test
    fun isDefined() {
        val element = newMarkdown()

        assertEquals("vaadin-markdown", element.localName)
        assertEquals(true, js("(name) => !!window.customElements.get(name)")("vaadin-markdown") as Boolean)
    }

    @Test
    fun isHiddenWithTheHiddenAttribute(): Promise<Unit> {
        val element = newMarkdown()

        return nextUpdate(element).then {
            js("(element) => { element.hidden = true; }")(element)
            assertEquals("none", computedStyle(element, "display"))
        }
    }

    @Test
    fun hasEmptyContentByDefault(): Promise<Unit> {
        val element = newMarkdown()

        return nextUpdate(element).then { assertEquals("", innerHtml(element)) }
    }

    @Test
    fun rendersMarkdownFromTheContentProperty(): Promise<Unit> {
        val element = newMarkdown()

        return nextUpdate(element)
            .then {
                element.content = "# Heading"
                nextUpdate(element)
            }
            .then {
                val heading = query(element, "h1")
                assertNotNull(heading)
                assertEquals("Heading", js("(element) => element.textContent")(heading) as String)
            }
    }

    @Test
    fun updatesTheRenderedMarkdown(): Promise<Unit> {
        val element = newMarkdown()

        return nextUpdate(element)
            .then {
                element.content = "# First heading"
                nextUpdate(element)
            }
            .then {
                element.content = "# Updated heading"
                nextUpdate(element)
            }
            .then {
                val heading = query(element, "h1")
                assertEquals("Updated heading", js("(element) => element.textContent")(heading) as String)
            }
    }

    @Test
    fun clearsTheContentWhenSetToUndefined(): Promise<Unit> {
        val element = newMarkdown()

        return nextUpdate(element)
            .then {
                element.content = "# Heading"
                nextUpdate(element)
            }
            .then {
                js("(element) => { element.content = undefined; }")(element)
                nextUpdate(element)
            }
            .then { assertEquals("", innerHtml(element)) }
    }

    @Test
    fun clearsTheContentWhenSetToNull(): Promise<Unit> {
        val element = newMarkdown()

        return nextUpdate(element)
            .then {
                element.content = "# Heading"
                nextUpdate(element)
            }
            .then {
                js("(element) => { element.content = null; }")(element)
                nextUpdate(element)
            }
            .then { assertEquals("", innerHtml(element)) }
    }

    @Test
    fun clearsTheContentWhenSetToAnEmptyString(): Promise<Unit> {
        val element = newMarkdown()

        return nextUpdate(element)
            .then {
                element.content = "# Heading"
                nextUpdate(element)
            }
            .then {
                element.content = ""
                nextUpdate(element)
            }
            .then { assertEquals("", innerHtml(element)) }
    }

    @Test
    fun rendersListsAndEmphasis(): Promise<Unit> {
        val element = newMarkdown()

        return nextUpdate(element)
            .then {
                element.content = "- one\n- two\n\n**bold**"
                nextUpdate(element)
            }
            .then {
                assertEquals(2, queryAll(element, "li").size)
                assertNotNull(query(element, "strong"))
            }
    }

    @Test
    fun keepsSingleLineBreaksCollapsedByDefault(): Promise<Unit> {
        val element = newMarkdown()

        return nextUpdate(element)
            .then {
                element.content = "first\nsecond"
                nextUpdate(element)
            }
            .then {
                // Without `lineBreaks` a single newline stays a space inside one paragraph.
                assertEquals(1, queryAll(element, "p").size)
                assertNull(query(element, "br"))
            }
    }

    @Test
    fun rendersLineBreaksWhenEnabled(): Promise<Unit> {
        val element = newMarkdown()

        return nextUpdate(element)
            .then {
                element.lineBreaks = true
                element.content = "first\nsecond"
                nextUpdate(element)
            }
            .then { assertNotNull(query(element, "br")) }
    }

    // Kotlin-only coverage

    @Test
    fun createMarkdownAppliesTheConfigureBlock() {
        val element = attach(VaadinTagName.markdown { content = "**bold**" })

        assertEquals("**bold**", element.content)
    }

    @Test
    fun tagNameAndAttributeConstantsAreExposed() {
        assertEquals("vaadin-markdown", document.createElement(io.github.shijianjs.ktjs.vaadin.VaadinTagName.markdown).tagName.lowercase())
        assertEquals("content", VaadinTagName.markdown().contentAttr.name)
        assertEquals("line-breaks", VaadinTagName.markdown().lineBreaksAttr.name)
    }

    @Test
    fun contentIsNotReflectedToTheAttribute(): Promise<Unit> {
        val element = newMarkdown()

        return nextUpdate(element)
            .then {
                element.content = "# Heading"
                nextUpdate(element)
            }
            .then { assertNull(element.getAttribute("content")) }
    }
}
