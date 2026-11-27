package io.github.shijianjs.ktjs.vaadin.details

import io.github.shijianjs.ktjs.vaadin.query
import kotlin.js.Promise
import kotlin.js.unsafeCast
import kotlin.js.js
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import io.github.shijianjs.ktjs.vaadin.attach
import io.github.shijianjs.ktjs.vaadin.click
import io.github.shijianjs.ktjs.vaadin.computedStyle
import io.github.shijianjs.ktjs.vaadin.detachAll
import io.github.shijianjs.ktjs.vaadin.nextRender
import io.github.shijianjs.ktjs.vaadin.nextUpdate
import io.github.shijianjs.ktjs.vaadin.on
import io.github.shijianjs.ktjs.vaadin.shadowQuery
import web.dom.document
import web.html.HTMLElement
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.dom.element.invoke

/**
 * Translated from `packages/details/test/details.test.js`.
 *
 * The keyboard cases (`sendKeys`) are covered through the public `opened` API instead, because the
 * Kotlin test DSL cannot send real key sequences. Everything else 鈥?default state, reflection,
 * visibility, `aria-hidden` of the slotted content and the click behaviour of the three summary
 * variants 鈥?is translated directly.
 */
class DetailsTest {
    private val attached = mutableListOf<HTMLElement>()

    private fun <T : HTMLElement> attach(element: T): T = io.github.shijianjs.ktjs.vaadin.attach(element).also { attached += it }

    @BeforeTest
    fun register() {
        // Markup fixtures need the element definitions; `VaadinTagName.details` registers them as a side
        // effect, but the translated tests build their fixtures from HTML like upstream does.
        registerDetails()
        registerDetailsSummary()
    }

    @AfterTest
    fun cleanup() {
        detachAll(attached)
        attached.clear()
    }

    private fun newDetails(): DetailsElement = attach(VaadinTagName.details())

    @Test
    fun isDefinedInTheCustomElementRegistry() {
        val ctor = registerDetails()
        val details = newDetails()

        assertEquals("vaadin-details", details.tagName.lowercase())
        assertEquals("vaadin-details", js("(ctor) => ctor.is")(ctor) as String)
    }

    // opened

    @Test
    fun isClosedByDefault(): Promise<Unit> {
        val details = attach(io.github.shijianjs.ktjs.vaadin.fixture("<vaadin-details><div>Content</div></vaadin-details>").unsafeCast<DetailsElement>())

        return nextRender(details).then { assertFalse(details.opened) }
    }

    @Test
    fun reflectsOpenedToTheAttribute(): Promise<Unit> {
        val details = attach(io.github.shijianjs.ktjs.vaadin.fixture("<vaadin-details><div>Content</div></vaadin-details>").unsafeCast<DetailsElement>())

        return nextRender(details)
            .then {
                details.opened = true
                nextUpdate(details)
            }
            .then { assertTrue(details.hasAttribute("opened")) }
    }

    @Test
    fun hidesTheContentWhenClosed(): Promise<Unit> {
        val details = attach(io.github.shijianjs.ktjs.vaadin.fixture("<vaadin-details><div>Content</div></vaadin-details>").unsafeCast<DetailsElement>())

        return nextRender(details).then {
            val content = assertNotNull(shadowQuery(details, "[part=\"content\"]"))
            assertEquals("none", computedStyle(content, "display"))
        }
    }

    @Test
    fun showsTheContentWhenOpened(): Promise<Unit> {
        val details = attach(io.github.shijianjs.ktjs.vaadin.fixture("<vaadin-details><div>Content</div></vaadin-details>").unsafeCast<DetailsElement>())

        return nextRender(details)
            .then {
                details.opened = true
                nextUpdate(details)
            }
            .then {
                val content = assertNotNull(shadowQuery(details, "[part=\"content\"]"))
                assertEquals("block", computedStyle(content, "display"))
            }
    }

    @Test
    fun setsAriaHiddenOnTheSlottedElement(): Promise<Unit> {
        val details = attach(io.github.shijianjs.ktjs.vaadin.fixture("<vaadin-details><div>Content</div></vaadin-details>").unsafeCast<DetailsElement>())
        val content = query(details, "div") as HTMLElement

        return nextRender(details)
            .then {
                assertEquals("true", content.getAttribute("aria-hidden"))
                details.opened = true
                nextUpdate(details)
            }
            .then { assertEquals("false", content.getAttribute("aria-hidden")) }
    }

    @Test
    fun doesNotCloseWhenTheContentIsClicked(): Promise<Unit> {
        val details = attach(io.github.shijianjs.ktjs.vaadin.fixture("<vaadin-details><div>Content</div></vaadin-details>").unsafeCast<DetailsElement>())
        val content = query(details, "div") as HTMLElement

        return nextRender(details)
            .then {
                details.opened = true
                nextUpdate(details)
            }
            .then {
                click(content)
                assertTrue(details.opened)
            }
    }

