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

import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * The clipboard of the composables below, the one of the operating system or of the browser by default. A test
 * provides a [com.davils.kiro.ui.transfer.testing.TransferClipboardMock] instead.
 *
 * @since 1.0.0
 */
public val LocalTransferClipboard: ProvidableCompositionLocal<TransferClipboard> =
    staticCompositionLocalOf { systemClipboard() }

/**
 * Returns the clipboard of the operating system or of the browser, for code outside of a composition.
 *
 * @return the clipboard.
 * @since 1.0.0
 */
public fun systemClipboard(): TransferClipboard = platformClipboard()
