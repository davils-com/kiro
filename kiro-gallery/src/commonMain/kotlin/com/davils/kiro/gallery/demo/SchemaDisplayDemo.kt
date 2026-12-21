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
import com.davils.kiro.ui.code.schema.SchemaDisplay
import com.davils.kiro.ui.code.schema.SchemaEndpoint
import com.davils.kiro.ui.code.schema.SchemaMethod
import com.davils.kiro.ui.code.schema.SchemaParameter
import com.davils.kiro.ui.code.schema.SchemaParameterLocation
import com.davils.kiro.ui.code.schema.SchemaProperty

@Composable
internal fun SchemaDisplayDemo() {
    SchemaDisplay(
        endpoint = SchemaEndpoint(
            method = SchemaMethod.Get,
            path = "/orders/{orderId}",
            description = "Returns one order with its customer.",
            parameters = listOf(
                SchemaParameter(
                    name = "orderId",
                    type = "string",
                    location = SchemaParameterLocation.Path,
                    isRequired = true,
                    description = "The number of the order, such as A-1042.",
                ),
                SchemaParameter(
                    name = "Accept-Language",
                    type = "string (BCP 47)",
                    location = SchemaParameterLocation.Header,
                ),
            ),
            responseBody = listOf(
                SchemaProperty(name = "id", type = "string (uuid)", isRequired = true),
                SchemaProperty(name = "status", type = "enum", description = "open, paid, shipped or cancelled"),
                SchemaProperty(
                    name = "customer",
                    type = "Customer",
                    properties = listOf(
                        SchemaProperty(name = "name", type = "string", isRequired = true),
                        SchemaProperty(name = "email", type = "string (email)"),
                    ),
                ),
            ),
        ),
        modifier = Modifier.width(560.dp),
    )
}
