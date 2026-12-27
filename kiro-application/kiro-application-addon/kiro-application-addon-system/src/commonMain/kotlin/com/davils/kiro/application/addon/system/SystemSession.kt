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

package com.davils.kiro.application.addon.system

import com.davils.kaddon.core.addon.AddonId
import com.davils.kiro.translation.core.tag.LanguageTag
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.time.Duration

private val NoLocales: StateFlow<List<LanguageTag>> = MutableStateFlow<List<LanguageTag>>(emptyList()).asStateFlow()

/**
 * What the operating system or the browser does and what it lets an application hold off; the instance of the addon
 * [System].
 *
 * Thread-safe.
 *
 * @since 1.0.0
 */
public interface SystemSession {
    /**
     * The events from now on; a collector that falls behind by more than [Limits.EVENT_BUFFER] loses the oldest. Every
     * event also goes to the topic [SystemEvent.TOPIC] and to the log.
     *
     * @since 1.0.0
     */
    public val events: Flow<SystemEvent>

    /**
     * How far the network reaches now; [Connectivity.Unknown] while the system does not tell it.
     *
     * @since 1.0.0
     */
    public val connectivity: StateFlow<Connectivity>

    /**
     * The languages of the system, the preferred first, at most [Limits.MAX_LOCALES]: those read from it when the
     * addon started, and after every [SystemEvent.LocaleChanged] its new ones, also when the kind is switched off. The
     * list is empty while the system tells none.
     *
     * @since 1.0.0
     */
    public val locales: StateFlow<List<LanguageTag>> get() = NoLocales

    /**
     * What the platform the application runs on lets the addon tell and do.
     *
     * @since 1.0.0
     */
    public val capabilities: Set<SystemCapability>

    /**
     * Holds off what [kind] names until the handle is closed or [timeout] passed, if the policy allows the kind.
     * Every kind is refused unless the application or the settings of an administrator allow it. The grant, the end and
     * a refusal are audited with [holder], the kind, the duration and the code of [reason].
     *
     * @param holder the addon that holds the inhibitor, such as the `id` of its context.
     * @param kind what is held off.
     * @param reason why, as a code.
     * @param timeout when it ends at the latest, more than zero and at most as long as the policy allows.
     * @return the handle, or the refusal and why.
     * @since 1.0.0
     */
    public suspend fun inhibit(
        holder: AddonId,
        kind: Inhibition,
        reason: InhibitReason,
        timeout: Duration,
    ): InhibitResult
}
