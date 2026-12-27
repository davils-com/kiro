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

package com.davils.kiro.application.addon.job.fixture

import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.createAddon
import com.davils.kiro.application.addon.job.internal.JobOverride
import com.davils.kiro.application.addon.job.internal.JobsOverlay
import com.davils.kiro.application.addon.job.internal.JobsOverlays
import com.davils.kiro.application.addon.job.internal.Overrides
import com.davils.kron.core.JobId
import com.davils.kron.core.cron.CronExpression
import com.davils.kron.core.cron.CronParsing
import com.davils.kron.core.trigger.cron
import kotlin.time.Duration

internal class JobsSettings {
    private val overlay: JobsOverlay = JobsOverlay()

    init {
        overlay.overrides.value = Overrides.None
    }

    fun addon(): Addon<*, *, Unit> = createAddon(id = "com.acme.settings") {
        extend(JobsOverlays, overlay)
        start {}
    }

    fun change(id: JobId, isEnabled: Boolean = true, cron: CronExpression? = null, timeout: Duration? = null) {
        val changed = JobOverride(isEnabled = isEnabled, cron = cron, timeout = timeout)
        overlay.overrides.value = Overrides(zone = null, jobs = mapOf(id to changed))
    }
}

internal fun expression(text: String): CronExpression = (CronExpression.parse(text) as CronParsing.Parsed).expression
