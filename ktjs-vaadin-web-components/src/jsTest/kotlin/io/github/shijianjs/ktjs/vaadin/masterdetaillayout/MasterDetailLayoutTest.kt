package io.github.shijianjs.ktjs.vaadin.masterdetaillayout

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
import io.github.shijianjs.ktjs.vaadin.detachAll
import io.github.shijianjs.ktjs.vaadin.nextRender
import io.github.shijianjs.ktjs.vaadin.nextUpdate
import web.dom.document
import web.html.HTMLElement
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.dom.element.invoke

/**
 * Translated from `packages/master-detail-layout/test/master-detail-layout.test.js`.
 *
 * The resize/animation cases need real layout; the size API, the expand flags and the overlay
 * properties are translated.
 */
class MasterDetailLayoutTest {
    private val attached = mutableListOf<HTMLElement>()

    private fun <T : HTMLElement> attach(element: T): T = io.github.shijianjs.ktjs.vaadin.attach(element).also { attached += it }

    @BeforeTest
    fun register() {
        registerMasterDetailLayout()
    }

    @AfterTest
    fun cleanup() {
        detachAll(attached)
        attached.clear()
    }

    private fun newLayout(): MasterDetailLayoutElement = attach(VaadinTagName.masterDetailLayout())

    @Test
    fun isDefinedInTheCustomElementRegistry() {
        val ctor = registerMasterDetailLayout()
        val layout = newLayout()

        assertEquals("vaadin-master-detail-layout", layout.tagName.lowercase())
        assertEquals("vaadin-master-detail-layout", js("(ctor) => ctor.is")(ctor) as String)
    }

    @Test
    fun rendersAShadowRoot(): Promise<Unit> {
        val layout = newLayout()

        return nextRender(layout).then {
            assertNotNull(layout.shadowRoot)
        }
    }

    @Test
    fun appliesTheSizes(): Promise<Unit> {
        val layout = attach(VaadinTagName.masterDetailLayout { masterSize = "300px"; detailSize = "1fr" })

        return nextRender(layout).then {
            assertEquals("300px", layout.masterSize)
            assertEquals("1fr", layout.detailSize)
        }
    }

    @Test
    fun storesTheSizes(): Promise<Unit> {
        val layout = newLayout()

        return nextUpdate(layout)
            .then {
                layout.masterSize = "400px"
                layout.detailSize = "200px"
                nextUpdate(layout)
            }
            .then {
                assertEquals("400px", layout.masterSize)
                assertEquals("200px", layout.detailSize)
            }
    }

    @Test
    fun appliesTheOrientation(): Promise<Unit> {
        val layout = attach(VaadinTagName.masterDetailLayout { orientation = MasterDetailLayoutOrientations.vertical })

        return nextRender(layout).then { assertEquals("vertical", layout.orientation.unsafeCast<String>()) }
    }

    @Test
    fun supportsTheExpandFlags(): Promise<Unit> {
        val layout = newLayout()

        return nextRender(layout).then {
            assertFalse(layout.expandMaster)
            assertFalse(layout.expandDetail)
            layout.expandMaster = true
            layout.expandDetail = true
            nextUpdate(layout)
            assertTrue(layout.expandMaster)
            assertTrue(layout.expandDetail)
        }
    }

    @Test
    fun supportsTheOverlayConfiguration(): Promise<Unit> {
        val layout = attach(VaadinTagName.masterDetailLayout { forceOverlay = true; overlaySize = "100%" })

        return nextRender(layout).then {
            assertTrue(layout.forceOverlay)
            assertEquals("100%", layout.overlaySize)
        }
    }

    @Test
    fun supportsDisablingTheAnimation(): Promise<Unit> {
        val layout = attach(VaadinTagName.masterDetailLayout { noAnimation = true })

        return nextRender(layout).then { assertTrue(layout.noAnimation) }
    }

    // Kotlin-only coverage

    @Test
    fun createMasterDetailLayoutAppliesTheConfigureBlock() {
        val layout = attach(VaadinTagName.masterDetailLayout { masterSize = "250px" })

        assertEquals("250px", layout.masterSize)
    }

    @Test
    fun tagNameAndAttributeConstantsAreExposed() {
        assertEquals(
            "vaadin-master-detail-layout",
            document.createElement(io.github.shijianjs.ktjs.vaadin.VaadinTagName.masterDetailLayout).tagName.lowercase(),
        )
        assertEquals("master-size", VaadinTagName.masterDetailLayout().masterSizeAttr.name)
        assertEquals("detail-size", VaadinTagName.masterDetailLayout().detailSizeAttr.name)
        assertEquals("expand-master", VaadinTagName.masterDetailLayout().expandMasterAttr.name)
        assertEquals("expand-detail", VaadinTagName.masterDetailLayout().expandDetailAttr.name)
        assertEquals("force-overlay", VaadinTagName.masterDetailLayout().forceOverlayAttr.name)
        assertEquals("overlay-size", VaadinTagName.masterDetailLayout().overlaySizeAttr.name)
    }
}
