package io.github.shijianjs.ktjs.vaadin.events

/**
 * The `detail` of an event that carries a single `value`, which is how most Vaadin components report a
 * changed property: `CustomEvent<{ value: T }>`.
 *
 * The manifests describe every event as a bare `CustomEvent`; the payload only exists in the component's
 * `.d.ts`. The wrappers' `EventType` names this type, so `event.detail.value` arrives already typed
 * instead of needing a cast on the whole event.
 */
external interface ValueDetail<T> {
    /** The new value of the property the event reports. */
    val value: T
}

/**
 * The `detail` of an event that carries the DOM event behind it, such as the overlay's
 * `vaadin-overlay-outside-click` (`CustomEvent<{ sourceEvent: MouseEvent }>`).
 */
external interface SourceEventDetail<E> {
    /** The native event that caused this one. */
    val sourceEvent: E
}

/** The `detail` of `tooltip`'s `content-changed`: `CustomEvent<{ content: string }>`. */
external interface ContentDetail {
    /** The tooltip's new content. */
    val content: String
}
