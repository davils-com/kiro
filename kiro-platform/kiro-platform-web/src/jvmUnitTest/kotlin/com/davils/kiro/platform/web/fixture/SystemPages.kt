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

package com.davils.kiro.platform.web.fixture

import com.davils.kiro.platform.web.address.WebOrigin
import com.davils.kiro.platform.web.engine.WebOptions
import com.davils.kiro.platform.web.engine.systemWebEngine
import com.davils.kiro.platform.web.page.WebContent
import com.davils.kiro.platform.web.page.WebPage
import com.davils.kiro.platform.web.page.WebPageState
import com.davils.kore.core.outcome.getOrNull
import io.kotest.matchers.nulls.shouldNotBeNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

internal val patience: Duration = 20.seconds

internal suspend fun openedPage(options: WebOptions): WebPage {
    val page = systemWebEngine().open(options)
    return page.getOrNull().shouldNotBeNull()
}

internal suspend fun WebPage.shown(content: WebContent) {
    val before = state.value
    load(content)
    withTimeout(patience) { state.first { state -> state !== before && !state.isLoading && state.address != null } }
}

internal suspend fun WebPage.shown(address: String) {
    shown(WebContent.of(address).shouldNotBeNull())
}

internal suspend fun WebPage.becomes(isMet: (WebPageState) -> Boolean): WebPageState =
    withTimeout(patience) { state.first(isMet) }

internal suspend fun WebPage.run(script: String, origin: WebOrigin): String? =
    evaluate(script = script, origin = origin).getOrNull()
