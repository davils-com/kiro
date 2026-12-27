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
import com.davils.kiro.application.addon.autostart.AutostartState

private val LauncherFailures: Set<AutostartFailure> = setOf(
    AutostartFailure.UntrustedLauncher,
    AutostartFailure.MissingLauncher,
    AutostartFailure.InvalidLauncher,
)

internal class Reconciler(private val entry: Entry, private val inspection: LauncherInspection) {
    suspend fun settle(reading: Reading, isWanted: Boolean, isForced: Boolean): Settled = when (reading) {
        is Reading.Unsupported -> Settled(AutostartState.Unsupported(reading.reason))
        is Reading.Failed -> Settled(AutostartState.Broken(reading.failure))
        Reading.Managed -> Settled(AutostartState.Managed)
        Reading.Absent -> applied(isWanted, keptIf(AutostartState.Disabled, !isWanted))
        Reading.Ours -> standing(AutostartState.Enabled, isWanted)
        Reading.AwaitingApproval -> standing(AutostartState.AwaitingApproval, isWanted)
        Reading.DisabledByUser -> forced(isWanted, keptIf(AutostartState.DisabledByUser, isWanted && !isForced))
        Reading.Foreign -> foreign(isWanted).tampered()
        Reading.Stale, Reading.Unconfirmed, Reading.Unknown -> applied(isWanted = isWanted, kept = null)
    }

    override fun toString(): String = "Reconciler($entry)"

    private fun keptIf(state: AutostartState, isKept: Boolean): Settled? = Settled(state).takeIf { isKept }

    private suspend fun standing(state: AutostartState, isWanted: Boolean): Settled {
        if (!isWanted) return removed()
        return failureOf()?.let { failure -> broken(failure) } ?: Settled(state)
    }

    private suspend fun broken(failure: AutostartFailure): Settled {
        val isRemoved = failure == AutostartFailure.UntrustedLauncher && entry.remove() == Reading.Absent
        return Settled(AutostartState.Broken(failure), isChanged = isRemoved)
    }

    private suspend fun applied(isWanted: Boolean, kept: Settled?): Settled =
        kept ?: changed(isWanted = isWanted, isAllowing = false)

    private suspend fun forced(isWanted: Boolean, kept: Settled?): Settled =
        kept ?: changed(isWanted = isWanted, isAllowing = true)

    private suspend fun changed(isWanted: Boolean, isAllowing: Boolean): Settled {
        if (isWanted) return written(isAllowing)
        return removed()
    }

    private suspend fun foreign(isWanted: Boolean): Settled {
        if (!isWanted) return removed()
        return cleaned(written(isAllowing = false))
    }

    private suspend fun cleaned(written: Settled): Settled {
        val failure = (written.state as? AutostartState.Broken)?.failure
        if (failure !in LauncherFailures) return written
        return Settled(written.state, isChanged = entry.remove() == Reading.Absent)
    }

    private suspend fun written(isAllowing: Boolean): Settled {
        val failure = failureOf()
        if (failure != null) return Settled(AutostartState.Broken(failure))
        val after = allowed(isAllowing) ?: entry.write()
        return Settled(Readings.stateOf(after), isChanged = after !is Reading.Failed)
    }

    private suspend fun failureOf(): AutostartFailure? =
        entry.launcher?.let { launcher -> inspection.failureOf(launcher) }

    private suspend fun allowed(isAllowing: Boolean): Reading? {
        if (!isAllowing) return null
        return entry.allow()
    }

    private suspend fun removed(): Settled {
        val after = entry.remove()
        return Settled(Readings.stateOf(after), isChanged = after !is Reading.Failed)
    }
}
