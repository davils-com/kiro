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
import com.davils.katalog.core.path.Scheme
import com.davils.kiro.application.addon.filesystem.internal.Storage

private const val ROUNDS: Int = 3

internal class Missing(private val isPolicyChangeable: Boolean) : Storage {
    private var rounds: Int = 0

    val isDone: Boolean get() = rounds > ROUNDS

    override val backend: String get() = "missing"

    override val areas: List<Scheme> get() = emptyList()

    override val polled: List<Scheme>
        get() {
            rounds += 1
            return listOf(Scheme.of("policy")).filterNot { isDone }
        }

    override suspend fun isPolicyChangeable(): Boolean = isPolicyChangeable

    override fun mount(builder: FileSystemBuilder) = Unit
}
