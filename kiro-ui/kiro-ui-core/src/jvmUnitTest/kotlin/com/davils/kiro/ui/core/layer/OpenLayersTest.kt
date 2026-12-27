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

package com.davils.kiro.ui.core.layer

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

@OptIn(ExperimentalTestApi::class)
class OpenLayersTest : FunSpec({
    test("a content is covered while a layer with a focus lies over it, and blocked by one that wants an answer") {
        val page = OpenLayers()
        var isDialogOpen by mutableStateOf(false)
        var isMenuOpen by mutableStateOf(false)
        runComposeUiTest {
            setContent {
                CompositionLocalProvider(LocalOpenLayers provides page) {
                    if (isDialogOpen) openLayer(isModal = true)
                    if (isMenuOpen) openLayer(isModal = false)
                }
            }
            val shown = {
                waitForIdle()
                page.isCovered to page.isBlocked
            }
            shown() shouldBe (false to false)
            isMenuOpen = true
            shown() shouldBe (true to false)
            isDialogOpen = true
            shown() shouldBe (true to true)
            isMenuOpen = false
            shown() shouldBe (true to true)
            isDialogOpen = false
            shown() shouldBe (false to false)
        }
    }

    test("a layer without a focus covers nothing, and a layer counts what lies above itself on its own") {
        val page = OpenLayers()
        val inner = mutableListOf<OpenLayers>()
        var isFocusable by mutableStateOf(false)
        runComposeUiTest {
            setContent {
                CompositionLocalProvider(LocalOpenLayers provides page) {
                    val dialog = openLayer(isModal = true, isFocusable = isFocusable)
                    if (inner.isEmpty()) inner += dialog
                    CompositionLocalProvider(LocalOpenLayers provides dialog) { openLayer(isModal = false) }
                }
            }
            waitForIdle()
            page.isCovered shouldBe false
            isFocusable = true
            waitForIdle()
            page.isBlocked shouldBe true
            inner.single().isCovered shouldBe true
            inner.single().isBlocked shouldBe false
        }
    }
})
