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

package com.davils.kiro.ui.web.surface.internal

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kiro.platform.web.view.ViewKey
import com.davils.kiro.platform.web.view.ViewModifier
import com.davils.kiro.ui.core.focus.HostKey
import com.davils.kiro.ui.core.focus.LocalHostKeys
import com.davils.kiro.ui.web.fixture.FakeHostKeys
import com.davils.kiro.ui.web.fixture.FakeKeyView
import com.davils.kiro.ui.web.fixture.FakeView
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.awt.event.KeyEvent

private const val MANY: Int = 300
private const val MOST: Int = 256

@OptIn(ExperimentalTestApi::class)
class PageHostKeysTest : FunSpec({
    val everything = HostKey(
        key = Key.S,
        isControlHeld = true,
        isAltHeld = true,
        isShiftHeld = true,
        isMetaHeld = true,
    )
    val typed = ViewKey(KeyEvent.VK_S, ViewModifier.entries.toSet())

    test("a page gives up the keys of the application, tells it their presses and gets them back at the end") {
        val host = FakeHostKeys(setOf(HostKey(Key.F12)))
        val view = FakeKeyView()
        var isShown by mutableStateOf(true)
        runComposeUiTest {
            setContent { CompositionLocalProvider(LocalHostKeys provides host) { if (isShown) PageHostKeys(view) } }
            waitForIdle()
            view.kept shouldBe setOf(ViewKey(KeyEvent.VK_F12))
            host.keys.value = setOf(everything)
            waitForIdle()
            view.kept shouldBe setOf(typed)
            view.presses.tryEmit(typed) shouldBe true
            waitForIdle()
            host.pressed shouldBe listOf(everything)
            isShown = false
            waitForIdle()
            view.kept shouldBe emptySet()
        }
    }

    test("a page is never asked for more keys than it can keep") {
        val view = FakeKeyView()
        val host = FakeHostKeys(List(MANY) { code -> HostKey(Key(code + 1)) }.toSet())
        runComposeUiTest {
            setContent { CompositionLocalProvider(LocalHostKeys provides host) { PageHostKeys(view) } }
            waitForIdle()
            view.kept.size shouldBe MOST
        }
    }

    test("a page without an application around it, or one that shows its keys to the window, is left alone") {
        val view = FakeKeyView()
        runComposeUiTest {
            setContent {
                PageHostKeys(view)
                CompositionLocalProvider(LocalHostKeys provides FakeHostKeys(emptySet())) { PageHostKeys(FakeView()) }
            }
            waitForIdle()
            view.kept shouldBe emptySet()
        }
    }
})
