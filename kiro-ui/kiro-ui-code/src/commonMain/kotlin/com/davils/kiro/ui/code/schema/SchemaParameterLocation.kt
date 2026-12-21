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

/**
 * Where a parameter of an endpoint is sent.
 *
 * @since 1.0.0
 */
public enum class SchemaParameterLocation {
    /**
     * In the path, where it replaces its name in braces.
     *
     * @since 1.0.0
     */
    Path,

    /**
     * In the query of the address.
     *
     * @since 1.0.0
     */
    Query,

    /**
     * In a header of the request.
     *
     * @since 1.0.0
     */
    Header,

    /**
     * In a cookie of the request.
     *
     * @since 1.0.0
     */
    Cookie,
}
