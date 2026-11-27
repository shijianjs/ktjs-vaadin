package demo.pages.data

import io.github.shijianjs.ktjs.dom.element.invoke
import io.github.shijianjs.ktjs.dom.css.dsl.invoke
import io.github.shijianjs.ktjs.dom.i18n.Lang
import io.github.shijianjs.ktjs.dom.i18n.Localized

/** Every string this page shows, in one language. */
internal class MessageTexts(
    override val i18nLang: Lang,
    val basicHeading: String,
    val basicHint: String,
    val quote: String,
    val yesterday: String,
    val quoteTwo: String,
    val justNow: String,
    val markdownHeading: String,
    val markdownHint: String,
    val markdownHello: String,
    val markdownReport: String,
    val attachmentsHeading: String,
    val attachmentsHint: String,
    val attachmentIntro: String,
    val attachmentThanks: String,
    val fiftyMinutesAgo: String,
    val clickHint: String,
    val clickedPrefix: String,
    val bubbleHeading: String,
    val bubbleHint: String,
    val bubbleAsk: String,
    val bubbleReply: String,
    val bubbleThanks: String,
    val fortyMinutesAgo: String,
    val oneToOneHeading: String,
    val oneToOneHint: String,
    val whichOrders: String,
    val fiveMinutesAgo: String,
    val orderReport: String,
    val fourMinutesAgo: String,
    val assistant: String,
    val classNameHeading: String,
    val classNameHint: String,
    val aiHeading: String,
    val aiHint: String,
    val greeting: String,
    val me: String,
    val processing: String,
    val newMessage: String,
    val plan: String,
    val joiner: String,
    val typingHeading: String,
    val typingHint: String,
) : Localized
