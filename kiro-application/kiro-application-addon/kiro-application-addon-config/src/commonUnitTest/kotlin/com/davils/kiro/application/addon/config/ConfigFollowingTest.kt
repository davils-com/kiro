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

package com.davils.kiro.application.addon.config

import com.davils.kiro.application.addon.config.fixture.Disk
import com.davils.kiro.application.addon.config.fixture.ServerConfig
import com.davils.kiro.application.addon.config.fixture.configs
import com.davils.kiro.application.addon.config.fixture.scoped
import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.Runnable
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.coroutines.CoroutineContext

private const val PORT: Int = 7

private val Busy: CoroutineDispatcher = object : CoroutineDispatcher() {
    override fun dispatch(context: CoroutineContext, block: Runnable) = Unit
}

class ConfigFollowingTest : FunSpec({
    test("hands out the settings at once, however busy the dispatcher is") {
        scoped { scope ->
            val disk = Disk()
            disk.write(scope = scope, path = "config://server.yaml", text = "port: $PORT")
            val application = disk.started(scope) { configuration(ServerConfig) }
            val config = application.configs.await(ServerConfig)
            val ports = mutableListOf<Int>()
            val busy = CoroutineScope(Job() + Busy)
            val _ = busy.launch(start = CoroutineStart.UNDISPATCHED) {
                config.follow { settings -> ports += settings.port }
            }
            ports shouldBe listOf(PORT)
            busy.cancel()
            val _ = application.stop()
        }
    }
})
