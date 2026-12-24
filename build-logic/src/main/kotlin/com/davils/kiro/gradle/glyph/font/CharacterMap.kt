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

package com.davils.kiro.gradle.glyph.font

private const val FORMAT: Int = 12
private const val RECORD_SIZE: Int = 8
private const val GROUP_COUNT: Int = 12
private const val FIRST_GROUP: Int = 16
private const val GROUP_SIZE: Int = 12

internal class CharacterMap(table: FontBytes) {
    private val groups: List<CharacterGroup> = read(table)

    fun glyphOf(code: Int): Int? =
        groups.firstOrNull { group -> code in group.codes }?.let { group -> group.glyph + code - group.codes.first }

    private fun read(table: FontBytes): List<CharacterGroup> {
        val maps = (0 until table.unsigned(2)).map { index -> table.at(table.int(RECORD_SIZE * (index + 1))) }
        val map = requireNotNull(maps.firstOrNull { map -> map.unsigned(0) == FORMAT }) { "The font has no full map" }
        return List(map.int(GROUP_COUNT)) { index ->
            val group = map.at(FIRST_GROUP + index * GROUP_SIZE)
            CharacterGroup(codes = group.int(0)..group.int(TAG), glyph = group.int(TAG * 2))
        }
    }

    private companion object {
        private const val TAG: Int = 4
    }
}
