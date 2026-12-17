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

package com.davils.kiro.application.core.fixture

import com.davils.kiro.application.core.Application
import com.davils.kiro.application.core.ApplicationBuilder
import com.davils.kiro.application.core.kiro
import com.davils.kore.core.identity.UuidV7
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

internal const val APPLICATION_NAME: String = "atlas"
internal const val APPLICATION_VERSION: String = "1.4.0"
internal const val APPLICATION_INSTANCE: String = "019ad1e0-0000-7000-8000-000000000001"

internal fun testDispatcher(dispatcher: CoroutineDispatcher = Dispatchers.Unconfined): CoroutineDispatcher = dispatcher

internal suspend fun withScope(
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
    block: suspend (CoroutineScope) -> Unit,
) {
    val scope = CoroutineScope(SupervisorJob() + dispatcher)
    try {
        block(scope)
    } finally {
        scope.cancel()
    }
}

internal fun ApplicationBuilder.named() {
    identity {
        name = APPLICATION_NAME
        version = APPLICATION_VERSION
    }
}

internal fun testApplication(
    scope: CoroutineScope,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
    configure: ApplicationBuilder.() -> Unit,
): Application = kiro(scope = scope, dispatcher = dispatcher, instances = { UuidV7.parse(APPLICATION_INSTANCE) }) {
    named()
    configure()
}
