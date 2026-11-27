package demo.pages.upload

import demo.pages.data.message
import js.objects.unsafeJso
import kotlin.js.JsAny
import kotlin.js.js
import kotlin.js.unsafeCast
import io.github.shijianjs.ktjs.vaadin.notification.Notification
import io.github.shijianjs.ktjs.vaadin.notification.NotificationShowOptions
import io.github.shijianjs.ktjs.vaadin.upload.UploadElement
import io.github.shijianjs.ktjs.vaadin.upload.UploadFile
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import web.events.Event
import io.github.shijianjs.ktjs.dom.element.invoke

/**
 * Builds fake `UploadFile`s from a JSON array.
 *
 * Every entry is assigned onto a real `File` instance, exactly like the docs helper, so the file
 * list renders the name, the size and the extra upload state fields.
 */
internal fun uploadFiles(json: String): Array<UploadFile> =
    js(
        "(json) => JSON.parse(json).map((props) => {" +
            " const file = new File([], props.name, props.type ? { type: props.type } : undefined);" +
            " Object.keys(props).forEach((key) => {" +
            "  if (key !== 'name' && key !== 'type') { file[key] = props[key]; }" +
            " });" +
            " return file;" +
            "})",
    )(json).unsafeCast<Array<UploadFile>>()

/** Fake files waiting for an explicit start, one JSON entry per name; [queued] is the status text. */
internal fun heldFiles(queued: String, vararg names: String): Array<UploadFile> {
    val entries = names.joinToString(", ") { """{"name": "$it", "status": "$queued", "held": true}""" }
    return uploadFiles("[$entries]")
}

/** Creates an upload element whose requests are answered by the local mock instead of a backend. */
internal fun mockedUpload(configure: UploadElement.() -> Unit = {}): UploadElement =
    VaadinTagName.upload(configure).also { mockSuccessfulRequests(it) }

/** Replaces `_createXhr` on an upload element or upload manager with a mock that transfers 5 MB and returns 200. */
internal fun mockSuccessfulRequests(target: JsAny) {
    js(
        """
        (target) => {
          target._createXhr = () => {
            const xhr = { upload: {}, readyState: 0, status: 0, timeout: 0, withCredentials: false };
            xhr.open = () => { xhr.readyState = 1; };
            xhr.setRequestHeader = () => {};
            xhr.abort = () => {};
            xhr.send = () => {
              const total = 5 * 1000 * 1000;
              let loaded = 0;
              if (xhr.upload.onloadstart) xhr.upload.onloadstart();
              const timer = setInterval(() => {
                loaded = Math.min(total, loaded + 254000);
                if (xhr.upload.onprogress) {
                  xhr.upload.onprogress({ lengthComputable: true, loaded, total });
                }
                if (loaded >= total) {
                  clearInterval(timer);
                  xhr.status = 200;
                  xhr.readyState = 4;
                  if (xhr.onreadystatechange) xhr.onreadystatechange();
                }
              }, 100);
            };
            return xhr;
          };
        }
        """,
    )(target)
}

/** `file.progress` may be unset on fake files, so the read-out guards it in JS. */
internal fun fileProgress(file: UploadFile?): String =
    js("(file) => (file == null || file.progress == null ? '-' : Math.round(file.progress) + '%')")(file) as String

/** Renders `name progress` for every file of [upload], used by the auto-upload read-out. */
internal fun fileSummary(upload: UploadElement): String =
    js("(files) => files.map((file) => file.name + ' ' + (file.progress == null ? '-' : Math.round(file.progress) + '%')).join(', ')")(
        upload.files,
    ) as String

internal fun rejectText(event: Event): String =
    js("(event) => (event.detail && event.detail.error) || ''")(event) as String

internal fun rejectedFileName(event: Event): String =
    js("(event) => (event.detail && event.detail.file && event.detail.file.name) || ''")(event) as String

/** Shows the rejection reason the event carries, falling back to [fallback] when it is empty. */
internal fun showRejection(event: Event, fallback: String) {
    val message = rejectText(event)
    Notification.show(
        message.ifEmpty { fallback },
        unsafeJso<NotificationShowOptions> {
            position = "middle"
            theme = "error"
        },
    )
}
