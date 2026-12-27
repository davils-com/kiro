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

package com.davils.kiro.application.addon.filesystem.internal

import com.davils.katalog.core.FileSystemBuilder
import com.davils.katalog.core.path.RelativePath
import com.davils.katalog.core.path.Scheme
import com.davils.katalog.core.provider.getOrNull
import com.davils.katalog.web.OpfsProvider
import com.davils.katalog.web.opfs
import com.davils.katalog.web.opfsProvider

internal class BrowserStorage(application: String) : Storage {
    override val backend: String get() = "opfs"

    override val areas: List<Scheme> = listOf("config", "data", "cache", "state", "logs").map(Scheme::of)

    private val providers: Map<Scheme, OpfsProvider> = areas.associateWith { area ->
        opfsProvider {
            root = RelativePath.parse("$application/${area.value}")
            namespace = "$application:${area.value}:"
        }
    }

    override suspend fun isLasting(): Boolean {
        val provider = providers.values.first()
        return provider.isPersisted().getOrNull() == true || provider.requestPersistence().getOrNull() == true
    }

    override fun mount(builder: FileSystemBuilder) {
        providers.forEach { [area, provider] -> builder.mount(area) { opfs(provider) } }
    }
}
