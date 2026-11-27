package io.github.shijianjs.ktjs.vaadin.sidenav

/**
 * Slot names of `<vaadin-side-nav-item>`, declared here because the component's manifest lists them
 * only in prose: `slot="prefix"` and `slot="children"` are the two the drawer needs, and neither is
 * a string a caller should have to remember.
 */
object SideNavItemSlots {
    /** Content before the label, e.g. an icon or a mark. */
    const val prefix: String = "prefix"

    /** Content after the label, e.g. a badge. */
    const val suffix: String = "suffix"

    /** A child item: it is projected into the item's collapsible body. */
    const val children: String = "children"
}

/** Slot names of `<vaadin-side-nav>`. */
object SideNavSlots {
    /** The navigation's own heading. */
    const val label: String = "label"
}
