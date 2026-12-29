package demo.pages.layout

import io.github.shijianjs.ktjs.dom.element.inlineStyle
import io.github.shijianjs.ktjs.dom.webcomponent.CustomElementAdapter
import io.github.shijianjs.ktjs.dom.webcomponent.attachShadowRoot
import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.vaadin.lumostyles.LumoCustomProperties
import io.github.shijianjs.ktjs.vaadin.VaadinTagName
import web.cssom.functions.`var`
import web.cssom.pct
import web.cssom.rem
import web.html.HTMLElement
import web.html.HtmlTagName

        /**
         * `<vaadin-demo-form-frame>`: puts a form layout next to an empty pane in a split layout, as the docs
         * examples do — dragging the splitter changes the width of the form and the responsive column count
         * follows it.
         */

internal class FormFrame : CustomElementAdapter() {
    private val split = VaadinTagName.splitLayout().apply {
        inlineStyle.height = 18.rem
    }

    /** Takes [form] into the frame; the form fills the first pane and nothing fills the second. */
    fun show(form: HTMLElement) {
        form.inlineStyle.width = 100.pct
        split.append(form, HtmlTagName.div().apply { inlineStyle.background = `var`(LumoCustomProperties.CONTRAST_5PCT) })
    }

    init {
        attachShadowRoot().append(split)
    }

    companion object : FormFrameDefaultReference()
}
