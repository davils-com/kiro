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

package com.davils.kiro.ui.ai.canvas

/**
 * How a [CanvasEdge] is drawn.
 *
 * @since 1.0.0
 */
public enum class CanvasEdgeKind {
    /**
     * A solid line, for a lasting connection.
     *
     * @since 1.0.0
     */
    Solid,

    /**
     * A dashed line, for a connection that is not settled yet, such as one that is being drawn.
     *
     * @since 1.0.0
     */
    Temporary,

    /**
     * A solid line with a dot that travels from its start to its end, for a connection that carries something now.
     *
     * @since 1.0.0
     */
    Animated,
}
