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

package com.davils.kiro.platform.audio.convert

import com.davils.katalog.files.FileChannel

/**
 * Returns a sink that writes into this open file.
 *
 * @return the sink. Closing the file stays with the caller.
 * @since 1.0.0
 */
public fun FileChannel.mediaSink(): MediaSink = MediaSink { at, from ->
    var written = 0
    while (written < from.size) {
        written += write(at = at + written, from = from, offset = written, length = from.size - written)
    }
}
