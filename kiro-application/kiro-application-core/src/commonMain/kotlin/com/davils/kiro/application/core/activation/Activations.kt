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
 * The activations of a running application: how it was started and the way to tell it of a new reason to act.
 *
 * The application addon `com.davils.kiro.application` is this; an addon finds it through
 * `context.addons.find(AddonId("com.davils.kiro.application"), Activations::class)`, such as Instance, which hands
 * over what a later start of the application brought.
 *
 * Thread-safe.
 *
 * @since 1.0.0
 */
public interface Activations {
    /**
     * The start of this process: [ActivationSource.Launch] with the arguments given to `kiro { }` and no files or
     * links, since only the application knows which arguments name them.
     *
     * @since 1.0.0
     */
    public val launch: Activation

    /**
     * Hands [activation] to every handler of [ApplicationActivations], one after another and in the order activations
     * come, or holds it while there is none.
     *
     * A handler that throws is reported to the failure handler of the application; the others still see the activation.
     * A handler that calls this itself does not wait: its activation is held and follows the one it handles.
     *
     * @param activation the activation.
     * @return whether it was delivered, held or refused.
     * @since 1.0.0
     */
    public suspend fun activate(activation: Activation): ActivationResult
}
