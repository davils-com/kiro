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
 * The method of an endpoint, which a [SchemaDisplay] shows in a badge of its tone.
 *
 * @since 1.0.0
 */
public enum class SchemaMethod {
    /**
     * `GET`, which reads.
     *
     * @since 1.0.0
     */
    Get,

    /**
     * `POST`, which creates or starts something.
     *
     * @since 1.0.0
     */
    Post,

    /**
     * `PUT`, which replaces.
     *
     * @since 1.0.0
     */
    Put,

    /**
     * `PATCH`, which changes a part.
     *
     * @since 1.0.0
     */
    Patch,

    /**
     * `DELETE`, which removes.
     *
     * @since 1.0.0
     */
    Delete,

    /**
     * `HEAD`, which reads the headers only.
     *
     * @since 1.0.0
     */
    Head,

    /**
     * `OPTIONS`, which asks what is allowed.
     *
     * @since 1.0.0
     */
    Options,
}
