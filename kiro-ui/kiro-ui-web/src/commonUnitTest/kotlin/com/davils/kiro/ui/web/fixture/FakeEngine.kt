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

import com.davils.kiro.platform.web.engine.WebCapabilities
import com.davils.kiro.platform.web.engine.WebEngine
import com.davils.kiro.platform.web.engine.WebOptions
import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kiro.platform.web.page.WebPage
import com.davils.kore.core.outcome.Outcome

internal class FakeEngine(
    private val pages: MutableList<Outcome<WebPage, WebFailure>>,
    override val capabilities: WebCapabilities = WebCapabilities(isAvailable = true, engine = "Fake"),
) : WebEngine {
    constructor(page: WebPage) : this(pages = mutableListOf(Outcome.Success(page)))

    override suspend fun open(options: WebOptions): Outcome<WebPage, WebFailure> = pages.removeAt(0)
}
