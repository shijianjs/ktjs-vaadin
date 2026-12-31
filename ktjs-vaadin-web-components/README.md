# ktjs-vaadin-web-components

Kotlin/JS wrappers for the free [Vaadin Web Components](https://github.com/vaadin/web-components):
65 npm packages from the `@vaadin/*` scope, exposing 92 custom elements through typed
`external class` declarations.

The module is generated from the `custom-elements.json` manifest of every package, so element
properties, methods, mixins and static entry points match the upstream API. The six packages
without a manifest (`aura`, `field-highlighter`, `icons`, `lit-renderer`, `vaadin-lumo-styles`,
`vaadin-themable-mixin`) are wrapped by hand. Commercial Vaadin components (Board, Charts, CRUD,
Dashboard, Grid Pro, Map, Rich Text Editor), the React bindings and the `vaadin` / `vaadin-core`
meta packages are not included.

## Installation

Replace the version with the one you need (`{upstream version}-kt.{revision}`):

```kotlin
dependencies {
    implementation("io.github.shijianjs:ktjs-vaadin-web-components:25.4.1-kt.11")
}
```

All 65 packages are declared as `npm(...)` dependencies of the module and pinned to the same
upstream version. Kotlin/JS links the ones your application actually imports; unused components are
tree-shaken away. Vaadin packages are ESM-only, so the consuming project must use
`useEsModules()` in its `js` target.

## Layout

Every npm package maps to one Kotlin package, so imports stay close to the upstream structure:

| npm package | Kotlin package |
| --- | --- |
| `@vaadin/button` | `io.github.shijianjs.ktjs.vaadin.button` |
| `@vaadin/combo-box` | `io.github.shijianjs.ktjs.vaadin.combobox` |
| `@vaadin/field-base` | `io.github.shijianjs.ktjs.vaadin.fieldbase` |
| `@vaadin/vaadin-lumo-styles` | `io.github.shijianjs.ktjs.vaadin.lumostyles` |
| `@vaadin/vaadin-themable-mixin` | `io.github.shijianjs.ktjs.vaadin.themablemixin` |

Each element package provides an element type (`ButtonElement`), a registration function
(`registerButton()`), attribute names (`ButtonAttributes`) and, when
the upstream manifest declares events, typed event names (`NotificationEvents.closed`). Every tag
name is collected in one place, `io.github.shijianjs.ktjs.vaadin.VaadinTagName` — reading it registers
the element, and calling it creates one.

## Usage

`VaadinTagName.xxx { … }` is the one way to create an element — it registers the element on first use
and hands the block the element as its receiver:

```kotlin
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.notification.Notification
import web.dom.document

fun main() {
    val name = VaadinTagName.textField {
        label = "Name"
        placeholder = "Ada Lovelace"
    }

    val button = VaadinTagName.button { textContent = "Say hello" }

    document.body.append(name, button)
    Notification.show("Hello from ktjs-vaadin!")
}
```

There is no second creation path: a `createXxx {}` factory would be a synonym of the call above, with
its own import and its own name for the same tag, so the generator emits none.

If you build the element yourself (for example while upgrading markup that a server rendered), call
the matching `registerXxx()` first — reading `VaadinTagName.xxx` does it for you, an explicit call
makes it visible that this is where the definition happens:

```kotlin
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.dialog.registerDialog
import web.dom.document

registerDialog()
val dialog = document.createElement(VaadinTagName.dialog)
dialog.headerTitle = "Details"
```

Components are plain DOM elements, so listeners and other interactions use the standard
`web.events` API from `kotlin-browser`:

```kotlin
import web.dom.clickEvent
import web.events.addHandler

button.clickEvent.addHandler { Notification.show("Clicked") }
```

Static class members are exposed through an object named after the upstream class:
`Notification.show(...)`, `Grid.setDefaultMultiSortPriority(...)`,
`Popover.setDefaultHoverDelay(...)`, `Tooltip.setDefaultFocusDelay(...)`,
`AppLayout.dispatchCloseOverlayDrawerEvent()` and `Iconset.getIconset(...)`.

## Mixins

Upstream mixins are `external interface` declarations, and element classes implement every mixin
they apply. A component instance can therefore be used through the capability it actually
provides, the same way a Kotlin class implements several interfaces:

```kotlin
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.vaadin.fieldbase.DisabledMixin
import io.github.shijianjs.ktjs.vaadin.fieldbase.InputFieldMixin
import io.github.shijianjs.ktjs.vaadin.VaadinTagName

val field = VaadinTagName.textField { label = "Name" }

val disabled: DisabledMixin = field
disabled.disabled = true

val input: InputFieldMixin = field
input.maxlength = 20.0
```

Mixins form the same hierarchy as upstream (`TextFieldMixin : InputFieldMixin`), so assigning a
field to a parent mixin type works as well.

A few upstream properties have the same JavaScript name as an `HTMLElement` member with a different
type, for example `hidden` (upstream `boolean`, DOM `Hidden`) or `autocapitalize` (upstream
`string`, DOM `AutoCapitalize`). Those are exposed with a `Property` suffix and map back to the
original name, so the upstream value is reachable without casting:

```kotlin
overlayMixin.hiddenProperty = true        // sets element.hidden
input.autocapitalizeProperty = "words"    // sets element.autocapitalize
```

## Renderers and Lit

Components that accept rich content expose a `renderer` property. It is a plain callback that
receives the container element to fill, so content is built with DOM APIs and the nodes are reused
across calls:

```kotlin
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import web.dom.document

val grid = VaadinTagName.grid()
val nameColumn = VaadinTagName.gridColumn { path = "name" }
nameColumn.renderer = { root, _, _ ->
    val label = root.firstElementChild ?: document.createElement("span").also(root::append)
    label.textContent = "Cell content"
}
grid.appendChild(nameColumn)
grid.requestContentUpdate() // re-runs the renderer after the data changed
```

Vaadin also publishes a Lit entry point for these packages (`@vaadin/combo-box/lit.js`,
`@vaadin/grid/lit.js`, ...) with directives such as `comboBoxRenderer()` and
`columnBodyRenderer()`. A directive only works inside a Lit template: it assigns the same
`renderer` property and re-runs it when its dependencies change. Kotlin/JS builds the DOM directly,
so this module does not wrap them; the generated `renderer` properties are already typed, and the
dependency check is replaced by an explicit `requestContentUpdate()` call.

The only Lit value left in the public API is the SVG literal accepted by `<vaadin-icon>`. It is
modelled as the opaque `IconSvgLiteral`, and `unsafeSvgLiteral()` turns SVG markup into one:

```kotlin
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.icon.Iconset
import io.github.shijianjs.ktjs.vaadin.icon.unsafeSvgLiteral

val icon = VaadinTagName.icon()
icon.svg = unsafeSvgLiteral("""<path d="M12 2 2 22h20z"></path>""")

// Icons resolved from a registered iconset have the same type.
// The second argument is the iconset name; null derives it from the "vaadin:" prefix.
val check = Iconset.getIconSvg("vaadin:check", null)
icon.svg = check.svg
```

## Themes

Lumo and Aura are CSS-first design systems; the supported path is importing their stylesheet in the
application stylesheet pipeline:

```kotlin
import io.github.shijianjs.ktjs.vaadin.aura.Aura
import io.github.shijianjs.ktjs.vaadin.lumostyles.LumoThemes

// Pass these paths to your bundler / stylesheet @import:
val aura = Aura.CSS                                   // @vaadin/aura/aura.css
val lumo = LumoThemes.CSS                             // @vaadin/vaadin-lumo-styles/lumo.css
val compact = LumoThemes.COMPACT_CSS                  // @vaadin/vaadin-lumo-styles/presets/compact.css
```

Registering the Lumo icon set and the legacy Lumo style mixins is available for components that need
them:

```kotlin
import io.github.shijianjs.ktjs.vaadin.lumostyles.LumoStyles
import io.github.shijianjs.ktjs.vaadin.lumostyles.registerLumoIcons
import io.github.shijianjs.ktjs.vaadin.lumostyles.registerLumoStyles

registerLumoIcons()
registerLumoStyles()
val overlayStyles = LumoStyles.overlay
```

Lumo's custom properties are available as typed names in `LumoCustomProperties` (all 165 of them,
including the `lumo` icon codepoints). Pair them with `var()` and the CSSOM type comes back, so an
inline style never needs a hand-built `"var(--lumo-…)"` string:

