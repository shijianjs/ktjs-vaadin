package io.github.shijianjs.ktjs.vaadin.multiselectcombobox

/**
 * Localization of `<vaadin-multi-select-combo-box>`.
 *
 * Upstream declares `i18n` with this type in `vaadin-multi-select-combo-box-mixin.d.ts`.
 */
external interface MultiSelectComboBoxI18n {
    /** Screen reader announcement when an item is cleared. Defaults to `{label} cleared`. */
    var cleared: String?

    /** Screen reader announcement when an item is focused. Defaults to `{label} focused`. */
    var focused: String?

    /** Screen reader announcement when an item is selected. Defaults to `{label} selected`. */
    var selected: String?

    /** Screen reader announcement when an item is deselected. Defaults to `{label} deselected`. */
    var deselected: String?

    /** Screen reader announcement of the total count of items. Defaults to `{count} total items`. */
    var total: String?

    /** Label of the Select All action. Defaults to `Select All`. */
    var selectAll: String?

    /** Label of the Deselect All action. Defaults to `Deselect All`. */
    var deselectAll: String?

    /** Label of the Select All Filtered action. Defaults to `Select All Filtered`. */
    var selectFiltered: String?

    /** Label of the Deselect All Filtered action. Defaults to `Deselect All Filtered`. */
    var deselectFiltered: String?
}
