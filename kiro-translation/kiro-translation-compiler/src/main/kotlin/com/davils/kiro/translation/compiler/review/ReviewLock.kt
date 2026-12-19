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

package com.davils.kiro.translation.compiler.review

import java.security.MessageDigest
import java.util.HexFormat

private const val HASH_BYTES: Int = 8

private const val HEADER: String =
    "# The source text every translation was reviewed against; written by kiroTranslationsReview."

private const val PARTS: Int = 4

internal class ReviewLock(private val records: Map<ReviewKey, String>) {
    fun isReviewed(key: ReviewKey, source: String): Boolean = records[key] == hashOf(source)

    fun with(reviewed: Map<ReviewKey, String>): ReviewLock {
        val hashes = reviewed.mapValues { (_, source) -> hashOf(source) }
        return ReviewLock(records + hashes)
    }

    fun only(known: Set<ReviewKey>): ReviewLock = ReviewLock(records.filterKeys(known::contains))

    fun render(): String {
        val lines = records.entries.sortedWith(compareBy({ it.key.bundle }, { it.key.language }, { it.key.message }))
        val texts = lines.map { (key, hash) -> "${key.bundle} ${key.language} ${key.message} $hash" }
        return (listOf(HEADER) + texts).joinToString(separator = "\n", postfix = "\n")
    }

    companion object {
        fun parse(text: String): ReviewLock {
            val lines = text.lines().filterNot { line -> line.isBlank() || line.startsWith('#') }
            val parts = lines.map { line -> line.split(' ') }.filter { found -> found.size == PARTS }
            val records = parts.associate { (bundle, language, message, hash) ->
                ReviewKey(bundle = bundle, language = language, message = message) to hash
            }
            return ReviewLock(records)
        }

        private fun hashOf(text: String): String {
            val digest = MessageDigest.getInstance("SHA-256").digest(text.toByteArray())
            return HexFormat.of().formatHex(digest, 0, HASH_BYTES)
        }
    }
}
