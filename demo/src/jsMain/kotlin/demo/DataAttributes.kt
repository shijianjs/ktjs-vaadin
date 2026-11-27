package demo

import io.github.shijianjs.ktjs.dom.attribute.Attribute
import io.github.shijianjs.ktjs.dom.attribute.dataIntAttribute
import web.html.HTMLElement

/**
 * The `data-*` hooks this demo writes, each declared once.
 *
 * A `dataset["name"]` call site spells the name again, where a typo compiles and silently
 * selects nothing. Here the name exists once and the call site is a typed assignment.
 */

/** How many form columns the field spans. */
val HTMLElement.dataColspanAttr: Attribute<Int>
    get() = dataIntAttribute("colspan")

/** The column index a renderer is drawing. */
val HTMLElement.dataIndexAttr: Attribute<Int>
    get() = dataIntAttribute("index")
