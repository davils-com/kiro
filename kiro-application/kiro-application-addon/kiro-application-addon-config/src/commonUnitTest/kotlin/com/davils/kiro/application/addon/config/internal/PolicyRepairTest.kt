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
package com.davils.kiro.application.addon.config.internal

import com.davils.kiro.application.addon.config.fixture.RecordingLogging
import com.davils.kiro.application.addon.config.fixture.Server
import com.davils.kiro.application.addon.config.fixture.ServerConfig
import com.davils.kiro.application.addon.config.fixture.TurningStorage
import com.davils.kiro.application.addon.config.fixture.scoped
import com.davils.konfig.core.origin.ConfigScope
import com.davils.konfig.store.configStore
import com.davils.konfig.store.storage.Resource
import com.davils.konfig.store.storage.ResourceArea
import com.davils.konfig.store.storage.ResourceWrite
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

private const val USER: String = "server.yaml"

private const val POLICY: String = "policy.yaml"

private suspend fun TurningStorage.put(name: String, text: String) {
    val resource = Resource(area = ResourceArea.Config, name = name)
    write(resource = resource, text = text, ifUnchanged = null, isPrivate = false)
        .shouldBeInstanceOf<ResourceWrite.Written>()
}

class PolicyRepairTest : FunSpec({
    listOf("next", "first").forEach { host ->
        test("a text of the user that is valid counts although the policy is repaired to $host while it is set aside") {
            scoped { scope ->
                val storage = TurningStorage(watched = POLICY)
                storage.put(name = USER, text = "port: 7")
                storage.put(name = POLICY, text = "host: first")
                val texts = LastGoodStorage(storage = storage, isFailing = { _ -> true })
                val store = configStore(scope) {
                    this.storage = texts
                    isWatching = false
                }
                val config = store.openOrThrow(definition = ServerConfig, defaults = Server()) {
                    scope(ConfigScope.User, USER)
                    scope(ConfigScope("policy"), POLICY) { isEnforced = true }
                }
                val policyFirst = PolicyFirst(storage = texts, log = ConfigLog(RecordingLogging().logger))
                policyFirst.opened(config, TextNames(ofUser = setOf(USER), shared = setOf(POLICY)))
                config.value.value shouldBe Server(host = "first", port = 7)

                storage.put(name = USER, text = "port: 8")
                storage.put(name = POLICY, text = "host: [\n")
                storage.beforeRead(number = 2) { storage.put(name = POLICY, text = "host: $host") }
                policyFirst.renew(config)

                config.value.value shouldBe Server(host = host, port = 8)
                policyFirst.isHolding(ServerConfig.id) shouldBe false
                store.close()
            }
        }
    }
})
