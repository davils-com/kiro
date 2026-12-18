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

package com.davils.kiro.application.addon.navigation.route

/**
 * Where the value of a parameter lives in a link.
 *
 * @since 1.0.0
 */
public enum class ParameterKind {
    /**
     * A segment of the path, named by a placeholder of the path template; always present.
     *
     * @since 1.0.0
     */
    Path,

    /**
     * A parameter of the query; optional.
     *
     * @since 1.0.0
     */
    Query,
}
