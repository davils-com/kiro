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

package com.davils.kiro.ui.web.view

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import com.davils.kiro.platform.web.engine.WebEngine
import com.davils.kiro.platform.web.engine.WebOptions
import com.davils.kiro.platform.web.engine.systemWebEngine
import com.davils.kiro.platform.web.page.WebContent

/**
 * Remembers a [WebViewState] and keeps its page open for as long as it is composed.
 *
 * @param content what to open first, or `null` for nothing. A later change opens nothing; call [WebViewState.load].
 * @param options what the page may do and what the application offers it. Without it a page may only be a text or a
 *   file of the application. Hold it in a `remember` or outside of the composition, for another one opens another page.
 * @param engine the engine that shows the page. Hold it like [options], for another one opens another page too.
 * @return the state.
 * @since 1.0.0
 */
@Composable
public fun rememberWebViewState(
    content: WebContent? = null,
    options: WebOptions = remember { WebOptions() },
    engine: WebEngine = remember { systemWebEngine() },
): WebViewState {
    val state = remember(engine, options) { WebViewState(engine = engine, options = options, content = content) }
    LaunchedEffect(state) { state.keep() }
    return state
}
