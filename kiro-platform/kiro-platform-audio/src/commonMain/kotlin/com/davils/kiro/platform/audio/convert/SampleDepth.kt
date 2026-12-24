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

/**
 * How one sample is written into a file.
 *
 * @property bits the bits of one sample.
 * @since 1.0.0
 */
public enum class SampleDepth(public val bits: Int) {
    /**
     * Whole numbers of 16 bits, as on a compact disc. Everything can play it.
     *
     * @since 1.0.0
     */
    Bits16(Short.SIZE_BITS),

    /**
     * Whole numbers of 24 bits, as in a studio.
     *
     * @since 1.0.0
     */
    Bits24(Short.SIZE_BITS + Byte.SIZE_BITS),

    /**
     * Whole numbers of 32 bits.
     *
     * @since 1.0.0
     */
    Bits32(Int.SIZE_BITS),

    /**
     * Floating point numbers of 32 bits, which keep what is louder than the format allows.
     *
     * @since 1.0.0
     */
    Float32(Float.SIZE_BITS),
}