```kotlin
import io.github.shijianjs.ktjs.dom.element.inlineStyle
import io.github.shijianjs.ktjs.vaadin.lumostyles.LumoCustomProperties
import web.cssom.Border
import web.cssom.LineStyle
import web.cssom.`var`

card.inlineStyle.apply {
    color = `var`(LumoCustomProperties.PRIMARY_TEXT_COLOR)
    padding = `var`(LumoCustomProperties.SPACE_L)
    border = Border(1.px, LineStyle.solid, `var`(LumoCustomProperties.CONTRAST_20PCT))
}
```

Each component's own `--vaadin-*` custom properties are typed the same way, in the object of the
package that declares them (`ButtonCustomProperties`, `CardCustomProperties`,
`FieldBaseCustomProperties` for the `--vaadin-input-field-*` family shared by every field, …). The
design tokens every component reads — `--vaadin-gap-s`, `--vaadin-padding-l`, `--vaadin-text-color`,
`--vaadin-focus-ring-color`, … — are in `VaadinSharedCustomProperties`. That is 627 names in 47
objects. A custom property is written through the CSSOM custom-property API, so the value type is
checked against the property the component reads it into:

```kotlin
import io.github.shijianjs.ktjs.dom.element.inlineStyle
import io.github.shijianjs.ktjs.vaadin.button.ButtonCustomProperties
import io.github.shijianjs.ktjs.vaadin.lumostyles.LumoCustomProperties
import web.cssom.`var`

button.inlineStyle[ButtonCustomProperties.BACKGROUND] = `var`(LumoCustomProperties.PRIMARY_COLOR)
button.inlineStyle[ButtonCustomProperties.BORDER_RADIUS] = `var`(LumoCustomProperties.BORDER_RADIUS_L)
```

