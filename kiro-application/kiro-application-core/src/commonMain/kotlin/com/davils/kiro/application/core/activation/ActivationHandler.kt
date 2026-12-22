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
 * Takes the activations of an application, as an extension of [ApplicationActivations].
 *
 * Every handler sees every activation, one after another in the order they came. What a handler throws is reported to
 * the failure handler of the application and does not reach the other handlers or the one who activated.
 * A handler has [Limits.HANDLER_TIMEOUT] for an activation; it is ended and reported when it takes longer.
 *
 * @since 1.0.0
 */
public fun interface ActivationHandler {
    /**
     * Handles [activation], such as by opening its links and files or by showing a window.
     *
     * Everything in [activation] may come from another process: a handler checks links and files against what the
     * application allows before it acts on them.
     *
     * @param activation the activation.
     * @since 1.0.0
     */
    public suspend fun handle(activation: Activation)
}
