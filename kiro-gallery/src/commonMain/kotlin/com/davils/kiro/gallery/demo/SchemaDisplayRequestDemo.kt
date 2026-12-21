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

package com.davils.kiro.gallery.demo

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.code.disclosure.rememberDisclosureKeys
import com.davils.kiro.ui.code.schema.SchemaDisplay
import com.davils.kiro.ui.code.schema.SchemaEndpoint
import com.davils.kiro.ui.code.schema.SchemaMethod
import com.davils.kiro.ui.code.schema.SchemaProperty

@Composable
internal fun SchemaDisplayRequestDemo() {
    SchemaDisplay(
        endpoint = SchemaEndpoint(
            method = SchemaMethod.Post,
            path = "/orders",
            description = "Places an order for the signed-in customer.",
            requestBody = listOf(
                SchemaProperty(
                    name = "items",
                    type = "array<Item>",
                    isRequired = true,
                    properties = listOf(
                        SchemaProperty(name = "sku", type = "string", isRequired = true),
                        SchemaProperty(name = "quantity", type = "integer", isRequired = true),
                    ),
                ),
                SchemaProperty(name = "note", type = "string", description = "Shown to the courier."),
            ),
            responseBody = listOf(SchemaProperty(name = "id", type = "string (uuid)", isRequired = true)),
        ),
        modifier = Modifier.width(560.dp),
        keys = rememberDisclosureKeys(initial = setOf("request/items")),
    )
}
