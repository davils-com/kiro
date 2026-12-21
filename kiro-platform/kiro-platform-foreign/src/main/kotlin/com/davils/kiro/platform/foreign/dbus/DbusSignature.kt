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

package com.davils.kiro.platform.foreign.dbus

import com.davils.kore.core.annotation.DavilsInternal

private const val BASIC: String = "ybnqiuxtdhsog"

private const val BYTE_ALIGNED: String = "ygv"

private const val SHORT_ALIGNED: String = "nq"

private const val LONG_ALIGNED: String = "xtd({"

private const val MAX_LENGTH: Int = 255

/**
 * The types of the bus: which signature is valid, where a complete type ends and how a type is aligned.
 *
 * @since 1.0.0
 */
@DavilsInternal
public object DbusSignature {
    /**
     * How deeply containers and variants may lie in each other.
     *
     * @since 1.0.0
     */
    public const val MAX_DEPTH: Int = 32

    private val alignments: Map<String, Int> = mapOf(
        BYTE_ALIGNED to Byte.SIZE_BYTES,
        SHORT_ALIGNED to Short.SIZE_BYTES,
        LONG_ALIGNED to Long.SIZE_BYTES,
    )

    /**
     * Splits a signature into its complete types.
     *
     * @param signature the signature.
     * @return the complete types, in order.
     * @throws DbusException if the signature is not valid or longer than 255 characters.
     * @since 1.0.0
     */
    public fun split(signature: String): List<String> {
        if (signature.length > MAX_LENGTH) throw DbusException("A signature is too long")
        return typesOf(signature = signature, start = 0, found = emptyList())
    }

    /**
     * Tells whether a signature is exactly one complete type.
     *
     * @param signature the signature.
     * @return whether it is one complete type.
     * @since 1.0.0
     */
    public fun isSingle(signature: String): Boolean {
        val types = runCatching { split(signature) }
        return types.getOrNull()?.size == 1
    }

    /**
     * Finds the alignment of a type.
     *
     * @param type the type, by its first character.
     * @return the alignment in bytes.
     * @since 1.0.0
     */
    public fun alignmentOf(type: Char): Int {
        val aligned = alignments.entries.firstOrNull { [codes, _] -> type in codes }
        return aligned?.value ?: Int.SIZE_BYTES
    }

    private tailrec fun typesOf(signature: String, start: Int, found: List<String>): List<String> {
        if (start >= signature.length) return found
        val end = endOf(signature, start, 0)
        val type = signature.substring(startIndex = start, endIndex = end)
        return typesOf(signature = signature, start = end, found = found + type)
    }

    private fun endOf(signature: String, start: Int, depth: Int): Int {
        val code = signature.getOrNull(start)?.takeIf { depth <= MAX_DEPTH }
            ?: throw DbusException("A signature ends too early or is nested too deeply")
        val simple = (start + 1).takeIf { code in BASIC || code == 'v' }
        return simple ?: containerEnd(signature = signature, start = start, code = code, depth = depth)
    }

    private fun containerEnd(signature: String, start: Int, code: Char, depth: Int): Int {
        if (code == 'a') return arrayEnd(signature, start, depth)
        val isStruct = code == '(' && signature.getOrNull(start + 1) != ')'
        if (isStruct) return membersEnd(signature = signature, start = start + 1, depth = depth + 1)
        throw DbusException("A signature is not valid")
    }

    private fun arrayEnd(signature: String, start: Int, depth: Int): Int {
        val isDictionary = signature.getOrNull(start + 1) == '{'
        if (isDictionary) return entryEnd(signature = signature, start = start + 1, depth = depth + 1)
        return endOf(signature = signature, start = start + 1, depth = depth + 1)
    }

    private fun entryEnd(signature: String, start: Int, depth: Int): Int {
        val key = signature.getOrNull(start + 1)
        if (key == null || key !in BASIC) throw DbusException("A dictionary has a key that is not basic")
        val end = endOf(signature, start + 2, depth)
        if (signature.getOrNull(end) != '}') throw DbusException("A dictionary has more than one value")
        return end + 1
    }

    private tailrec fun membersEnd(signature: String, start: Int, depth: Int): Int {
        if (signature.getOrNull(start) == ')') return start + 1
        return membersEnd(signature, endOf(signature, start, depth), depth)
    }
}
