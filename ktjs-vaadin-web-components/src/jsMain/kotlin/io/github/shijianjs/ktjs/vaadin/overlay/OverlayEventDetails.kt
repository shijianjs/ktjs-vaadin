package io.github.shijianjs.ktjs.vaadin.overlay

import web.events.Event
import web.html.HTMLElement

/**
 * The `detail` of the overlay's open / close events, which hand back the overlay that was opened or
 * closed: `CustomEvent<{ overlay: HTMLElement }>` and `CustomEvent<{ overlay: HTMLElement; sourceEvent?: Event }>`.
 */
external interface OverlayDetail {
    /** The overlay this event is about. */
    val overlay: HTMLElement
}

/** Like [OverlayDetail], for the close events that also name what asked for the close. */
external interface OverlayCloseDetail {
    /** The overlay that is about to close, or has closed. */
    val overlay: HTMLElement

    /** What caused the close, when the overlay knows it. */
    val sourceEvent: Event?
}
