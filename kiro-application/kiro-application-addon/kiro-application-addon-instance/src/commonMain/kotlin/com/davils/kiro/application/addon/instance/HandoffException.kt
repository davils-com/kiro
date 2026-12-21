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

@file:OptIn(ExperimentalStdlibCoroutineSupportApi::class)

package com.davils.kiro.application.addon.instance

import kotlin.coroutines.ExperimentalStdlibCoroutineSupportApi
import kotlin.coroutines.debug.StackTraceRecoverable

/**
 * Refuses the start of a later instance that could not hand over to the running one, so that the application never
 * runs twice. Kaddon reports it as the cause of the failed start; the reason is shown here and in the
 * [InstanceEvent.HandoffFailed] event, never a value that was to be handed over.
 *
 * @property failure why the handoff failed.
 * @property rejection what the running instance answered when it refused, or `null` if it did not answer.
 * @since 1.0.0
 */
public class HandoffException internal constructor(
    public val failure: HandoffFailure,
    public val rejection: ForwardRejection? = null,
) : IllegalStateException("The start could not hand over to the running instance: $failure ${rejection ?: ""}".trim()),
    StackTraceRecoverable<HandoffException> {
    /**
     * Copies the refusal with its failure and rejection, so that a coroutine can recover its stack trace.
     *
     * @return the copy.
     * @since 1.0.0
     */
    override fun copyForStackTraceRecovery(): HandoffException = HandoffException(failure, rejection)
}
