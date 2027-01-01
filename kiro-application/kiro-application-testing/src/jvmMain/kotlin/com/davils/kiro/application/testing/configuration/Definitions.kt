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

package com.davils.kiro.application.testing.configuration

import com.davils.kiro.application.testing.architecture.internal.CompiledClasses
import com.davils.konfig.core.ConfigDefinition
import java.lang.reflect.Modifier
import kotlin.reflect.KClass

/**
 * Finds every definition of a configuration that a module holds in a top-level value, private ones among them, so that
 * none is left out of its [ConfigurationContract].
 *
 * @param root the package to look in, with everything below it.
 * @param anchor any class of the main code of the module; it tells where the compiled classes are.
 * @return the definitions, by their id.
 * @since 1.0.0
 */
public fun definitionsBelow(root: String, anchor: KClass<*>): List<ConfigDefinition<*>> {
    val classes = CompiledClasses(root = root, outside = emptySet()).of(anchor)
    val definitions = classes.flatMap { found -> definitionsOf(found.type) }
    return definitions.sortedBy { definition -> definition.id }
}

private fun definitionsOf(type: Class<*>): List<ConfigDefinition<*>> {
    val fields = type.declaredFields.filter { field ->
        Modifier.isStatic(field.modifiers) && field.type == ConfigDefinition::class.java
    }
    return fields.map { field ->
        field.isAccessible = true
        field[null] as ConfigDefinition<*>
    }
}
