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
package com.davils.kiro.application.addon.config.fixture

import com.davils.konfig.store.storage.ConfigStorage
import com.davils.konfig.store.storage.Resource
import com.davils.konfig.store.storage.ResourceRead
import com.davils.konfig.store.storage.memoryStorage

internal class TurningStorage(
    private val watched: String,
    private val storage: ConfigStorage = memoryStorage(),
) : ConfigStorage by storage {
    private var remaining: Int = 0

    private var turn: suspend () -> Unit = {}

    fun beforeRead(number: Int, turn: suspend () -> Unit) {
        remaining = number
        this.turn = turn
    }

    override suspend fun read(resource: Resource, maxSize: Long): ResourceRead {
        if (resource.name == watched && remaining > 0) {
            remaining -= 1
            if (remaining == 0) turn()
        }
        return storage.read(resource, maxSize)
    }
}
