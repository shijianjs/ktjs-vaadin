package io.github.shijianjs.ktjs.vaadin.applayout

/**
 * Slot names of `<vaadin-app-layout>`, declared here because the component's manifest carries them
 * only as prose: `slot="navbar"` reads like a string until the name lives next to the element that
 * accepts it.
 *
 * The layout projects light-DOM children into three regions; the default slot is the page content.
 */
object AppLayoutSlots {
    /** The top bar, above the drawer. */
    const val navbar: String = "navbar"

    /** The side column that opens as an overlay on narrow screens. */
    const val drawer: String = "drawer"

    /** Bottom bar for touch devices: it moves `navbar` children down there. */
    const val touchOptimized: String = "touch-optimized"
}
