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

package com.davils.kiro.ui.web.fixture

import com.davils.kiro.platform.web.address.WebOrigin
import com.davils.kiro.platform.web.drive.WebSurface
import com.davils.kiro.platform.web.page.WebContent
import com.davils.kiro.platform.web.page.WebEvent
import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kiro.platform.web.page.WebPage
import com.davils.kiro.platform.web.page.WebPageState
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow

internal class FakePage(override val surface: Any = "surface") : WebPage, WebSurface {
    val calls: MutableList<String> = mutableListOf()

    override val state: MutableStateFlow<WebPageState> = MutableStateFlow(WebPageState())

    override val events: MutableSharedFlow<WebEvent> = MutableSharedFlow()

    override fun load(content: WebContent) {
        calls += "load $content"
    }

    override fun reload() {
        calls += "reload"
    }

    override fun stop() {
        calls += "stop"
    }

    override fun back() {
        calls += "back"
    }

    override fun forward() {
        calls += "forward"
    }

    override fun zoom(factor: Float) {
        calls += "zoom $factor"
    }

    override fun print() {
        calls += "print"
    }

    override fun tell(name: String, text: String) {
        calls += "tell $name $text"
    }

    override suspend fun evaluate(script: String, origin: WebOrigin): Outcome<String, WebFailure> =
        Outcome.Success("$origin $script")

    override suspend fun find(text: String, isBackward: Boolean): Boolean = text == "found" && !isBackward

    override suspend fun close() {
        calls += "close"
    }
}
