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

package com.davils.kiro.application.addon.instance.fixture

import io.kotest.core.test.TestScope
import io.kotest.core.test.testCoroutineScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalStdlibApi::class)
internal suspend fun virtually(test: TestScope, block: suspend (CoroutineScope, Plant) -> Unit) {
    val scheduler = test.testCoroutineScheduler
    val dispatcher = StandardTestDispatcher(scheduler)
    scoped(dispatcher) { scope -> block(scope, Plant(timeSource = scheduler.timeSource, dispatcher = dispatcher)) }
}
