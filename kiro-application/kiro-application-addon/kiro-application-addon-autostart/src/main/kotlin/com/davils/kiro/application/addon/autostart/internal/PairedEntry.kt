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

private val Standing: Set<Reading> = setOf(Reading.Ours, Reading.AwaitingApproval)

internal class PairedEntry(private val chosen: Entry, private val other: Entry) : Entry {
    override val launcher: String? get() = chosen.launcher

    override suspend fun read(): Reading {
        val own = chosen.read()
        val rest = other.read()
        val told = rest.takeIf { rest is Reading.Failed || rest == Reading.Foreign } ?: Reading.Stale
        return own.takeIf { own is Reading.Failed || own == Reading.Foreign || rest == Reading.Absent } ?: told
    }

    override suspend fun write(): Reading {
        val written = chosen.write()
        if (written !in Standing) return keptOf(written)
        val rest = cleared(other)
        return written.takeIf { rest == Reading.Absent } ?: rest
    }

    override suspend fun remove(): Reading {
        val rest = cleared(other)
        val own = cleared(chosen)
        return own.takeUnless { own == Reading.Absent || own is Reading.Unsupported } ?: rest
    }

    override fun toString(): String = "PairedEntry($chosen, $other)"

    private suspend fun keptOf(written: Reading): Reading {
        val rest = other.read()
        return rest.takeIf { written is Reading.Unsupported && rest in Standing } ?: written
    }

    private suspend fun cleared(entry: Entry): Reading {
        val found = entry.read()
        return found.takeIf { found == Reading.Absent } ?: entry.remove()
    }
}
