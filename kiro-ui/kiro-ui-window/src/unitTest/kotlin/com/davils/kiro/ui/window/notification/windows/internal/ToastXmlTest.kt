/*
 * Copyright 2026 Davils
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.ui.window.notification.windows.internal

import com.davils.kiro.ui.window.notification.NotificationButton
import com.davils.kiro.ui.window.notification.NotificationSpec
import com.davils.kiro.ui.window.notification.NotificationUrgency
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import org.w3c.dom.Element
import org.w3c.dom.NodeList
import javax.xml.XMLConstants
import javax.xml.parsers.DocumentBuilderFactory

private const val HOSTILE: String = "</text><action content=\"x\"/>&'\u0000\uD800\uFFFE😀"

private const val HARMLESS: String = "</text><action content=\"x\"/>&'\uFFFD\uFFFD\uFFFD😀"

private const val NUMBER: Long = 7L

private fun parsed(xml: String): Element {
    val factory = DocumentBuilderFactory.newInstance()
    factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true)
    val builder = factory.newDocumentBuilder()
    return builder.parse(xml.byteInputStream()).documentElement
}

private fun NodeList.elements(): List<Element> = List(length) { index -> item(index) as Element }

private fun toastOf(
    message: String,
    title: String = "Done",
    urgency: NotificationUrgency = NotificationUrgency.Normal,
    isSilent: Boolean = false,
    buttons: List<NotificationButton> = emptyList(),
): ExpectedToast {
    val spec = NotificationSpec(
        id = "export",
        title = title,
        message = message,
        urgency = urgency,
        isSilent = isSilent,
        buttons = buttons,
    )
    return ExpectedToast(tag = "tag", number = NUMBER, spec = spec)
}

class ToastXmlTest : FunSpec({
    context("the document of a toast") {
        test("holds the texts, the buttons and the sound") {
            val buttons = listOf(
                NotificationButton(id = "open", label = HOSTILE),
                NotificationButton(id = "no", label = "No"),
            )
            val toast = parsed(
                ToastXml.of(
                    toastOf(
                        message = HOSTILE,
                        urgency = NotificationUrgency.Critical,
                        isSilent = true,
                        buttons = buttons,
                    ),
                ),
            )

            toast.getAttribute("duration") shouldBe "long"
            val texts = toast.getElementsByTagName("text").elements()
            texts.map { text -> text.textContent } shouldBe listOf("Done", HARMLESS)
            val actions = toast.getElementsByTagName("action").elements()
            actions.map { action -> action.getAttribute("content") } shouldBe listOf(HARMLESS, "No")
            actions.map { action -> action.getAttribute("arguments") } shouldBe listOf("7:0", "7:1")
            toast.getAttribute("launch") shouldBe "7"
            toast.getElementsByTagName("audio").length shouldBe 1
        }

        test("keeps the lines and the tabs of a text, and joins the lines of a button") {
            val lines = "Three files\tdone\nOne is missing"
            val buttons = listOf(NotificationButton(id = "open", label = "Open\nfolder"))
            val toast = parsed(ToastXml.of(toastOf(message = lines, title = lines, buttons = buttons)))

            val texts = toast.getElementsByTagName("text").elements()
            texts.map { text -> text.textContent } shouldBe listOf(lines, lines)
            val actions = toast.getElementsByTagName("action").elements()
            actions.map { action -> action.getAttribute("content") } shouldBe listOf("Open folder")
        }

        test("has nothing it was not given") {
            val toast = parsed(ToastXml.of(toastOf(message = "")))

            toast.getAttribute("duration") shouldBe "short"
            toast.getElementsByTagName("text").length shouldBe 1
            toast.getElementsByTagName("actions").length shouldBe 0
            toast.getElementsByTagName("audio").length shouldBe 0
        }
    }

    context("the toasts that are remembered") {
        test("are only the latest") {
            val toasts = RecentToasts()
            repeat(RecentToasts.LIMIT + 1) { index -> toasts["$index"] = toastOf(message = "") }

            toasts.tags.size shouldBe RecentToasts.LIMIT
            toasts.tags.first() shouldBe "1"
            toasts["0"] shouldBe null
            toasts["1"]?.number shouldBe NUMBER
            toasts.remove("1")
            toasts.tags.first() shouldBe "2"
        }
    }
})
