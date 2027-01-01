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

package com.davils.kiro.application.testing.architecture.internal

import com.davils.kiro.application.testing.architecture.ArchitectureViolation

internal class WritingRules(private val writers: Set<String>) : ArchitectureRule {
    override fun check(found: CompiledClass): List<ArchitectureViolation> {
        val isNamed = found.place in writers
        val problem = PAST.takeIf { found.isWriting && !isNamed }
        return listOfNotNull(problem?.let(found::violation))
    }

    fun unused(found: List<CompiledClass>): List<ArchitectureViolation> {
        val writing = found.filter { known -> known.isWriting }.map { known -> known.place }
        return (writers - writing.toSet()).map { place -> ArchitectureViolation(place = place, problem = IDLE) }
    }

    private companion object {
        const val PAST: String = "writes a file by itself, and what an application keeps goes through konfig"
        const val IDLE: String = "is named as a writer and writes no file"
    }
}
