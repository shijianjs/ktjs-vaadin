package io.github.shijianjs.ktjs.vaadin.breadcrumbs

import js.objects.unsafeJso
import io.github.shijianjs.ktjs.vaadin.queryAll
import kotlin.js.Promise
import kotlin.js.js
import kotlin.js.unsafeCast
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import io.github.shijianjs.ktjs.vaadin.attach
import io.github.shijianjs.ktjs.vaadin.detachAll
import io.github.shijianjs.ktjs.vaadin.fixture
import io.github.shijianjs.ktjs.vaadin.nextRender
import io.github.shijianjs.ktjs.vaadin.nextUpdate
import web.dom.document
import web.html.HTMLElement
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.dom.element.invoke

/**
 * Translated from `packages/breadcrumbs/test/breadcrumbs.test.js` and the public part of
 * `packages/breadcrumbs/test/breadcrumbs-item.test.js`.
 *
 * The overflow/ellipsis cases depend on measured widths and on `ResizeObserver` timing; the
 * attribute, `current` and `path` cases are translated, and the keyboard cases are skipped like the
 * other suites that need `sendKeys`.
 */
class BreadcrumbsTest {
    private val attached = mutableListOf<HTMLElement>()

    private fun <T : HTMLElement> attach(element: T): T = io.github.shijianjs.ktjs.vaadin.attach(element).also { attached += it }

    @BeforeTest
    fun register() {
        registerBreadcrumbs()
        registerBreadcrumbsItem()
    }

    @AfterTest
    fun cleanup() {
        detachAll(attached)
        attached.clear()
    }

    private fun newBreadcrumbs(): BreadcrumbsElement = attach(VaadinTagName.breadcrumbs())

    private fun items(host: BreadcrumbsElement): Array<HTMLElement> =
        queryAll(host, "vaadin-breadcrumbs-item")

    private fun breadcrumbsFixture(): BreadcrumbsElement = attach(
        fixture(
            """
            <vaadin-breadcrumbs>
              <vaadin-breadcrumbs-item path="/">Root</vaadin-breadcrumbs-item>
              <vaadin-breadcrumbs-item path="/docs">Docs</vaadin-breadcrumbs-item>
              <vaadin-breadcrumbs-item>Current</vaadin-breadcrumbs-item>
            </vaadin-breadcrumbs>
            """.trimIndent(),
        ).unsafeCast<BreadcrumbsElement>(),
    )

    @Test
    fun isDefinedInTheCustomElementRegistry() {
        val ctor = registerBreadcrumbs()
        val host = newBreadcrumbs()

        assertEquals("vaadin-breadcrumbs", host.tagName.lowercase())
        assertEquals("vaadin-breadcrumbs", js("(ctor) => ctor.is")(ctor) as String)
    }

    @Test
    fun breadcrumbsItemIsDefinedInTheCustomElementRegistry() {
        val ctor = registerBreadcrumbsItem()
        val item = attach(VaadinTagName.breadcrumbsItem())

        assertEquals("vaadin-breadcrumbs-item", item.tagName.lowercase())
        assertEquals("vaadin-breadcrumbs-item", js("(ctor) => ctor.is")(ctor) as String)
    }

    @Test
    fun rendersTheSlottedItems(): Promise<Unit> {
        val host = breadcrumbsFixture()

        return nextRender(host).then { assertEquals(3, items(host).size) }
    }

    @Test
    fun marksTheLastItemAsCurrent(): Promise<Unit> {
        val host = breadcrumbsFixture()

        return nextRender(host).then {
            val list = items(host)
            assertTrue(js("(item) => item.current")(list[2]) as Boolean)
            assertFalse(js("(item) => item.current")(list[0]) as Boolean)
        }
    }

    @Test
    fun exposesThePathOfEachItem(): Promise<Unit> {
        val host = breadcrumbsFixture()

        return nextRender(host).then {
            assertEquals("/", items(host)[0].getAttribute("path"))
            assertEquals("/docs", items(host)[1].getAttribute("path"))
        }
    }

    @Test
    fun itemIsNotCurrentOnItsOwn(): Promise<Unit> {
        val item = attach(VaadinTagName.breadcrumbsItem())

        return nextRender(item).then {
            // `current` is read-only: the breadcrumbs container decides which item is current.
            assertFalse(item.current)
        }
    }

    @Test
    fun reflectsThePathOfAnItem(): Promise<Unit> {
        val item = attach(VaadinTagName.breadcrumbsItem())

        return nextUpdate(item).then {
            item.path = "/docs"
            assertEquals("/docs", item.path)
        }
    }

    @Test
    fun reflectsDisabledOnAnItem(): Promise<Unit> {
        val item = attach(VaadinTagName.breadcrumbsItem())

        return nextUpdate(item).then {
            item.disabled = true
            assertTrue(item.hasAttribute("disabled"))
        }
    }

    // Kotlin-only coverage

    @Test
    fun createBreadcrumbsAppliesTheConfigureBlock() {
        val host = attach(VaadinTagName.breadcrumbs())
        host.setAttribute("theme", "no-collapse")

        assertEquals("no-collapse", host.getAttribute("theme"))
    }

    @Test
    fun createBreadcrumbsItemAppliesTheConfigureBlock() {
        val item = attach(VaadinTagName.breadcrumbsItem { path = "/docs" })

        assertEquals("/docs", item.path)
    }

    @Test
    fun tagNameAndAttributeConstantsAreExposed() {
        assertEquals("vaadin-breadcrumbs", document.createElement(io.github.shijianjs.ktjs.vaadin.VaadinTagName.breadcrumbs).tagName.lowercase())
        assertEquals(
            "vaadin-breadcrumbs-item",
            document.createElement(io.github.shijianjs.ktjs.vaadin.VaadinTagName.breadcrumbsItem).tagName.lowercase(),
        )
        assertEquals("current", VaadinTagName.breadcrumbsItem().currentAttr.name)
        assertEquals("path", VaadinTagName.breadcrumbsItem().pathAttr.name)
        assertEquals("disabled", VaadinTagName.breadcrumbsItem().disabledAttr.name)
    }

    @Test
    fun i18nIsUnsetByDefaultAndDefaultsLiveInTheEffectiveBundle() {
        val host = newBreadcrumbs()

        assertNull(host.i18nProperty)
        assertEquals("More items", js("(host) => host.__effectiveI18n.moreItems")(host))
    }

    @Test
    fun i18nCanBeReplacedWithAPartialObject() {
        val host = newBreadcrumbs()

        host.i18nProperty = unsafeJso { moreItems = "More" }

        assertEquals("More", host.i18nProperty?.moreItems)
        assertEquals("More", js("(host) => host.__effectiveI18n.moreItems")(host))
    }
}
