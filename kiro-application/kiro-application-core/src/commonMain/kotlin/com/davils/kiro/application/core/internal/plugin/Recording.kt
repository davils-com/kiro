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

package com.davils.kiro.application.core.internal.plugin

import com.davils.kiro.application.core.ApplicationIdentity
import com.davils.kiro.application.core.plugin.ContributionKey
import com.davils.kiro.application.core.plugin.Contributions
import com.davils.kiro.application.core.plugin.Dependency
import com.davils.kiro.application.core.plugin.Pipeline
import com.davils.kiro.application.core.plugin.Plugin
import com.davils.kiro.application.core.plugin.PluginSetup
import com.davils.knot.shutdown.ShutdownPlanBuilder
import com.davils.kore.core.validation.Validatable

internal class Recording<C : Validatable, I : Any>(
    override val configuration: C,
    override val identity: ApplicationIdentity,
    private val board: ContributionBoard,
) : PluginSetup<C, I> {
    val needs: MutableList<Need> = mutableListOf()
    val shutdowns: MutableList<ShutdownPlanBuilder<*>.(I) -> Unit> = mutableListOf()
    val starts: MutableList<suspend Pipeline.() -> I> = mutableListOf()
    val afterStarts: MutableList<suspend Pipeline.() -> Unit> = mutableListOf()
    val overflowing: MutableList<String> = mutableListOf()

    override fun <D : Any> requires(plugin: Plugin<*, *, D>): Dependency<D> {
        val slot = Slot<D>(plugin.name)
        needs += Need(plugin = plugin, isOptional = false) { instances -> slot.fill(instances.require(plugin)) }
        return slot
    }

    override fun <D : Any> optional(plugin: Plugin<*, *, D>): Dependency<D?> {
        val slot = Slot<D?>(plugin.name)
        needs += Need(plugin = plugin, isOptional = true) { instances -> slot.fill(instances.find(plugin)) }
        return slot
    }

    override fun <T : Any> contribute(key: ContributionKey<T>, contribution: T) {
        val isAdded = board.add(key, contribution)
        if (isAdded || key.name in overflowing) return
        overflowing += key.name
    }

    override fun <T : Any> collect(key: ContributionKey<T>): Contributions<T> = board.view(key)

    override fun shutdown(block: ShutdownPlanBuilder<*>.(instance: I) -> Unit) {
        shutdowns += block
    }

    override fun start(block: suspend Pipeline.() -> I) {
        starts += block
    }

    override fun started(block: suspend Pipeline.() -> Unit) {
        afterStarts += block
    }
}
