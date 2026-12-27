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

package com.davils.kiro.application.addon.autostart.internal

import com.davils.kiro.application.addon.autostart.AutostartFailure
import com.davils.kiro.application.addon.autostart.UnsupportedReason
import com.davils.kiro.application.addon.instance.Limits as InstanceLimits

private const val ANSWERED: Int = 0

private const val CANCELLED: Int = 1

internal class PortalEntry(
    private val portal: BackgroundPortal,
    private val marker: PortalMarker,
    override val launcher: String,
    private val reason: String?,
) : Entry {
    override val isAsking: Boolean get() = true

    private val commandline: List<String> = listOf(launcher, InstanceLimits.AUTOSTART_ARGUMENT)

    override suspend fun read(): Reading {
        val isAsked = marker.isAsked() ?: return Reading.Unknown
        return Reading.Unconfirmed.takeIf { isAsked } ?: Reading.Absent
    }

    override suspend fun write(): Reading {
        if (!Launchers.isPosix(launcher)) return Reading.Failed(AutostartFailure.InvalidLauncher)
        marker.keep(isAsked = true)
        val answer = portal.request(isAutostart = true, commandline = commandline, reason = reason)
        return answer?.let(::readingOf) ?: FAILED
    }

    override suspend fun remove(): Reading {
        val answer = portal.request(isAutostart = false, commandline = commandline, reason = reason)
        if (answer == PortalAnswer.Missing) return MISSING
        val isRemoved = answer?.response == ANSWERED && answer.isAutostart != true
        if (isRemoved) marker.keep(isAsked = false)
        return Reading.Absent.takeIf { isRemoved } ?: FAILED
    }

    override fun toString(): String = "PortalEntry"

    private fun readingOf(answer: PortalAnswer): Reading {
        if (answer == PortalAnswer.Missing) return MISSING
        val granted = Reading.Ours.takeIf { answer.isAutostart == true } ?: Reading.DisabledByUser
        return Reading.DisabledByUser.takeIf { answer.response == CANCELLED }
            ?: granted.takeIf { answer.response == ANSWERED }
            ?: FAILED
    }

    private companion object {
        val MISSING: Reading = Reading.Unsupported(UnsupportedReason.NoPortal)

        val FAILED: Reading = Reading.Failed(AutostartFailure.Portal)
    }
}
