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

package com.davils.kiro.application.gradle.fixture

import com.davils.katalog.files.Disk
import com.davils.katalog.files.DiskDirectory
import com.davils.katalog.files.Entry
import com.davils.katalog.files.FilePath
import com.davils.katalog.files.copy
import com.davils.katalog.files.create
import com.davils.katalog.files.ensureDirectory
import com.davils.katalog.files.exists
import com.davils.katalog.files.infoOrNull
import com.davils.katalog.files.readText
import com.davils.katalog.files.toNioPath
import com.davils.katalog.files.walk
import com.davils.katalog.files.write
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import org.gradle.testkit.runner.BuildResult
import org.gradle.testkit.runner.GradleRunner
import org.gradle.testkit.runner.TaskOutcome
import java.io.File
import java.io.StringReader
import java.util.Properties
import kotlin.uuid.Uuid

private const val FIXTURE: String = "/com/davils/kiro/application/gradle/fixture/"

private const val SEPARATOR: String = "/"

private const val BACKSLASH: String = "\\"

private const val CLASSPATHS: String = "kiro.test.classpaths"

private fun diskOn(dispatcher: CoroutineDispatcher = Dispatchers.IO): Disk = Disk(dispatcher)

private val disk: Disk = diskOn()

private suspend fun folderOf(name: String): DiskDirectory {
    val folder = disk.temp.directory("$name-${Uuid.random()}")
    folder.create { ownerOnly() }
    return folder
}

private suspend fun loadClasspaths(): Properties {
    val location = System.getProperty(CLASSPATHS) ?: error("The system property $CLASSPATHS is missing")
    val properties = Properties()
    val text = disk.file(location).readText()
    StringReader(text).use { reader -> properties.load(reader) }
    return properties
}

private suspend fun classpathOf(property: String): List<File> {
    val classpaths = loadClasspaths()
    val value = classpaths.getProperty(property).orEmpty()
    val entries = value.split(File.pathSeparator)
    return entries.filter(String::isNotEmpty).map(::File)
}

private fun portable(path: String): String = path.replace(oldValue = BACKSLASH, newValue = SEPARATOR)

internal fun fixture(name: String): String {
    val stream = Consumer::class.java.getResourceAsStream(FIXTURE + name)
    val bytes = stream?.use { found -> found.readAllBytes() } ?: error("The fixture $name is missing")
    return String(bytes, Charsets.UTF_8)
}

internal class Consumer private constructor(
    private val directory: DiskDirectory,
    private val cache: DiskDirectory,
    private val isInProcess: Boolean,
) {
    suspend fun write(path: String, content: String) {
        directory.file(path).write(content) { createParents() }
    }

    suspend fun read(path: String): String = directory.file(path).readText()

    suspend fun exists(path: String): Boolean = directory.file(path).exists()

    suspend fun files(path: String): List<String> {
        val folder = directory.directory(path)
        if (folder.infoOrNull()?.isDirectory != true) return emptyList()
        val found = folder.walk().filter { entry -> entry.info.isFile }
        val names = found.map { entry -> entry.relativePath.names.joinToString(SEPARATOR) }.toList()
        return names.sorted()
    }

    suspend fun build(vararg arguments: String): BuildResult = runner(arguments.toList()).build()

    suspend fun fail(vararg arguments: String): BuildResult = runner(arguments.toList()).buildAndFail()

    suspend fun copy(): Consumer {
        val target = folderOf("kiro-consumer")
        val kept = directory.walk { exclude("build", ".gradle", ".kotlin") }
        kept.collect { found -> copyTo(source = found.entry, target = target.path.resolve(found.relativePath)) }
        return prepared(directory = target, cache = cache, isInProcess = isInProcess)
    }

    private suspend fun copyTo(source: Entry, target: FilePath) {
        if (source is DiskDirectory) {
            val _ = disk.ensureDirectory(target)
            return
        }
        disk.copy(from = source.path, to = target)
    }

    private suspend fun runner(arguments: List<String>): GradleRunner {
        val runner = GradleRunner.create()
        runner.withProjectDir(directory.path.toNioPath().toFile())
        runner.withPluginClasspath(classpathOf("kiro.test.plugin"))
        runner.withDebug(isInProcess)
        return runner.withArguments(arguments + "--stacktrace")
    }

    private suspend fun properties(): String {
        val lines = listOf(
            "kotlin.stdlib.default.dependency=false",
            "kotlin.daemon.jvmargs=-Xmx1g",
            "kiroCache=${portable("${cache.path}")}",
            "kiroCompiler=${property("kiro.test.compiler")}",
            "kiroJvm=${property("kiro.test.jvm")}",
            "kiroWasm=${property("kiro.test.wasm")}",
        )
        return lines.joinToString(separator = "\n", postfix = "\n")
    }

    private suspend fun property(name: String): String {
        val paths = classpathOf(name).map { file -> portable(file.path) }
        return paths.joinToString(File.pathSeparator)
    }

    companion object {
        suspend fun create(isInProcess: Boolean = true): Consumer = prepared(
            directory = folderOf("kiro-consumer"),
            cache = folderOf("kiro-cache"),
            isInProcess = isInProcess,
        )

        private suspend fun prepared(directory: DiskDirectory, cache: DiskDirectory, isInProcess: Boolean): Consumer {
            val consumer = Consumer(directory = directory, cache = cache, isInProcess = isInProcess)
            consumer.write(path = "settings.gradle", content = fixture("settings.gradle"))
            consumer.write(path = "gradle.properties", content = consumer.properties())
            return consumer
        }
    }
}

internal fun BuildResult.outcomeOf(path: String): TaskOutcome? = task(path)?.outcome