    // summary variants

    private fun summaryFixture(kind: String): DetailsElement {
        val html = when (kind) {
            "default" -> "<vaadin-details summary=\"Summary\"><div>Content</div></vaadin-details>"
            "custom" ->
                "<vaadin-details><vaadin-details-summary slot=\"summary\">Summary</vaadin-details-summary>" +
                    "<div>Content</div></vaadin-details>"
            else ->
                "<vaadin-details><vaadin-details-summary slot=\"summary\"><div>Summary</div>" +
                    "</vaadin-details-summary><div>Content</div></vaadin-details>"
        }
        return attach(io.github.shijianjs.ktjs.vaadin.fixture(html).unsafeCast<DetailsElement>())
    }

    private fun summaryOf(details: DetailsElement): HTMLElement =
        query(details, "[slot=\"summary\"]") as HTMLElement

    @Test
    fun togglesOpenedOnDefaultSummaryClick(): Promise<Unit> {
        val details = summaryFixture("default")

        return nextRender(details)
            .then {
                click(summaryOf(details))
                nextUpdate(details)
            }
            .then {
                assertTrue(details.opened)
                click(summaryOf(details))
                nextUpdate(details)
            }
            .then { assertFalse(details.opened) }
    }

    @Test
    fun togglesOpenedOnCustomSummaryClick(): Promise<Unit> {
        val details = summaryFixture("custom")

        return nextRender(details)
            .then {
                click(summaryOf(details))
                nextUpdate(details)
            }
            .then { assertTrue(details.opened) }
    }

    @Test
    fun togglesOpenedOnCustomSummaryChildClick(): Promise<Unit> {
        val details = summaryFixture("component")
        val child = js("(details) => details.querySelector('[slot=\"summary\"]').firstElementChild")(details) as HTMLElement

        return nextRender(details)
            .then {
                click(child)
                nextUpdate(details)
            }
            .then { assertTrue(details.opened) }
    }

    @Test
    fun doesNotToggleWhenDisabled(): Promise<Unit> {
        val details = summaryFixture("default")

        return nextRender(details)
            .then {
                details.disabled = true
                nextUpdate(details)
            }
            .then {
                click(summaryOf(details))
                nextUpdate(details)
            }
            .then { assertFalse(details.opened) }
    }

    // summary property

    @Test
    fun rendersTheSummaryProperty(): Promise<Unit> {
        val details = newDetails()
        details.summary = "Summary"

        return nextRender(details).then {
            val summary = summaryOf(details)
            assertNotNull(summary, "expected a rendered summary")
            assertEquals("vaadin-details-summary", summary.tagName.lowercase())
        }
    }

    // Kotlin-only coverage

    @Test
    fun createDetailsAppliesTheConfigureBlock() {
        val details = attach(VaadinTagName.details { summary = "Summary" })

        assertEquals("Summary", details.summary)
    }

    @Test
    fun createDetailsSummaryAppliesTheConfigureBlock() {
        val summary = attach(VaadinTagName.detailsSummary { opened = true })

        assertTrue(summary.opened)
    }

    @Test
    fun tagNameAndAttributeConstantsAreExposed() {
        assertEquals("vaadin-details", document.createElement(io.github.shijianjs.ktjs.vaadin.VaadinTagName.details).tagName.lowercase())
        assertEquals(
            "vaadin-details-summary",
            document.createElement(io.github.shijianjs.ktjs.vaadin.VaadinTagName.detailsSummary).tagName.lowercase(),
        )
        assertEquals("opened", VaadinTagName.details().openedAttr.name)
        assertEquals("summary", VaadinTagName.details().summaryAttr.name)
        assertEquals("disabled", VaadinTagName.details().disabledAttr.name)
        assertEquals("autofocus", VaadinTagName.details().autofocusAttr.name)
        assertEquals("opened", VaadinTagName.detailsSummary().openedAttr.name)
        assertEquals("disabled", VaadinTagName.detailsSummary().disabledAttr.name)
    }

    @Test
    fun firesOpenedChangedWhenOpenedChanges(): Promise<Unit> {
        val details = newDetails()
        var fired = 0
        on(details, "opened-changed") { fired++ }

        return nextRender(details)
            .then {
                details.opened = true
                nextUpdate(details)
            }
            .then { assertTrue(fired > 0, "expected an opened-changed event, got $fired") }
    }

    @Test
    fun openedChangedEventTypeIsExposed() {
        assertNotNull(DetailsEvents.openedChanged)
    }
}
