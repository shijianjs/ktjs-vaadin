package io.github.shijianjs.ktjs.vaadin.upload

import web.file.File
import web.xhr.XMLHttpRequest

/**
 * The payloads `vaadin-upload` declares for its own events.
 *
 * The events themselves are `UploadEvent<T> = CustomEvent<T> & { target: Upload }`, so the `detail`
 * shapes below are what a handler reads; the wrappers type the event as `CustomEvent<T>` — the target
 * narrowing is not part of what an event listener receives.
 */

/** `file-start` / `file-abort` / `file-retry`: `UploadEvent<{ file: File }>`. */
external interface UploadFileEventDetail {
    /** The plain `File` being uploaded. */
    val `file`: File
}

/** `file-remove`: `UploadEvent<{ file: UploadFile }>`. */
external interface UploadFileRemoveDetail {
    /** The upload item that left the queue. */
    val `file`: UploadFile
}

/** `file-reject`: `UploadEvent<{ file: UploadFile; error: string }>`. */
external interface UploadFileRejectDetail {
    /** The item that was refused. */
    val `file`: UploadFile

    /** Why it was refused, e.g. size, type or the `maxFiles` limit. */
    val error: String
}

/** `upload-before` / `upload-start` / `upload-progress` / `upload-success` / `upload-error` / `upload-response` / `upload-retry` / `upload-abort`: `UploadEvent<{ xhr: XMLHttpRequest; file: UploadFile }>`. */
external interface UploadTransferDetail {
    /** The request carrying the upload. */
    val xhr: XMLHttpRequest

    /** The item being transferred. */
    val `file`: UploadFile
}

/**
 * `upload-request`: `UploadEvent<{ xhr; file; uploadFormat; requestBody: FormData | File; formData? }>`.
 *
 * `requestBody` is deliberately untyped: upstream allows either the `FormData` it built or the raw
 * `File`, and the branch taken is exactly what a handler switching on `uploadFormat` decides.
 */
external interface UploadRequestDetail {
    val xhr: XMLHttpRequest
    val `file`: UploadFile
    val uploadFormat: UploadFormat

    /** `FormData` for a multipart request, the `File` itself for a raw one. */
    val requestBody: kotlin.js.JsAny

    /** The multipart body, when the request is multipart. */
    val formData: kotlin.js.JsAny?
}
