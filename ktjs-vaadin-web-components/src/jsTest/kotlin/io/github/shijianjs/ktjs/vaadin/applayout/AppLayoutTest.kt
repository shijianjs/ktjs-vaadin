package io.github.shijianjs.ktjs.vaadin.applayout

import io.github.shijianjs.ktjs.vaadin.query
import io.github.shijianjs.ktjs.vaadin.shadowQuery
import kotlin.js.Promise
import kotlin.js.js
import kotlin.js.unsafeCast
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import io.github.shijianjs.ktjs.vaadin.attach
import io.github.shijianjs.ktjs.vaadin.computedStyle
import io.github.shijianjs.ktjs.vaadin.detachAll
import io.github.shijianjs.ktjs.vaadin.fixture
import io.github.shijianjs.ktjs.vaadin.nextRender
import io.github.shijianjs.ktjs.vaadin.nextUpdate
import io.github.shijianjs.ktjs.vaadin.on
import web.dom.document
import web.html.HTMLElement
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.dom.element.invoke

/**
 * Translated from `packages/app-layout/test/app-layout.test.js` and the public part of
 * `packages/app-layout/test/drawer-toggle.test.js`.
 *
 * The animation and focus-management cases of the overlay drawer are skipped: they depend on
 * `sendKeys` and on transition events. The section, drawer state and attribute cases are translated.
 */
class AppLayoutTest {
    private val attached = mutableListOf<HTMLElement>()

    private fun <T : HTMLElement> attach(element: T): T = io.github.shijianjs.ktjs.vaadin.attach(element).also { attached += it }

    @BeforeTest
    fun register() {
        registerAppLayout()
        registerDrawerToggle()
    }

    @AfterTest
    fun cleanup() {
        detachAll(attached)
        attached.clear()
    }

    private fun newAppLayout(): AppLayoutElement = attach(VaadinTagName.appLayout())

    private fun drawer(host: AppLayoutElement): HTMLElement =
        assertNotNull(shadowQuery(host, "[part=drawer]"))

    private fun toggle(host: AppLayoutElement): HTMLElement =
        assertNotNull(query(host, "[slot=drawer-toggle]"))

    private fun layoutFixture(): AppLayoutElement = attach(
        fixture(
            """
            <vaadin-app-layout>
              <vaadin-drawer-toggle slot="drawer-toggle"></vaadin-drawer-toggle>
              <h1 slot="navbar">Title</h1>
              <nav slot="drawer">Menu</nav>
              <main>Content</main>
            </vaadin-app-layout>
            """.trimIndent(),
        ).unsafeCast<AppLayoutElement>(),
    )

    @Test
    fun isDefinedInTheCustomElementRegistry() {
        val ctor = registerAppLayout()
        val host = newAppLayout()

        assertEquals("vaadin-app-layout", host.tagName.lowercase())
        assertEquals("vaadin-app-layout", js("(ctor) => ctor.is")(ctor) as String)
    }

    @Test
    fun drawerToggleIsDefinedInTheCustomElementRegistry() {
        val ctor = registerDrawerToggle()
        val element = attach(VaadinTagName.drawerToggle())

        assertEquals("vaadin-drawer-toggle", element.tagName.lowercase())
        assertEquals("vaadin-drawer-toggle", js("(ctor) => ctor.is")(ctor) as String)
    }

    // primary section

    @Test
    fun usesNavbarAsTheDefaultPrimarySection(): Promise<Unit> {
        val host = newAppLayout()

        return nextRender(host).then { assertEquals("navbar", host.primarySection.unsafeCast<String>()) }
    }

    @Test
    fun reflectsThePrimarySection(): Promise<Unit> {
        val host = newAppLayout()

        return nextUpdate(host)
            .then {
                host.primarySection = AppLayoutPrimarySections.drawer
                nextUpdate(host)
            }
            .then { assertEquals("drawer", host.getAttribute("primary-section")) }
    }

    @Test
    fun firesPrimarySectionChanged(): Promise<Unit> {
        val host = newAppLayout()
        var fired = 0
        on(host, "primary-section-changed") { fired++ }

        return nextRender(host)
            .then {
                host.primarySection = AppLayoutPrimarySections.drawer
                nextUpdate(host)
            }
            .then { assertTrue(fired > 0, "expected a primary-section-changed event, got $fired") }
    }

    @Test
    fun fallsBackToNavbarForAnInvalidSection(): Promise<Unit> {
        val host = newAppLayout()

        return nextUpdate(host)
            .then {
                host.primarySection = AppLayoutPrimarySection("invalid")
                nextUpdate(host)
            }
            .then { assertEquals("navbar", host.primarySection.unsafeCast<String>()) }
    }

