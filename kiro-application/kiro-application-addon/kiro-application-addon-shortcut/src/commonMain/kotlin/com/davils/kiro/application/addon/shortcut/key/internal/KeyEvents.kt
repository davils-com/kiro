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

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import com.davils.kiro.application.addon.shortcut.key.KeyPlatform

internal expect fun currentPlatform(): KeyPlatform

internal expect fun extendedFunctionKeys(): List<Key>

internal expect fun characterOf(event: KeyEvent): Char?

internal expect fun isAlternateGraph(event: KeyEvent): Boolean

internal expect fun isComposing(event: KeyEvent): Boolean

internal expect fun repetitionOf(event: KeyEvent): Boolean?
