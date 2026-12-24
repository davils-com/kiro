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

package com.davils.kiro.platform.audio.fixture

import com.davils.kiro.platform.audio.source.MediaReader

class FragileReader(private val reader: MediaReader) : MediaReader by reader {
    var isBroken: Boolean = false

    override suspend fun read(at: Long, into: ByteArray, offset: Int, length: Int): Int {
        check(!isBroken) { "Gone" }
        return reader.read(at = at, into = into, offset = offset, length = length)
    }
}
