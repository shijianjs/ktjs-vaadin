package io.github.shijianjs.ktjs.vaadin

import js.reflect.unsafeCast
import web.cssom.StandardProperties
import kotlin.js.JsAny
import kotlin.js.Promise
import kotlin.js.js
import web.dom.document
import web.html.HTMLElement
import web.timers.setTimeout
import web.window.window

/**
 * Helpers shared by the tests translated from the upstream Vaadin web component suites.
 *
 * The upstream tests use `@vaadin/testing-helpers`; the Kotlin equivalents are kept small and
 * dependency-free. Everything here is test-only, so the few `js(...)` calls are deliberate: they
 * reach browser APIs that have no typed wrapper yet.
 */

/** Appends [element] to `document.body` and returns it, mirroring `fixtureSync`. */
internal fun <T : HTMLElement> attach(element: T): T {
    document.body!!.appendChild(element)
    return element
}

/** Removes every element previously attached by a test, mirroring the upstream `afterEach`. */
internal fun detachAll(elements: Collection<HTMLElement>) {
    elements.forEach { it.remove() }
}

/**
 * Parses [html], attaches the resulting nodes to `document.body` and returns the first element,
 * mirroring `fixtureSync` from `@vaadin/testing-helpers`. The container is attached as well, so
 * markup that relies on a parent (flex containers, `slot` children) behaves like upstream.
 */
internal fun fixture(html: String): HTMLElement {
    val container = document.createElement("div")
    js("(container, html) => { container.innerHTML = html; }")(container, html)
    document.body!!.appendChild(container)
    return (js("(container) => container.firstElementChild")(container) as HTMLElement?) ?: container
}

/** Returns the shadow root of [element] as an element, or `null` when it has none. */
internal fun shadowRootOf(element: HTMLElement): HTMLElement? = element.shadowRoot as HTMLElement?

/** Returns the first element matching [selector] inside the shadow root of [element]. */
internal fun shadowQuery(element: HTMLElement, selector: String): HTMLElement? =
    element.shadowRoot?.querySelector(selector) as HTMLElement?

/**
 * Returns the first node matching [selector] inside the shadow root of [element] as a plain
 * [web.dom.Element]. Used for parts that are not HTML elements, such as the `<svg>` abbreviation of
 * `<vaadin-avatar>`.
 */
internal fun shadowQueryNode(element: HTMLElement, selector: String): web.dom.Element? =
    element.shadowRoot?.querySelector(selector)

/** Returns every element matching [selector] inside the shadow root of [element]. */
internal fun shadowQueryAll(element: HTMLElement, selector: String): Array<HTMLElement> =
    element.shadowRoot?.let { queryAll(it, selector) } ?: emptyArray()

/** Returns every element matching [selector] in the light DOM subtree of [root]. */
internal fun queryAll(root: web.dom.ParentNode, selector: String): Array<HTMLElement> =
    root.querySelectorAll(selector).let { nodes -> Array(nodes.length) { nodes.item(it) as HTMLElement } }

/** Returns the first element matching [selector] in the light DOM subtree of [root]. */
internal fun query(root: web.dom.ParentNode, selector: String): HTMLElement? =
    root.querySelector(selector) as HTMLElement?

/** Sets the `textContent` of [element], mirroring `element.textContent = ...`. */
internal fun text(element: HTMLElement, value: String) {
    js("(element, value) => { element.textContent = value; }")(element, value)
}

/**
 * Writes [text] into the `<input>` / `<textarea>` of [element] and dispatches an `input` event,
 * mirroring the `setInputValue` / `type` helpers of the upstream suites.
 */
internal fun typeInto(element: HTMLElement, text: String) {
    js(
        "(element, text) => {" +
            " const field = element.querySelector('input, textarea');" +
            " field.value = text;" +
            " field.dispatchEvent(new Event('input', { bubbles: true, composed: true }));" +
            "}",
    )(element, text)
}

/** Dispatches a `change` event from the `<input>` / `<textarea>` of [element]. */
internal fun commitInput(element: HTMLElement) {
    js("(element) => element.querySelector('input, textarea').dispatchEvent(new Event('change', { bubbles: true }))")(
        element,
    )
}

/** Clicks [element], mirroring `click()` from `@vaadin/testing-helpers`. */
internal fun click(element: HTMLElement) {
    js("(element) => element.click()")(element)
}

/** Resolves after the browser painted the next frame, mirroring `nextFrame`. */
internal fun nextFrame(): Promise<Unit> = Promise { resolve, _ ->
    js("(resolve) => requestAnimationFrame(() => resolve())")(resolve)
}

/** Resolves after the next `ResizeObserver` notification for [element], mirroring `nextResize`. */
internal fun nextResize(element: HTMLElement): Promise<Unit> = Promise { resolve, _ ->
    val observe: (HTMLElement, () -> Unit) -> Unit =
        js(
            "(element, callback) => {" +
                " const observer = new ResizeObserver(() => { observer.disconnect(); callback(); });" +
                " observer.observe(element);" +
                "}",
        )
    observe(element) { resolve(Unit) }
}

