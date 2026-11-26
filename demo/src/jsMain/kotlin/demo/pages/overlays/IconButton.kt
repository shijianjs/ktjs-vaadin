package demo.pages.overlays

import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.vaadin.themablemixin.addTheme
import io.github.shijianjs.ktjs.vaadin.themablemixin.themeAttr
import io.github.shijianjs.ktjs.dom.webcomponent.CustomElementAdapter
import io.github.shijianjs.ktjs.dom.webcomponent.attachShadowRoot
import io.github.shijianjs.ktjs.vaadin.button.createButton
import io.github.shijianjs.ktjs.vaadin.icon.createIcon
import io.github.shijianjs.ktjs.vaadin.button.ButtonVariants
import io.github.shijianjs.ktjs.vaadin.theme.ThemeVariant

internal class IconButton : CustomElementAdapter() {
    private val button = createButton { textContent = "" }.apply { addTheme(ButtonVariants.icon) }

    init {
        attachShadowRoot().append(button)
    }

    /** Sets the accessible name and the icons the button shows. */
    fun show(name: String, vararg iconNames: String) {
        button.ariaLabel = name
        button.textContent = ""
        iconNames.forEach { button.append(createIcon { icon = it }) }
    }

    /** Adds [variants] to the wrapped button, not to the host. */
    fun addTheme(vararg variants: ThemeVariant) {
        button.addTheme(*variants)
    }

    companion object : IconButtonDefaultReference()
}
