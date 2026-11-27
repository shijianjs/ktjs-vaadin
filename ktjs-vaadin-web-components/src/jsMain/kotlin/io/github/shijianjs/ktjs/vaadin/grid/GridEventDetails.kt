package io.github.shijianjs.ktjs.vaadin.grid

import kotlin.js.JsAny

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

/**
 * The wrapper's grid is not generic, so every payload that upstream describes as `TItem` — the item type
 * the data provider was handed — arrives as [GridItem]. The consumer casts it once, where it knows what
 * it filled the grid with, instead of casting the whole event.
 */

/** An item of the grid, as the grid hands it back: whatever the data provider was given. */
typealias GridItem = JsAny

/** One entry of a drag payload: `CustomEvent<{ …, dragData: Array<{ type, data }> }>`. */
external interface GridDragData {
    /** The MIME type of the payload. */
    var type: String

    /** The payload itself. */
    var data: String
}

/**
 * An item of a grid, as `cell-activate` reports it: `CustomEvent<{ model: GridItemModel<TItem> }>`.
 *
 * Upstream parameterizes the model by `TItem`; [GridItemModel] (from `GridTypes.kt`) is the wrapper's one
 * model type and carries the item as [GridItem], like the renderers do.
 */
external interface GridItemModelDetail {
    /** The row and cell the activation happened in. */
    val model: GridItemModel
}

/** The `detail` of `cell-focus`: `CustomEvent<{ context: GridEventContext<TItem> }>`. */
external interface GridCellFocusDetail {
    /** Where inside the grid the focus landed. */
    val context: GridEventContext
}

/** The `detail` of `column-reorder`: `CustomEvent<{ columns: Array<GridColumn<TItem>> }>`. */
external interface GridColumnsDetail {
    /** The columns in their new order. */
    val columns: Array<GridColumnElement>
}

/** The `detail` of `column-resize`: `CustomEvent<{ resizedColumn: GridColumn<TItem> }>`. */
external interface GridColumnResizeDetail {
    /** The column the user resized. */
    val resizedColumn: GridColumnElement
}

/**
 * The `detail` of `grid-dragstart`:
 * `CustomEvent<{ draggedItems: TItem[]; setDraggedItemsCount(count); setDragData(type, data) }>`.
 */
external interface GridDragStartDetail<T> {
    /** The rows being dragged; empty for a drag started from outside the grid. */
    val draggedItems: Array<T>

    /** Reports how many rows are being dragged. */
    fun setDraggedItemsCount(count: Double)

    /** Adds a payload of the given MIME type to the drag. */
    fun setDragData(type: String, data: String)
}

/**
 * The `detail` of `grid-drop`:
 * `CustomEvent<{ dropTargetItem: TItem; dropLocation: GridDropLocation; dragData: Array<{ type, data }> }>`.
 */
external interface GridDropDetail<T> {
    /** The row the drop landed on; absent when [dropLocation] is [GridDropLocations.empty]. */
    val dropTargetItem: T?

    /** Where relative to [dropTargetItem] the drop landed. */
    val dropLocation: GridDropLocation

    /** The payloads the drag carried. */
    val dragData: Array<GridDragData>
}

/**
 * The `detail` of `item-toggle`:
 * `CustomEvent<{ item: TItem; selected: boolean; shiftKey: boolean }>` — fired when the user selects or
 * deselects a row through the selection column.
 */
external interface GridItemToggleDetail<T> {
    /** The toggled item. */
    val item: T

    /** Whether the item ended up selected. */
    val selected: Boolean

    /** Whether the interaction came with Shift held, so a range is being selected. */
    val shiftKey: Boolean
}
