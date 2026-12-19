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

package com.davils.kiro.translation.compiler.launch

import java.nio.file.Path
import kotlin.io.path.writeText

/**
 * Runs the translation compiler; only the Gradle plugin of Kiro calls it, in a process of its own.
 *
 * Every diagnostic goes to the standard error as a line `file:line:column: error: [code] message`, and whether the
 * translations were accepted, as `true` or `false`, to the file the request names for the verdict.
 *
 * @param arguments the path of the file with the request.
 * @since 1.0.0
 */
public fun main(arguments: Array<String>) {
    val request = LaunchRequest.read(Path.of(arguments.single()))
    val compilation = Launcher.run(request)
    compilation.diagnostics.forEach { diagnostic -> System.err.println(diagnostic.render()) }
    request.verdict.writeText("${compilation.isAccepted}")
}
