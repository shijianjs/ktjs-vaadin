package io.github.shijianjs.ktjs.vaadin.dialog

/**
 * The `detail` of `dialog`'s resize and drag events: `CustomEvent<DialogResizeDimensions>`.
 *
 * Upstream names a type alias rather than inline object, so the four strings are named here once.
 */
external interface DialogResizeDimensions {
    val width: String
    val height: String
    val top: String
    val left: String
}
