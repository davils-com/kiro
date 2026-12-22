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

internal class EndlessStorage(private val provider: Endless) : Storage {
    override val backend: String get() = "endless"

    override val areas: List<Scheme> get() = listOf(Scheme.of("config"))

    override val polled: List<Scheme> get() = emptyList()

    override suspend fun isPolicyChangeable(): Boolean = false

    override fun mount(builder: FileSystemBuilder) {
        builder.mount(areas.single()) { provider = this@EndlessStorage.provider }
    }
}
