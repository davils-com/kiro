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

package com.davils.kiro.ui.transfer.clipboard

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.ui.transfer.drag.DropTargetState
import com.davils.kiro.ui.transfer.drag.rememberDropTargetState
import com.davils.kiro.ui.transfer.testing.TransferClipboardMock
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

class LocalTransferClipboardTest : FunSpec({
    context("the clipboard of a composition") {
        test("is the one of the system unless a test provides another") {
            val mock = TransferClipboardMock()
            val found = mutableListOf<TransferClipboard>()
            val states = mutableSetOf<DropTargetState>()
            runComposeUiTest {
                setContent {
                    found += LocalTransferClipboard.current
                    states += rememberDropTargetState()
                    CompositionLocalProvider(LocalTransferClipboard provides mock) {
                        found += LocalTransferClipboard.current
                    }
                }
                waitForIdle()
            }
            "${found.first()}" shouldBe "AwtTransferClipboard"
            found.last() shouldBe mock
            states.size shouldBe 1
        }

        test("answers on a computer with and without a desktop") {
            val kinds = systemClipboard().kinds()
            kinds.failureOrNull() shouldNotBe ClipboardFailure.Denied
        }
    }
})
