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

@file:OptIn(DavilsInternal::class)

package com.davils.kiro.application.core.internal.plugin

import com.davils.kiro.application.core.plugin.Plugin
import com.davils.kiro.application.core.plugin.PluginLookup
import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableList

internal class Lookup(private val order: List<Plugin<*, *, *>>, private val instances: Instances) : PluginLookup {
    private val members: Set<Plugin<*, *, *>> = order.toSet()

    override val installed: List<String> = order.map { plugin -> plugin.name }.immutableList()

    override val started: List<String>
        get() {
            val running = order.filter { plugin -> plugin in instances }
            return running.map { plugin -> plugin.name }.immutableList()
        }

    override fun isInstalled(plugin: Plugin<*, *, *>): Boolean = plugin in members

    override fun <I : Any> find(plugin: Plugin<*, *, I>): I? = instances.find(plugin)

    override fun toString(): String = "PluginLookup(installed=$installed)"
}
