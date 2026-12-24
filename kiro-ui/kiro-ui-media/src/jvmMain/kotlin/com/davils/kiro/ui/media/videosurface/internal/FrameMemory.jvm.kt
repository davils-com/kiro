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

package com.davils.kiro.ui.media.videosurface.internal

import com.davils.kiro.platform.video.frame.VideoFrame
import org.jetbrains.skia.ColorType
import org.jetbrains.skia.Data

internal actual suspend fun imageOf(frame: VideoFrame): FrameImage? = frame.read { bytes ->
    Data.makeFromBytes(bytes).use { memory ->
        FrameImage(memory = memory, size = frame.size, type = ColorType.BGRA_8888)
    }
}
