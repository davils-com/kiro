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

package com.davils.kiro.platform.web.drive.internal.macos

import com.davils.kiro.platform.foreign.macos.ObjectiveC
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.MemorySegment

@DavilsPlatformBinding
internal object WebKitFeatures {
    private const val LIST: String = "_features"
    private const val CHANGE: String = "_setEnabled:forFeature:"

    private val ahead: Set<String> = setOf("LinkPreconnect")
    private val sideways: Set<String> = setOf("PeerConnectionEnabled", "WebTransportEnabled")

    fun closeAhead(preferences: MemorySegment) {
        close(preferences = preferences, keys = ahead)
    }

    fun closeSideways(preferences: MemorySegment) {
        close(preferences = preferences, keys = sideways)
    }

    fun known(keys: Set<String> = ahead + sideways): List<MemorySegment> {
        val type = WebKit.type("WKPreferences")
        if (!WebKit.isAble(receiver = type, message = LIST)) return emptyList()
        val features = WebKit.elementsOf(ObjectiveC.ask(type, LIST))
        return features.filter { feature -> keyOf(feature) in keys }
    }

    fun keyOf(feature: MemorySegment): String? = WebKit.textOf(feature, "key")

    private fun close(preferences: MemorySegment, keys: Set<String>) {
        if (!WebKit.isAble(receiver = preferences, message = CHANGE)) return
        known(keys).forEach { feature -> ObjectiveC.tell(preferences, CHANGE, WebKit.flag(false), feature) }
    }
}
