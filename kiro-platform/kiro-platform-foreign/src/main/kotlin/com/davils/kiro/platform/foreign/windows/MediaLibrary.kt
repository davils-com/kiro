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

package com.davils.kiro.platform.foreign.windows

import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding
import java.nio.ByteBuffer

@DavilsPlatformBinding
internal object MediaLibrary {
    external fun isReady(): Boolean

    external fun open(source: Any, size: Long, type: String?, isFilm: Boolean): Long

    external fun length(media: Long): Long

    external fun shape(media: Long): IntArray

    external fun listen(media: Long): IntArray

    external fun watch(media: Long, width: Int, height: Int, degrees: Int): IntArray

    external fun seek(media: Long, position: Long)

    external fun take(media: Long, told: LongArray): Long

    external fun content(sample: Long): ByteBuffer

    external fun release(sample: Long)

    external fun close(media: Long)
}
