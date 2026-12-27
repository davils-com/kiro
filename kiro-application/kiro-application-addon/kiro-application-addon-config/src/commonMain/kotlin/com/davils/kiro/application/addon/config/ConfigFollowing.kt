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

package com.davils.kiro.application.addon.config

import com.davils.konfig.store.Config
import com.davils.kore.core.annotation.DavilsInternal
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private val ORIGIN_INTERVAL: Duration = 2.seconds

/**
 * Calls [take] with the settings at once, after every change and every two seconds, until the caller is cancelled. The
 * first call comes before anything suspends.
 *
 * A policy that comes or goes with the value that already counts changes nothing in the settings, only who decides
 * about them, and [Config.value] does not tell that. What asks [Config.isEnforced] therefore asks it in [take], which
 * reads the memory and no file.
 *
 * @param T the type of the settings.
 * @param take called with the settings that count now.
 * @since 1.0.0
 */
@DavilsInternal
public suspend fun <T : Any> Config<T>.follow(take: (T) -> Unit) {
    take(value.value)
    value.collectLatest { settings ->
        while (true) {
            take(settings)
            delay(ORIGIN_INTERVAL)
        }
    }
}
