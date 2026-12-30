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
package com.davils.kiro.ui.components.docking.content

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.runtime.saveable.SaveableStateRegistry
import androidx.compose.runtime.snapshots.SnapshotStateMap

@Stable
internal class KeptViews {
    private val leases: SnapshotStateMap<String, ViewLease> = mutableStateMapOf()
    private val saved: MutableMap<String, Map<String, List<Any?>>> = mutableMapOf()
    private val generations: SnapshotStateMap<String, Int> = mutableStateMapOf()
    private var known: Set<String>? = null

    fun isHeldBy(view: String, lease: ViewLease): Boolean = leases[view] === lease

    fun take(view: String, lease: ViewLease) {
        if (leases[view] == null) leases[view] = lease
    }

    fun release(view: String, lease: ViewLease) {
        if (leases[view] === lease) leases -= view
    }

    fun leave(owner: Any) {
        val held = leases.values.filter { lease -> lease.owner === owner }
        held.forEach { lease -> lease.end() }
    }

    fun forget(view: String) {
        saved -= view
        if (view in leases) generations[view] = generationOf(view) + 1
    }

    fun retain(views: Collection<String>) {
        val shown = views.toSet()
        known = shown
        saved.keys.retainAll(shown)
        val gone = generations.keys - shown - leases.keys
        gone.forEach { view -> generations -= view }
    }

    @Composable
    fun Kept(view: String, owner: Any, content: @Composable () -> Unit) {
        val lease = remember(view) {
            ViewLease(view = view, owner = owner, views = this).also { found -> found.take() }
        }
        val isFree = leases[view] == null
        LaunchedEffect(lease, isFree) { if (isFree) lease.take() }
        if (!lease.isHeld) return
        val generation = generationOf(view)
        key(generation) {
            val registry = remember(lease) {
                SaveableStateRegistry(restoredValues = saved[view], canBeSaved = { _ -> true })
            }
            CompositionLocalProvider(LocalSaveableStateRegistry provides registry, content = content)
            DisposableEffect(registry) {
                lease.onSave = { keep(view = view, generation = generation, values = registry.performSave()) }
                onDispose { lease.save() }
            }
        }
    }

    override fun toString(): String = "KeptViews(leases=${leases.size}, saved=${saved.size})"

    private fun generationOf(view: String): Int = generations[view] ?: 0

    private fun keep(view: String, generation: Int, values: Map<String, List<Any?>>) {
        val isKnown = known?.contains(view) ?: true
        val isCurrent = generation == generationOf(view)
        if (isCurrent && isKnown) saved[view] = values
    }
}
