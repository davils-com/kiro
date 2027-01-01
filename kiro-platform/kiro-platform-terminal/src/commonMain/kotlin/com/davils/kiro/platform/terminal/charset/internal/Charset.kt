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

package com.davils.kiro.platform.terminal.charset.internal

private const val FIRST: Int = 0x20

private const val GRAPHICS: String = "\u00A0◆▒␉␌␍␊°±␤␋┘┐┌└┼⎺⎻─⎼⎽├┤┴┬│≤≥π≠£·"

private const val TECHNICAL: String =
    " ⎷┌─⌠⌡│⎡⎣⎤⎦⎛⎝⎞⎠⎨⎬                 ≤≠≥∫∴∝∞÷Δ∇ΦΓ∼≃Θ×Λ⇔⇒≡ΠΨ ΣΣ√ΩΞΥ⊂⊃∩∪∧∨¬αβχδεφγηιθκλ ν∂πψρστ ƒωξυζ←↑→↓"

private const val SUPPLEMENT: String =
    " ¡¢£¤¥ §¤©ª«    °±²³ µ¶·¹º»¼½ ¿ÀÁÂÃÄÅÆÇÈÉÊËÌÍÎÏ ÑÒÓÔÕÖŒØÙÚÛÜŸ ßàáâãäåæçèéêëìíîï ñòóôõöœøùúûüÿ"

private const val NATIONAL: String = "#@[\\]^_`{|}~"

internal enum class Charset(private val names: String, private val replaced: String, private val by: String) {
    Ascii(names = "B 1", replaced = "", by = ""),
    Graphics(names = "0 2", replaced = "_`abcdefghijklmnopqrstuvwxyz{|}~", by = GRAPHICS),
    British(names = "A", replaced = "#", by = "£"),
    Supplement(names = "< %5", replaced = "", by = SUPPLEMENT),
    Technical(names = ">", replaced = "", by = TECHNICAL),
    Dutch(names = "4", replaced = NATIONAL, by = "£¾ĳ½|^_`¨f¼´"),
    Finnish(names = "C 5", replaced = NATIONAL, by = "#@ÄÖÅÜ_éäöåü"),
    French(names = "R f", replaced = NATIONAL, by = "£à°ç§^_`éùè¨"),
    FrenchCanadian(names = "Q 9", replaced = NATIONAL, by = "#àâçêî_ôéùèû"),
    German(names = "K", replaced = NATIONAL, by = "#§ÄÖÜ^_`äöüß"),
    Italian(names = "Y", replaced = NATIONAL, by = "£§°çé^_ùàòèì"),
    Norwegian(names = "` E 6", replaced = NATIONAL, by = "#ÄÆØÅÜ_äæøåü"),
    Portuguese(names = "%6", replaced = NATIONAL, by = "#@ÃÇÕ^_`ãçõ~"),
    Spanish(names = "Z", replaced = NATIONAL, by = "£§¡Ñ¿^_`°ñç~"),
    Swedish(names = "H 7", replaced = NATIONAL, by = "#ÉÄÖÅÜ_éäöåü"),
    Swiss(names = "=", replaced = NATIONAL, by = "ùàéçêîèôäöüû"),
    ;

    fun of(code: Int): Int {
        if (replaced.isNotEmpty()) return by.getOrNull(replaced.indexOf(code.toChar()))?.code ?: code
        return by.getOrNull(code - FIRST)?.code ?: code
    }

    companion object {
        private val known: Map<String, Charset> =
            entries.flatMap { set -> set.names.split(' ').map { name -> name to set } }.toMap()

        fun named(name: String): Charset = known[name] ?: Ascii
    }
}
