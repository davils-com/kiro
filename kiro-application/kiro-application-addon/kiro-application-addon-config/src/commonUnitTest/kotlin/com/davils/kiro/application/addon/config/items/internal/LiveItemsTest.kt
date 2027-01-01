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

package com.davils.kiro.application.addon.config.items.internal

import com.davils.kiro.application.addon.config.fixture.Server
import com.davils.kiro.application.addon.config.fixture.ServerConfig
import com.davils.kiro.application.addon.config.fixture.scoped
import com.davils.kiro.application.addon.config.internal.LastGoodStorage
import com.davils.kiro.application.addon.config.items.ConfigItem
import com.davils.kiro.application.addon.config.items.ConfigItemOrigin
import com.davils.konfig.store.ConfigResult
import com.davils.konfig.store.configStore
import com.davils.konfig.store.storage.memoryStorage
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.launch

private const val ROUNDS: Int = 200

private const val DIRECTORY: String = "hosts"

internal class LiveItemsTest : FunSpec({
    test("an item stays although its folder is read again while it is written") {
        scoped { scope ->
            val storage = memoryStorage()
            val store = configStore(scope) { this.storage = storage }
            val collection = store.collection(definition = ServerConfig, directory = DIRECTORY, defaults = Server())
            val shelf = KeptItems(
                collection = collection,
                texts = LastGoodStorage(storage = storage, isFailing = { _ -> false }),
            )
            val items = LiveItems(
                definition = ServerConfig,
                directory = DIRECTORY,
                kept = mapOf(ConfigItemOrigin.User to shelf),
            )
            repeat(ROUNDS) { round ->
                val name = "host-$round"
                val reading = scope.launch { collection.refresh() }
                items.put(name = name, value = Server()).shouldBeInstanceOf<ConfigResult.Applied>()
                items.all.value.map(ConfigItem<Server>::name) shouldContain name
                reading.join()
                val _ = items.remove(name)
            }
            store.close()
        }
    }
})