The declarations are generated from the installed `@vaadin/*` packages — `node
scripts/generate-custom-properties.mjs` (add `--check` to verify no drift) collects what each
component documents and what its CSS/JS reads, resolves the owning package and infers the CSSOM type
from the CSS property the name feeds.

Custom styles are registered with `registerStyles`; `unsafeCSS` wraps a CSS string in a Lit
`CSSResult`:

```kotlin
import io.github.shijianjs.ktjs.vaadin.themablemixin.registerStyles
import io.github.shijianjs.ktjs.vaadin.themablemixin.unsafeCSS

registerStyles(
    "vaadin-button",
    unsafeCSS(":host { font-weight: 600; }"),
)
```

The `@vaadin/icons` package only registers the icon set; load it before using `vaadin:` icon names:

```kotlin
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import io.github.shijianjs.ktjs.vaadin.icons.registerVaadinIcons

registerVaadinIcons()
val icon = VaadinTagName.icon { this.icon = "vaadin:home" }
```

## Packages

`a11y-base`, `accordion`, `app-layout`, `aura`, `avatar`, `avatar-group`, `badge`, `breadcrumbs`,
`button`, `card`, `checkbox`, `checkbox-group`, `combo-box`, `component-base`, `confirm-dialog`,
`context-menu`, `custom-field`, `date-picker`, `date-time-picker`, `details`, `dialog`,
`email-field`, `field-base`, `field-highlighter`, `form-layout`, `grid`, `horizontal-layout`,
`icon`, `icons`, `input-container`, `integer-field`, `item`, `list-box`, `lit-renderer`, `login`,
`lumo-styles`, `markdown`, `master-detail-layout`, `menu-bar`, `message-input`, `message-list`,
`multi-select-combo-box`, `notification`, `number-field`, `overlay`, `password-field`, `popover`,
`progress-bar`, `radio-group`, `scroller`, `select`, `side-nav`, `slider`, `split-layout`, `switch`,
`tabs`, `tabsheet`, `text-area`, `text-field`, `themable-mixin`, `time-picker`, `tooltip`, `upload`,
`vertical-layout`, `virtual-list`.

## Regenerating

Sources are generated by [`scripts/generate-wrappers.mjs`](../scripts/generate-wrappers.mjs) from
the manifests in the installed npm packages. After adding or upgrading a dependency:

```bash
./gradlew kotlinNpmInstall
node scripts/generate-wrappers.mjs
```

Generated files start with a marker comment and are overwritten; hand-written wrappers are listed in
the script and left untouched.

## Build and test

```bash
./gradlew :ktjs-vaadin-web-components:jsBrowserTest
```

The browser suite registers and creates every element, checks that every documented member exists
on the instance or class, verifies mixin typing and the DOM name mappings, and exercises
representative behavior such as value round-trips, grid items, dialog state and
`Notification.show()`.

After adding or upgrading an npm dependency, refresh the shared lock file:

```bash
./gradlew kotlinUpgradePackageLock
```
