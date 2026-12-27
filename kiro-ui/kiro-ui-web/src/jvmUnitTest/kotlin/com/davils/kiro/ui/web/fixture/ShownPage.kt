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

package com.davils.kiro.ui.web.fixture

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.davils.kiro.platform.web.engine.WebCapabilities
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.web.view.WebView
import com.davils.kiro.ui.web.view.WebViewState
import com.davils.kore.core.outcome.Outcome

internal class ShownPage(isLayered: Boolean = true) {
    val view: FakeView = FakeView()
    val page: FakePage = FakePage(view)
    val state: WebViewState = WebViewState(
        FakeEngine(
            pages = mutableListOf(Outcome.Success(page)),
            capabilities = WebCapabilities(isAvailable = true, isLayered = isLayered),
        ),
    )
    val seen: MutableList<KeyEvent> = mutableListOf()
    val left: MutableList<KeyEvent> = mutableListOf()
    var isCovered: Boolean by mutableStateOf(false)
    var isLarge: Boolean by mutableStateOf(false)
    var isGone: Boolean by mutableStateOf(false)
    var isAlone: Boolean by mutableStateOf(true)

    val keyboard: String get() = view.calls.last { call -> call.startsWith("focus") }

    val edits: List<String> get() = view.calls.filter { call -> call.startsWith("edit") }

    val size: Double
        get() {
            val [_, clip] = view.places.last()
            return clip.width
        }

    @Composable
    fun Page(size: Int = SMALL) {
        WebView(state = state, modifier = Modifier.size(size.dp), isCovered = isCovered)
    }

    @Composable
    fun Application() {
        val listening = Modifier.onPreviewKeyEvent { event -> !seen.add(event) }.onKeyEvent(left::add)
        LaunchedEffect(state) { state.keep() }
        Column(listening) {
            Button(onClick = {}) { Text(BEFORE) }
            Box(Modifier.testTag(TAG)) { Page() }
        }
    }

    companion object {
        const val BEFORE: String = "Before"
        const val SMALL: Int = 100
        const val LARGE: Int = 200
    }
}
