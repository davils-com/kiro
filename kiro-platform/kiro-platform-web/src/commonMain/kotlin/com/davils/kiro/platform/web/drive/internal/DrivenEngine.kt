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

package com.davils.kiro.platform.web.drive.internal

import com.davils.kiro.platform.web.engine.WebCapabilities
import com.davils.kiro.platform.web.engine.WebEngine
import com.davils.kiro.platform.web.engine.WebOptions
import com.davils.kiro.platform.web.page.WebFailure
import com.davils.kiro.platform.web.page.WebFailureReason
import com.davils.kiro.platform.web.page.WebPage
import com.davils.kore.core.failure.attempted
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.getOrNull
import com.davils.kore.core.outcome.map
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

internal class DrivenEngine(
    override val capabilities: WebCapabilities,
    private val dispatcher: CoroutineDispatcher,
    private val missing: WebFailureReason = WebFailureReason.EngineMissing,
    private val isNamingFrames: Boolean = false,
    private val opener: DriverOpener,
) : WebEngine {
    private fun broken(cause: Throwable?): WebFailure =
        WebFailure(reason = WebFailureReason.EngineMissing, detail = cause?.message)

    override suspend fun open(options: WebOptions): Outcome<WebPage, WebFailure> {
        if (!capabilities.isAvailable) return Outcome.Failure(WebFailure(missing))
        val host = PageHost(options = options, dispatcher = dispatcher, isNamingFrames = isNamingFrames)
        var page: DrivenPage? = null
        var isHandedOver = false
        try {
            val opened = withContext(dispatcher) {
                val created = driven(host)
                page = created.getOrNull()
                created
            }
            isHandedOver = page != null
            return opened
        } finally {
            if (!isHandedOver) withContext(NonCancellable) { page?.close() ?: host.close() }
        }
    }

    private suspend fun driven(host: PageHost): Outcome<DrivenPage, WebFailure> {
        val opened = attempted { opener.open(host) }
        val driver = opened.getOrNull() ?: Outcome.Failure(broken(opened.exceptionOrNull()))
        return driver.map { found -> DrivenPage(host = host, driver = found) }
    }
}
