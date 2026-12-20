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

package com.davils.kiro.ui.window.accessibility.macos.internal

import com.davils.kiro.ui.core.accessibility.AccessibilityPreferences
import com.davils.kiro.ui.core.accessibility.Contrast
import com.davils.kiro.ui.core.accessibility.PreferenceSource
import com.davils.kiro.ui.window.notification.foreign.internal.Foreign
import com.davils.kiro.ui.window.notification.macos.internal.ObjectiveC
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import com.davils.kore.core.failure.isolated
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import java.lang.foreign.MemorySegment

private const val TRUTH: Long = 0xFF

@DavilsPlatformBinding
internal class MacosPreferences(private val dispatcher: CoroutineDispatcher = Dispatchers.IO) : PreferenceSource {
    override fun watch(): Flow<AccessibilityPreferences?> {
        val found = callbackFlow {
            val listener = { val _ = trySend(current()) }
            val _ = isolated { DisplayOptions.follow(listener) }
            listener()
            awaitClose { DisplayOptions.leave(listener) }
        }
        return found.distinctUntilChanged().flowOn(dispatcher)
    }

    override fun toString(): String = "MacosPreferences"

    private fun current(): AccessibilityPreferences? {
        if (!Foreign.isAllowed) return null
        return isolated { ObjectiveC.pooled { read(DisplayOptions.workspace()) } }.getOrNull()
    }

    private fun read(workspace: MemorySegment): AccessibilityPreferences = AccessibilityPreferences(
        contrast = Contrast.High.takeIf { isOn(workspace, "accessibilityDisplayShouldIncreaseContrast") }
            ?: Contrast.Standard,
        isMotionReduced = isOn(workspace, "accessibilityDisplayShouldReduceMotion"),
    )

    private fun isOn(workspace: MemorySegment, option: String): Boolean =
        ObjectiveC.number(workspace, option) and TRUTH != 0L
}
