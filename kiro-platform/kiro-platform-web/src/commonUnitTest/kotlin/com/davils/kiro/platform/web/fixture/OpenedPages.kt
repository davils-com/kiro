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

import com.davils.kiro.platform.web.drive.internal.DrivenEngine
import com.davils.kiro.platform.web.drive.internal.DriverHost
import com.davils.kiro.platform.web.engine.WebCapabilities
import com.davils.kiro.platform.web.engine.WebOptions
import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.getOrNull
import io.kotest.matchers.nulls.shouldNotBeNull
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

internal suspend fun openedWith(
    options: WebOptions,
    dispatcher: CoroutineDispatcher = Dispatchers.Unconfined,
    answer: suspend (String) -> Outcome<String, WebFailure> = { script -> Outcome.Success(script) },
): Opened {
    val driver = FakeDriver(answer)
    val hosts = mutableListOf<DriverHost>()
    val engine = DrivenEngine(capabilities = WebCapabilities(isAvailable = true), dispatcher = dispatcher) { host ->
        hosts += host
        Outcome.Success(driver)
    }
    val opened = engine.open(options)
    return Opened(page = opened.getOrNull().shouldNotBeNull(), host = hosts.single(), driver = driver)
}
