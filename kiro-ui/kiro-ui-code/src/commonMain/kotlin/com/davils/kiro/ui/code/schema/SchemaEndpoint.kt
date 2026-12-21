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

package com.davils.kiro.ui.code.schema

import androidx.compose.runtime.Immutable

/**
 * One endpoint of an API, as a [SchemaDisplay] shows it.
 *
 * @property method the method of the endpoint.
 * @property path the path of the endpoint, with its path parameters in braces, such as `/orders/{id}`.
 * @property description what the endpoint does, or `null` for none.
 * @property parameters the parameters of the endpoint.
 * @property requestBody the properties of the body of a request.
 * @property responseBody the properties of the body of a response.
 * @since 1.0.0
 */
@Immutable
public class SchemaEndpoint(
    public val method: SchemaMethod,
    public val path: String,
    public val description: String? = null,
    public val parameters: List<SchemaParameter> = emptyList(),
    public val requestBody: List<SchemaProperty> = emptyList(),
    public val responseBody: List<SchemaProperty> = emptyList(),
) {
    /**
     * Returns a copy of this [SchemaEndpoint] with the given values replaced and every other value kept.
     *
     * @since 1.0.0
     */
    public fun copy(
        method: SchemaMethod = this.method,
        path: String = this.path,
        description: String? = this.description,
        parameters: List<SchemaParameter> = this.parameters,
        requestBody: List<SchemaProperty> = this.requestBody,
        responseBody: List<SchemaProperty> = this.responseBody,
    ): SchemaEndpoint = SchemaEndpoint(
        method = method,
        path = path,
        description = description,
        parameters = parameters,
        requestBody = requestBody,
        responseBody = responseBody,
    )

    override fun equals(other: Any?): Boolean = other is SchemaEndpoint && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "SchemaEndpoint(" +
        "method=$method, " +
        "path=$path, " +
        "description=${description ?: "null"}, " +
        "parameters=$parameters, " +
        "requestBody=$requestBody, " +
        "responseBody=$responseBody)"

    private fun values(): List<Any?> = listOf(
        method,
        path,
        description,
        parameters,
        requestBody,
        responseBody,
    )
}