    // drawer

    @Test
    fun drawerIsOpenedByDefaultWithoutOverlay(): Promise<Unit> {
        val host = layoutFixture()

        return nextRender(host).then {
            // Without overlay the drawer is part of the layout and stays visible.
            assertTrue(host.drawerOpened)
            assertFalse(host.overlay)
        }
    }

    @Test
    fun togglesTheDrawerOnToggleClick(): Promise<Unit> {
        val host = layoutFixture()

        return nextRender(host)
            .then {
                js("(button) => button.click()")(toggle(host))
                nextUpdate(host)
            }
            .then {
                assertFalse(host.drawerOpened)
                js("(button) => button.click()")(toggle(host))
                nextUpdate(host)
            }
            .then { assertTrue(host.drawerOpened) }
    }

    @Test
    fun reflectsDrawerOpenedToTheAttribute(): Promise<Unit> {
        val host = layoutFixture()

        return nextUpdate(host)
            .then {
                host.drawerOpened = true
                nextUpdate(host)
            }
            .then { assertTrue(host.hasAttribute("drawer-opened")) }
    }

    @Test
    fun firesDrawerOpenedChanged(): Promise<Unit> {
        val host = layoutFixture()
        var fired = 0
        on(host, "drawer-opened-changed") { fired++ }

        return nextRender(host)
            .then {
                // The drawer starts opened, so closing it is what changes the property.
                host.drawerOpened = false
                nextUpdate(host)
            }
            .then { assertTrue(fired > 0, "expected a drawer-opened-changed event, got $fired") }
    }

    @Test
    fun setsAriaExpandedOnTheToggle(): Promise<Unit> {
        val host = layoutFixture()

        return nextRender(host)
            .then {
                host.drawerOpened = true
                nextUpdate(host)
            }
            .then { assertEquals("true", toggle(host).getAttribute("aria-expanded")) }
    }

    @Test
    fun hidesTheDrawerVisibilityWhenClosed(): Promise<Unit> {
        val host = layoutFixture()

        return nextRender(host)
            .then {
                host.drawerOpened = true
                nextUpdate(host)
            }
            .then {
                assertEquals("visible", computedStyle(drawer(host), "visibility"))
                host.drawerOpened = false
                nextUpdate(host)
            }
            .then { assertEquals("hidden", computedStyle(drawer(host), "visibility")) }
    }

    // Kotlin-only coverage

    @Test
    fun createAppLayoutAppliesTheConfigureBlock() {
        val host = attach(VaadinTagName.appLayout { primarySection = AppLayoutPrimarySections.drawer })

        assertEquals("drawer", host.primarySection.unsafeCast<String>())
    }

    @Test
    fun createDrawerToggleAppliesTheConfigureBlock() {
        val element = attach(VaadinTagName.drawerToggle { ariaLabelProperty = "Open menu" })

        assertEquals("Open menu", element.getAttribute("aria-label"))
    }

    @Test
    fun tagNameAndAttributeConstantsAreExposed() {
        assertEquals("vaadin-app-layout", document.createElement(io.github.shijianjs.ktjs.vaadin.VaadinTagName.appLayout).tagName.lowercase())
        assertEquals(
            "vaadin-drawer-toggle",
            document.createElement(io.github.shijianjs.ktjs.vaadin.VaadinTagName.drawerToggle).tagName.lowercase(),
        )
        assertEquals("drawer-opened", VaadinTagName.appLayout().drawerOpenedAttr.name)
        assertEquals("primary-section", VaadinTagName.appLayout().primarySectionAttr.name)
        assertEquals("close-drawer-on", VaadinTagName.appLayout().closeDrawerOnAttr.name)
        assertEquals("overlay", VaadinTagName.appLayout().overlayAttr.name)
        assertEquals("aria-label", VaadinTagName.drawerToggle().ariaLabelAttr.name)
    }

    @Test
    fun eventTypesAreExposed() {
        assertNotNull(AppLayoutEvents.drawerOpenedChanged)
    }

    @Test
    fun staticCloseOverlayDrawerEventIsExposed() {
        // The static helper only dispatches a window-level event, so calling it must be harmless.
        AppLayout.dispatchCloseOverlayDrawerEvent()
    }

    @Test
    fun closeDrawerOnDefaultsToNavigation(): Promise<Unit> {
        val host = newAppLayout()

        return nextRender(host).then {
            assertEquals("vaadin-router-location-changed", host.closeDrawerOn)
        }
    }
}
