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

package com.davils.kiro.application.core.activation

/**
 * What became of an activation handed to [Activations.activate].
 *
 * @since 1.0.0
 */
public enum class ActivationResult {
    /**
     * The handlers of [ApplicationActivations] were told, and at least one of them took it.
     *
     * @since 1.0.0
     */
    Delivered,

    /**
     * No handler is there yet, or a handler handed it over while it was told of another one; the application holds it
     * and hands it over as soon as it can.
     *
     * @since 1.0.0
     */
    Held,

    /**
     * No handler is there and the application already holds [Limits.MAX_PENDING] activations, or it stopped; the
     * activation is dropped. Also when every handler threw or did not return in time.
     *
     * @since 1.0.0
     */
    Refused,
}
