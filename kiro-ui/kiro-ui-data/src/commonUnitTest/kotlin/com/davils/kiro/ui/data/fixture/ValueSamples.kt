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

package com.davils.kiro.ui.data.fixture

import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.data.datalist.DataListStyles
import com.davils.kiro.ui.data.keyboardtable.KeyboardTableSize
import com.davils.kiro.ui.data.keyboardtable.KeyboardTableStyles
import com.davils.kiro.ui.data.typetable.TypeEntry
import com.davils.kiro.ui.data.typetable.TypeParameter
import com.davils.kiro.ui.data.typetable.TypeTableSize
import com.davils.kiro.ui.data.typetable.TypeTableStyles

internal fun valueSamples(): List<ValueSample> {
    val theme = Theme.light()
    val dataList = DataListStyles.Default.resolve(theme)
    val keyboardTable = KeyboardTableStyles.Default.resolve(theme, KeyboardTableSize.Default)
    val typeTable = TypeTableStyles.Default.resolve(theme, TypeTableSize.Default)
    val parameters = listOf(TypeParameter(name = "a", description = "b"))
    val entry = TypeEntry(name = "size", type = "Int", parameters = parameters)
    val parameter = TypeParameter(name = "size", description = "The size.")
    val own = listOf(
        ValueSample(
            name = "DataListStyle",
            value = dataList,
            copy = dataList.copy(),
            changed = dataList.copy(rowGap = 1.dp),
        ),
        ValueSample(
            name = "KeyboardTableStyle",
            value = keyboardTable,
            copy = keyboardTable.copy(),
            changed = keyboardTable.copy(keysHeader = "Keys"),
        ),
        ValueSample(
            name = "TypeTableStyle",
            value = typeTable,
            copy = typeTable.copy(),
            changed = typeTable.copy(labelFraction = 1f),
        ),
        ValueSample(name = "TypeEntry", value = entry, copy = entry.copy(), changed = entry.copy(isRequired = true)),
        ValueSample(
            name = "TypeParameter",
            value = parameter,
            copy = parameter.copy(),
            changed = parameter.copy(description = ""),
        ),
    )
    return own + treeSamples() + boardSamples()
}
