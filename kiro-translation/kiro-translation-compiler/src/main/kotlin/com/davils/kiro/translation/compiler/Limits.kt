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

package com.davils.kiro.translation.compiler

internal object Limits {
    const val MAX_FILE_BYTES: Long = 4L * 1024 * 1024

    const val MAX_LANGUAGES: Int = 200

    const val MAX_MESSAGES: Int = 5_000

    const val MAX_DEPTH: Int = 8

    const val MAX_TEXT_LENGTH: Int = 16_384

    const val MAX_PARAMETERS: Int = 16

    const val MAX_SELECTORS: Int = 4

    const val MAX_VARIANTS: Int = 512

    const val MAX_KEY_LENGTH: Int = 64
}
