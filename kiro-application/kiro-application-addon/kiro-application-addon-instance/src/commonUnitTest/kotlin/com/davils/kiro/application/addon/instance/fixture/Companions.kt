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

import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.createAddon
import com.davils.kiro.application.addon.filesystem.FileSystem
import com.davils.kiro.application.addon.instance.Instance
import kotlinx.coroutines.delay
import kotlin.time.Duration

internal const val EARLIER: String = "com.acme.earlier"

internal const val LATER: String = "com.acme.later"

internal fun earlierOf(stop: Duration): Addon<*, *, *> = createAddon(id = EARLIER) {
    val _ = requires(FileSystem)
    start { this }
    stop { _ -> delay(stop) }
}

internal fun laterOf(
    start: Duration = Duration.ZERO,
    stop: Duration = Duration.ZERO,
    announce: Duration = Duration.ZERO,
    isFailing: Boolean = false,
): Addon<*, *, *> = createAddon(id = LATER) {
    val _ = requires(Instance)
    shutdown { _ ->
        announce { task("$LATER.announce") { action { delay(announce) } } }
    }
    start {
        delay(start)
        check(!isFailing) { "The line is down" }
        this
    }
    stop { _ -> delay(stop) }
}
