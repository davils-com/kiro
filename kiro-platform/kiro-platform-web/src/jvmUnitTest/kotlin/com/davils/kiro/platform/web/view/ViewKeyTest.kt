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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.platform.web.view

import com.davils.kore.core.annotation.DavilsInternal
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import java.awt.event.KeyEvent

class ViewKeyTest : FunSpec({
    test("a key is a value") {
        val key = ViewKey(KeyEvent.VK_F6, setOf(ViewModifier.Shift))

        key shouldBe ViewKey(KeyEvent.VK_F6, setOf(ViewModifier.Shift))
        key.hashCode() shouldBe ViewKey(KeyEvent.VK_F6, setOf(ViewModifier.Shift)).hashCode()
        key shouldNotBe ViewKey(KeyEvent.VK_F6)
        key shouldNotBe ViewKey(KeyEvent.VK_F7, setOf(ViewModifier.Shift))
        key.toString() shouldBe "ViewKey(code=117, modifiers=[Shift])"
    }
})
