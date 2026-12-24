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

package com.davils.kiro.platform.foreign

import com.davils.kore.core.annotation.DavilsInternal
import java.lang.foreign.Arena
import java.lang.foreign.MemoryLayout
import java.lang.foreign.MemorySegment
import java.lang.foreign.ValueLayout

/**
 * A structure that a native function takes by value.
 *
 * @since 1.0.0
 */
@DavilsInternal
public class ForeignRecord private constructor(kind: ValueLayout, count: Int, values: MemorySegment) {
    internal val layout: MemoryLayout =
        MemoryLayout.structLayout(MemoryLayout.sequenceLayout(count.toLong(), kind))

    internal val content: MemorySegment = Arena.ofAuto().allocate(layout)

    init {
        val _ = content.copyFrom(values)
    }

    /**
     * Creates a structure of floating point numbers, such as a rectangle.
     *
     * @param numbers the numbers in their order.
     * @since 1.0.0
     */
    public constructor(numbers: List<Double>) : this(
        kind = ValueLayout.JAVA_DOUBLE,
        count = numbers.size,
        values = MemorySegment.ofArray(numbers.toDoubleArray()),
    )

    override fun toString(): String = "ForeignRecord(size=${layout.byteSize()})"

    /**
     * Creates structures of integers.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * Creates a structure of words of 64 bits, such as a time of Core Media. Smaller integers share a word.
         *
         * @param words the words in their order.
         * @return the structure.
         * @since 1.0.0
         */
        public fun ofWords(words: List<Long>): ForeignRecord = ForeignRecord(
            kind = ValueLayout.JAVA_LONG,
            count = words.size,
            values = MemorySegment.ofArray(words.toLongArray()),
        )
    }
}
