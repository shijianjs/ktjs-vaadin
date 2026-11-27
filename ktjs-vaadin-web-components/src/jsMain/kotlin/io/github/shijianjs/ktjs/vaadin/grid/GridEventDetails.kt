package io.github.shijianjs.ktjs.vaadin.grid

/**
 * The `detail` of `vaadin-grid-sorter`'s `sorter-changed`:
 * `CustomEvent<{ shiftClick: boolean; fromSorterClick: boolean }>`.
 *
 * Neither field is the sorter's own state — the two flags say how the change was triggered, which is
 * what a handler that wants to treat "add to the sort" differently from "replace the sort" reads.
 */
external interface GridSorterChangedDetail {
    /** The change came from a click with Shift held. */
    val shiftClick: Boolean

    /** The change came from a click on the sorter itself, rather than from code. */
    val fromSorterClick: Boolean
}