/** Resolves after the element finished its update cycle, mirroring `nextUpdate`. */
internal fun nextUpdate(element: HTMLElement): Promise<Unit> {
    val updateComplete = js("(element) => element.updateComplete || null")(element)
    if (updateComplete == null) return nextFrame()
    return (updateComplete as Promise<Any?>).then { }
}

/** Resolves after the element rendered and the browser painted, mirroring `nextRender`. */
internal fun nextRender(element: HTMLElement): Promise<Unit> = nextUpdate(element).then { nextFrame() }

/** Resolves after the current microtask queue drains. */
internal fun nextMicrotask(): Promise<Unit> = Promise.resolve(Unit)

/** Resolves after [milliseconds], mirroring `aTimeout`. */
internal fun timeout(milliseconds: Int): Promise<Unit> = Promise { resolve, _ ->
    setTimeout({ resolve(Unit) }, milliseconds)
}

/** Dispatches a bubbling, composed `CustomEvent` with [detail] and returns it. */
internal fun dispatchCustomEvent(element: HTMLElement, type: String, detail: Any? = null): web.events.Event {
    val event = js("(element, type, detail) => element.dispatchEvent(new CustomEvent(type, { detail }))")(element, type, detail)
    return event as web.events.Event
}

/** Sends a `keydown` with [key] to [element], optionally with `shiftKey`. */
internal fun keyDown(element: HTMLElement, key: String, shiftKey: Boolean = false) {
    element.dispatchEvent(
        js(
            "(key, shift) => new KeyboardEvent('keydown'," +
                " { key, shiftKey: shift, bubbles: true, composed: true, cancelable: true })",
        )(key, shiftKey),
    )
}

/** Sends a `keyup` with [key] to [element], optionally with `shiftKey`. */
internal fun keyUp(element: HTMLElement, key: String, shiftKey: Boolean = false) {
    element.dispatchEvent(
        js(
            "(key, shift) => new KeyboardEvent('keyup'," +
                " { key, shiftKey: shift, bubbles: true, composed: true, cancelable: true })",
        )(key, shiftKey),
    )
}

/** Resolves with the first [type] event fired by [element]. */
internal fun oneEvent(element: HTMLElement, type: String): Promise<web.events.Event> = Promise { resolve, _ ->
    js("(element, type, resolve) => element.addEventListener(type, resolve, { once: true })")(element, type, resolve)
}

/**
 * Registers [handler] for the custom event [type] on [element].
 *
 * Custom event names have no entry in `web.events`, and the typed `addEventListener` overloads
 * resolve the event type through `EventHandler`, which does not accept a plain `() -> Unit`
 * counter. The test helper stays on the string form so the assertions read like the upstream ones.
 */
internal fun <T : HTMLElement> on(element: T, type: String, handler: (web.events.Event) -> Unit) {
    js("(element, type, handler) => element.addEventListener(type, handler)")(element, type, handler)
}

/**
 * The typed view of an element's inline style: the same one-line cast that `ktjs-dom-kit` exposes as
 * `inlineStyle`. This klib ships against `ktjs-wrapper-kit` alone, so the test source set is the one
 * place that repeats the cast rather than taking the whole DOM kit for a single property.
 */
internal val HTMLElement.typedStyle: StandardProperties
    get() = unsafeCast(style)

/** Reads a computed CSS property of [element], mirroring `getComputedStyle(element).getPropertyValue()`. */
internal fun computedStyleProperty(element: HTMLElement, name: String): String =
    js("(element, name) => getComputedStyle(element).getPropertyValue(name)")(element, name) as String

/** Reads a computed CSS property of [element] in camelCase form, mirroring `getComputedStyle(element)[prop]`. */
internal fun computedStyle(element: HTMLElement, property: String): String =
    js("(element, property) => getComputedStyle(element)[property]")(element, property) as String

/** Dispatches a `PointerEvent` of [type] with [init] applied, mirroring `fire(...)` from the test helpers. */
internal fun firePointer(element: HTMLElement, type: String, init: JsAny? = null): Boolean =
    js("(element, type, init) => element.dispatchEvent(new PointerEvent(type, Object.assign({ bubbles: true, composed: true, cancelable: true }, init)))")(
        element,
        type,
        init,
    ) as Boolean

/** Dispatches a `MouseEvent` of [type] with [init] applied. */
internal fun fireMouse(element: HTMLElement, type: String, init: JsAny? = null): Boolean =
    js("(element, type, init) => element.dispatchEvent(new MouseEvent(type, Object.assign({ bubbles: true, composed: true, cancelable: true }, init)))")(
        element,
        type,
        init,
    ) as Boolean

/** Dispatches a `TouchEvent` of [type] with [init] applied. */
internal fun fireTouch(element: HTMLElement, type: String, init: JsAny? = null): Boolean =
    js("(element, type, init) => element.dispatchEvent(new TouchEvent(type, Object.assign({ bubbles: true, composed: true, cancelable: true }, init)))")(
        element,
        type,
        init,
    ) as Boolean

/** Dispatches a `FocusEvent` of [type], mirroring the focus/blur helpers of the upstream suite. */
internal fun fireFocus(element: HTMLElement, type: String): Boolean =
    js("(element, type) => element.dispatchEvent(new FocusEvent(type, { bubbles: false, composed: true }))")(element, type) as Boolean
