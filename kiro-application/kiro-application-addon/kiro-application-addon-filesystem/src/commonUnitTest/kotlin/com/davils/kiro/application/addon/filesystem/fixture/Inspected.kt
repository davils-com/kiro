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

package com.davils.kiro.application.addon.filesystem.fixture

import com.davils.katalog.core.FileSystemBuilder
import com.davils.kiro.application.addon.filesystem.ChangeablePolicy
import com.davils.kiro.application.addon.filesystem.internal.PolicyState
import com.davils.kiro.application.addon.filesystem.internal.SharedStorage

internal class Inspected(private val rounds: List<() -> PolicyState>) : SharedStorage {
    var count: Int = 0
        private set

    override suspend fun inspect(tolerance: ChangeablePolicy): PolicyState {
        val round = rounds[count.coerceAtMost(rounds.lastIndex)]
        count += 1
        return round()
    }

    override fun mount(builder: FileSystemBuilder) = Unit
}
