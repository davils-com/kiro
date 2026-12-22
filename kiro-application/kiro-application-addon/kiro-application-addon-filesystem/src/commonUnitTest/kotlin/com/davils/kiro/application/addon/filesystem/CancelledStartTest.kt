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

package com.davils.kiro.application.addon.filesystem

import com.davils.kaddon.core.addon.createAddon
import com.davils.kiro.application.addon.filesystem.fixture.Endless
import com.davils.kiro.application.addon.filesystem.fixture.EndlessStorage
import com.davils.kiro.application.addon.filesystem.fixture.scoped
import com.davils.kiro.application.addon.filesystem.fixture.studio
import com.davils.kiro.application.addon.filesystem.internal.FileSystemSession
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch

class CancelledStartTest : FunSpec({
    test("a start that is cancelled while the storage is asked closes the file system") {
        scoped { scope ->
            val provider = Endless()
            val probe = createAddon(id = "com.acme.probe") {
                start {
                    val session = FileSystemSession(FileSystemBuilder().build(), EndlessStorage(provider))
                    val context = this
                    val opening = context.scope.launch { val _ = session.open(context) }
                    provider.isAsked.await()
                    opening.cancelAndJoin()
                }
            }
            val application = studio(scope) { install(probe) }
            val _ = application.start()
            provider.isClosed shouldBe true
            val _ = application.stop()
        }
    }
})
