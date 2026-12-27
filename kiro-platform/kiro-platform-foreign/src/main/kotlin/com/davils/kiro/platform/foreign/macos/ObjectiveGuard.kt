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

package com.davils.kiro.platform.foreign.macos

import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.annotation.DavilsPlatformBinding

@DavilsPlatformBinding
internal object ObjectiveGuard {
    const val NOTHING: Int = 0

    const val WORD: Int = 1

    const val DECIMAL: Int = 2

    external fun send(
        receiver: Long,
        parent: Long,
        selector: Long,
        words: LongArray,
        decimals: Long,
        answer: Int,
    ): Long

    external fun invoke(block: Long, words: LongArray, decimals: Long)

    external fun drain(pool: Long)

    external fun turn()
}
