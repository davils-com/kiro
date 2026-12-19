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

package com.davils.kiro.application.addon.navigation.widget

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.LayoutDirection
import com.davils.kiro.application.addon.navigation.NavigationBuilder
import com.davils.kiro.application.addon.navigation.bench.Home
import com.davils.kiro.application.addon.navigation.bench.MainWindow
import com.davils.kiro.application.addon.navigation.bench.Primary
import com.davils.kiro.application.addon.navigation.bench.Themed
import com.davils.kiro.application.addon.navigation.bench.benchUiTest
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.locale.Language
import com.davils.kiro.translation.core.locale.LocaleData
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.translation.core.tag.LanguageTag
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.translation.FormatsProvider
import com.davils.kiro.ui.core.translation.text
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val HOME: String = "home"

private const val TOOLS: String = "tools"

private const val SAVE: String = "save"

private const val TITLE: String = "title"

private fun formatsOf(tag: String, data: String = ""): Formats = Formats(
    Language(
        tag = LanguageTag.of(tag),
        fallback = null,
        isDraft = false,
        data = LocaleData(parent = null, text = data),
        regions = emptyMap(),
    ),
)

private val shown: List<String> = listOf(TITLE, HOME, TOOLS, SAVE)

private fun messageOf(id: String): Message =
    Message.translated(id = id, arguments = emptyList()) { formats -> "$id in ${formats.language}" }

private val navigation: NavigationBuilder.() -> Unit = {
    windows(MainWindow)
    destinations(Home)
    menu(Primary) {
        item(destination = Home, label = messageOf(HOME))
        group(label = messageOf(TOOLS)) {
            action(id = SAVE, label = messageOf(SAVE)) { _ -> }
        }
    }
}

@OptIn(ExperimentalTestApi::class)
class TranslatedMenuTest : FunSpec({
    test("a menu and a message follow the language of the application, and so does the direction") {
        benchUiTest(navigation = navigation) { bench ->
            val menu = checkNotNull(bench.router.menuOf(window = bench.window, key = Primary))
            val formats = mutableStateOf(formatsOf("de"))
            val directions = mutableListOf<LayoutDirection>()
            setContent {
                FormatsProvider(formats = formats.value) {
                    directions += LocalLayoutDirection.current
                    Themed {
                        Column {
                            Text(messageOf(TITLE).text())
                            MenuSidebar(menu = menu)
                        }
                    }
                }
            }
            shown.forEach { id -> onNodeWithText("$id in de").assertExists() }
            directions.last() shouldBe LayoutDirection.Ltr
            formats.value = formatsOf(tag = "ar", data = "dir=rtl")
            waitForIdle()
            shown.forEach { id -> onNodeWithText("$id in ar").assertExists() }
            onAllNodesWithText("in de", substring = true).fetchSemanticsNodes().size shouldBe 0
            directions.last() shouldBe LayoutDirection.Rtl
        }
    }
})
