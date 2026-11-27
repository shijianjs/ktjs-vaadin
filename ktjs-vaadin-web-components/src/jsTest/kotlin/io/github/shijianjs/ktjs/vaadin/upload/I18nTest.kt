package io.github.shijianjs.ktjs.vaadin.upload

import js.objects.unsafeJso
import kotlin.js.JsAny
import kotlin.js.Promise
import kotlin.js.js
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import io.github.shijianjs.ktjs.vaadin.attach
import io.github.shijianjs.ktjs.vaadin.detachAll
import io.github.shijianjs.ktjs.vaadin.nextFrame
import io.github.shijianjs.ktjs.vaadin.nextRender
import io.github.shijianjs.ktjs.vaadin.nextUpdate
import io.github.shijianjs.ktjs.vaadin.query
import io.github.shijianjs.ktjs.vaadin.shadowQuery
import web.html.HTMLElement
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.dom.element.invoke

/**
 * Translated from `packages/upload/test/i18n.test.js`.
 *
 * Dropped upstream cases: the file status / error translations and the custom `formatSize` /
 * `formatTime` formatters drive the upload through the private `_createXhr` fake request, so they
 * are out of reach without touching internals. The button, drop label and queued-file aria-label
 * translations are covered here.
 */
class I18nTest {
    private val attached = mutableListOf<HTMLElement>()

    private fun <T : HTMLElement> attach(element: T): T = io.github.shijianjs.ktjs.vaadin.attach(element).also { attached += it }

    @BeforeTest
    fun register() {
        registerUpload()
        registerUploadFile()
    }

    @AfterTest
    fun cleanup() {
        detachAll(attached)
        attached.clear()
    }

    private fun slotText(upload: UploadElement, selector: String): String = query(upload, selector)!!.textContent ?: ""

    private fun assertTranslations(
        i18n: JsAny?,
        addMany: String,
        addOne: String,
        dropMany: String,
        dropOne: String,
    ): Promise<Unit> {
        val upload = attach(VaadinTagName.upload())
        if (i18n != null) upload.i18n = i18n

        return nextRender(upload)
            .then {
                assertEquals(addMany, slotText(upload, "[slot=add-button]"))
                assertEquals(dropMany, slotText(upload, "[slot=drop-label]"))
                upload.maxFiles = 1.0
                nextUpdate(upload)
            }
            .then {
                assertEquals(addOne, slotText(upload, "[slot=add-button]"))
                assertEquals(dropOne, slotText(upload, "[slot=drop-label]"))
            }
    }

    @Test
    fun translatesUploadButtonAndDropAreaForDefaultI18n(): Promise<Unit> =
        assertTranslations(
            null,
            addMany = "Upload Files...",
            addOne = "Upload File...",
            dropMany = "Drop files here",
            dropOne = "Drop file here",
        )

    @Test
    fun translatesUploadButtonAndDropAreaForCustomI18n(): Promise<Unit> {
        val i18n = jsObject(
            """{"addFiles":{"one":"Datei hochladen...","many":"Dateien hochladen..."},""" +
                """"dropFiles":{"one":"Dateien hier ablegen","many":"Dateien hier ablegen"}}""",
        )
        return assertTranslations(
            i18n,
            addMany = "Dateien hochladen...",
            addOne = "Datei hochladen...",
            dropMany = "Dateien hier ablegen",
            dropOne = "Dateien hier ablegen",
        )
    }

    @Test
    fun translatesUploadButtonAndDropAreaForPartialI18n(): Promise<Unit> {
        val i18n = jsObject(
            """{"addFiles":{"one":"PDF hochladen...","many":"PDFs hochladen..."},""" +
                """"dropFiles":{"one":"PDF hier ablegen","many":"PDFs hier ablegen"}}""",
        )
        return assertTranslations(
            i18n,
            addMany = "PDFs hochladen...",
            addOne = "PDF hochladen...",
            dropMany = "PDFs hier ablegen",
            dropOne = "PDF hier ablegen",
        )
    }

    /**
     * The generated mixin declares `i18n` as untyped because `custom-elements.json` only records
     * `object`, so the wrapper adds the typed `i18nProperty` accessor; this covers it.
     */
    @Test
    fun typedI18nPropertyDrivesTheSlottedLabels(): Promise<Unit> {
        val upload = attach(VaadinTagName.upload())
        upload.i18nProperty = unsafeJso { addFiles = unsafeJso { many = "Pick files" } }

        return nextRender(upload).then {
            assertEquals("Pick files", slotText(upload, "[slot=add-button]"))
        }
    }

    @Test
    fun translatesFileButtonAriaLabelsForAQueuedFile(): Promise<Unit> {        val upload = attach(VaadinTagName.upload())
        js("(u) => { u.i18n = { file: { start: 'Start', retry: 'Retry', remove: 'Remove' } }; }")(upload)
        upload.noAuto = true

        return nextRender(upload)
            .then {
                addFilesViaInput(upload, arrayOf(createTrackedFile(100)))
                nextFrame()
            }
            .then {
                val item = fileListItems(upload)[0]
                val startButton = shadowQuery(item, "[part=start-button]")!!
                assertEquals("Start", startButton.getAttribute("aria-label"))
                val removeButton = shadowQuery(item, "[part=remove-button]")!!
                assertEquals("Remove", removeButton.getAttribute("aria-label"))
            }
    }
}
