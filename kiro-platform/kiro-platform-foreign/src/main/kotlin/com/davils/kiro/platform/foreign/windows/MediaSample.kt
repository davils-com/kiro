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

package com.davils.kiro.platform.foreign.windows

import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.lang.foreign.Arena
import java.lang.foreign.MemorySegment
import kotlin.time.Duration

/**
 * One decoded piece of a sound or one picture of a film, which [MediaFoundationReader.take] lends.
 *
 * @property time when it begins.
 * @property duration how long it lasts, or `null` when the file does not tell it.
 * @since 1.0.0
 */
@DavilsInternal
@DavilsPlatformBinding
public class MediaSample internal constructor(
    private val id: Long,
    public val time: Duration,
    public val duration: Duration?,
) {
    /**
     * Lends the content of the sample in one piece.
     *
     * @param T the type of what the block returns.
     * @param block receives the memory, which is closed after it.
     * @return what the block returned.
     * @throws IllegalStateException if Windows does not hand out the content.
     * @since 1.0.0
     */
    public fun <T> content(block: (MemorySegment) -> T): T = Arena.ofConfined().use { arena ->
        val memory = MemorySegment.ofBuffer(MediaLibrary.content(id))
        block(memory.reinterpret(arena, null))
    }
}
