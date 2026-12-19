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

package com.davils.kiro.application.addon.shortcut.key.internal

import androidx.compose.ui.dom.domEventOrNull
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import com.davils.kiro.application.addon.shortcut.key.KeyPlatform

private const val ALTERNATE_GRAPH: String = "AltGraph"

@OptIn(ExperimentalWasmJsInterop::class)
@JsFun("() => /Mac|iPhone|iPad|iPod/.test(globalThis.navigator ? globalThis.navigator.platform : '')")
private external fun isAppleNavigator(): Boolean

internal actual fun currentPlatform(): KeyPlatform =
    KeyPlatform.AppleBrowser.takeIf { isAppleNavigator() } ?: KeyPlatform.Browser

internal actual fun extendedFunctionKeys(): List<Key> = emptyList()

internal actual fun characterOf(event: KeyEvent): Char? = event.domEventOrNull?.key?.singleOrNull()

internal actual fun isAlternateGraph(event: KeyEvent): Boolean =
    event.domEventOrNull?.getModifierState(ALTERNATE_GRAPH) == true

internal actual fun isComposing(event: KeyEvent): Boolean = event.domEventOrNull?.isComposing == true

internal actual fun repetitionOf(event: KeyEvent): Boolean? = event.domEventOrNull?.repeat
