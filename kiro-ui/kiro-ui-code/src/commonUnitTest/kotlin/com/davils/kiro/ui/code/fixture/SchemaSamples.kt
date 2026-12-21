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

package com.davils.kiro.ui.code.fixture

import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.code.schema.SchemaDisplayStyles
import com.davils.kiro.ui.code.schema.SchemaEndpoint
import com.davils.kiro.ui.code.schema.SchemaMethod
import com.davils.kiro.ui.code.schema.SchemaParameter
import com.davils.kiro.ui.code.schema.SchemaProperty
import com.davils.kiro.ui.core.Theme

internal fun schemaSamples(theme: Theme): List<ValueSample> {
    val style = SchemaDisplayStyles.Default.resolve(theme)
    val property = SchemaProperty(name = "id", type = "string")
    val parameter = SchemaParameter(name = "page", type = "integer")
    val endpoint = SchemaEndpoint(method = SchemaMethod.Get, path = "/orders")
    return listOf(
        ValueSample(name = "SchemaDisplayStyle", value = style, copy = style.copy(), changed = style.copy(gap = 1.dp)),
        ValueSample(
            name = "SchemaProperty",
            value = property,
            copy = property.copy(),
            changed = property.copy(isRequired = true),
        ),
        ValueSample(
            name = "SchemaParameter",
            value = parameter,
            copy = parameter.copy(),
            changed = parameter.copy(description = "The page"),
        ),
        ValueSample(
            name = "SchemaEndpoint",
            value = endpoint,
            copy = endpoint.copy(),
            changed = endpoint.copy(method = SchemaMethod.Post),
        ),
    )
}
