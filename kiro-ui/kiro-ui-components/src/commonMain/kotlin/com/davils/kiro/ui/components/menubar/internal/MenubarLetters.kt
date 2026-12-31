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

package com.davils.kiro.ui.components.menubar.internal

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.utf16CodePoint

private val latinKeys: Map<Key, Char> = mapOf(
    Key.A to 'A',
    Key.B to 'B',
    Key.C to 'C',
    Key.D to 'D',
    Key.E to 'E',
    Key.F to 'F',
    Key.G to 'G',
    Key.H to 'H',
    Key.I to 'I',
    Key.J to 'J',
    Key.K to 'K',
    Key.L to 'L',
    Key.M to 'M',
    Key.N to 'N',
    Key.O to 'O',
    Key.P to 'P',
    Key.Q to 'Q',
    Key.R to 'R',
    Key.S to 'S',
    Key.T to 'T',
    Key.U to 'U',
    Key.V to 'V',
    Key.W to 'W',
    Key.X to 'X',
    Key.Y to 'Y',
    Key.Z to 'Z',
)

internal fun letterOf(event: KeyEvent): Char? {
    val typed = event.utf16CodePoint.toChar().uppercaseChar()
    return typed.takeIf(Char::isLetter) ?: latinKeys[event.key]
}

internal fun lettersOf(labels: List<String>, reserved: Set<Char>): List<Int?> {
    val taken = reserved.mapTo(mutableSetOf(), Char::uppercaseChar)
    return labels.map { label ->
        val free = label.indexOfFirst { char -> char.isLetter() && char.uppercaseChar() !in taken }
        val place = free.takeIf { index -> index >= 0 }
        place?.let { index -> taken += label[index].uppercaseChar() }
        place
    }
}
