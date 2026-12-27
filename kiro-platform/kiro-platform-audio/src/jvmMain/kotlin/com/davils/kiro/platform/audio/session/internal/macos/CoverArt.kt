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

package com.davils.kiro.platform.audio.session.internal.macos

import com.davils.kiro.platform.audio.tag.AudioCover
import com.davils.kiro.platform.foreign.Foreign
import com.davils.kiro.platform.foreign.macos.CoreFoundation
import com.davils.kiro.platform.foreign.macos.ObjectiveC
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout

@DavilsPlatformBinding
internal object CoverArt {
    private const val SIDE: Double = 600.0

    private var image: MemorySegment = MemorySegment.NULL

    private val drawing: MemorySegment by lazy {
        val parameters = listOf(ValueLayout.ADDRESS, ValueLayout.JAVA_DOUBLE, ValueLayout.JAVA_DOUBLE)
        ObjectiveC.block(Foreign.callback(parameters, ValueLayout.ADDRESS) { lend() })
    }

    @Synchronized
    fun use(cover: AudioCover?) {
        val old = image
        image = MemorySegment.NULL
        if (!ObjectiveC.isNil(old)) ObjectiveC.release(old)
        image = cover?.let(::imageOf) ?: MemorySegment.NULL
    }

    @Synchronized
    fun artwork(): MemorySegment? {
        if (ObjectiveC.isNil(image)) return null
        val made = ObjectiveC.ask(MediaPlayer.type("MPMediaItemArtwork"), "alloc")
        val artwork = ObjectiveC.ask(made, "initWithBoundsSize:requestHandler:", SIDE, SIDE, drawing)
        return ObjectiveC.ask(artwork, "autorelease")
    }

    @Synchronized
    private fun lend(): MemorySegment {
        if (ObjectiveC.isNil(image)) return MemorySegment.NULL
        return ObjectiveC.ask(ObjectiveC.ask(image, "retain"), "autorelease")
    }

    private fun imageOf(cover: AudioCover): MemorySegment {
        val data = CoreFoundation.data(cover.bytes.toByteArray())
        try {
            val made = ObjectiveC.ask(ObjectiveC.type("NSImage"), "alloc")
            return ObjectiveC.ask(made, "initWithData:", data)
        } finally {
            CoreFoundation.release(data)
        }
    }
}
