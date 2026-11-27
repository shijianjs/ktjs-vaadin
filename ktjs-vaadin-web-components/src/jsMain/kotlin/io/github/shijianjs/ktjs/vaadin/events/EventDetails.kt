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

/**
 * The `detail` of an event that reports a single item, which upstream types as `TItem`: the combo box's
 * `selected-item-changed`, the grid's `active-item-changed`.
 *
 * Upstream also allows the item to be dropped, hence the nullable — `{ value: TItem | null | undefined }`.
 */
external interface ItemValueDetail<T> {
    /** The selected item, or `null` when nothing is selected. */
    val value: T?
}

/**
 * The `detail` of an event that reports a set of items, which upstream types as `TItem[]`: the grid's
 * `selected-items-changed`, the multi-select combo box's `selected-items-changed`.
 */
external interface ItemsValueDetail<T> {
    /** The items, in the order the component reports them. */
    val value: Array<T>
}
