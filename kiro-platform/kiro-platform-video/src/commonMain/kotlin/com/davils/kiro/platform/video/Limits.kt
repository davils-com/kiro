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

package com.davils.kiro.platform.video

internal object Limits {
    const val SIDE: Int = 16_384
    const val PIXEL: Int = 4
    const val HEAD: Int = 64
    const val MEMORY: Long = 1L shl 30
    const val TEXT: Int = 8 * 1024 * 1024
    const val CAPTIONS: Int = 100_000
    const val SPANS: Int = 200
    const val VOICE: Int = 1_000
    const val SHOWN: Int = 16
    const val LETTERS: Int = 2_000
    const val PARTS: Int = 10_000
    const val EDITS: Int = 16
}
