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

import java.lang.classfile.Attributes
import java.lang.classfile.ClassFile
import java.lang.classfile.ClassModel
import java.lang.classfile.constantpool.ClassEntry
import java.lang.classfile.constantpool.MemberRefEntry
import java.lang.classfile.constantpool.PoolEntry
import java.lang.classfile.constantpool.Utf8Entry
import java.nio.file.FileSystems
import java.nio.file.Path
import kotlin.io.path.ExperimentalPathApi
import kotlin.io.path.extension
import kotlin.io.path.isDirectory
import kotlin.io.path.readBytes
import kotlin.io.path.toPath
import kotlin.io.path.walk
import kotlin.reflect.KClass

private const val COMPILED: String = "class"

private val DESCRIPTOR: Regex = Regex("L([\\w/$]+)[;<]")

private val STREAMS: List<String> = listOf(
    "write",
    "append",
    "newOutputStream",
    "newBufferedWriter",
    "outputStream",
    "bufferedWriter",
    "printWriter",
)

private val CREATED: List<String> = listOf("<init>")

private val WRITING: Map<String, List<String>> = mapOf(
    "com/davils/katalog/core/" to STREAMS,
    "java/nio/file/Files" to STREAMS,
    "kotlin/io/path/PathsKt" to STREAMS,
    "kotlin/io/FilesKt" to STREAMS,
    "java/io/FileOutputStream" to CREATED,
    "java/io/FileWriter" to CREATED,
    "java/io/RandomAccessFile" to CREATED,
)

internal class CompiledClasses(root: String, private val outside: Set<String>) {
    private val prefix: String = root.replace(oldChar = '.', newChar = '/') + "/"

    fun of(anchor: KClass<*>): List<CompiledClass> {
        val loader = anchor.java.classLoader
        val domain = checkNotNull(anchor.java.protectionDomain.codeSource) { "$anchor has no place on the disk" }
        val place = domain.location.toURI().toPath()
        if (place.isDirectory()) return read(place, loader)
        return FileSystems.newFileSystem(place).use { files -> read(files.getPath("/"), loader) }
    }

    @OptIn(ExperimentalPathApi::class)
    private fun read(directory: Path, loader: ClassLoader): List<CompiledClass> {
        val files = directory.resolve(prefix).walk()
        val classes = files.filter { file -> file.extension == COMPILED }
        return classes.map { file -> compiled(ClassFile.of().parse(file.readBytes()), loader) }.toList()
    }

    private fun compiled(model: ClassModel, loader: ClassLoader): CompiledClass {
        val name = nameOf(model.thisClass())
        val place = placeOf(name)
        val topic = place.substringBeforeLast(delimiter = '.', missingDelimiterValue = "")
        val source = model.findAttribute(Attributes.sourceFile())
        return CompiledClass(
            type = Class.forName(name.replace(oldChar = '/', newChar = '.'), false, loader),
            place = place,
            layer = Layer.of(topic),
            isOutside = outside.any { found -> topic == found || (found.isNotEmpty() && topic.startsWith("$found.")) },
            references = referencesOf(model),
            source = source.map { attribute -> attribute.sourceFile().stringValue() }.orElse(null),
            isWriting = model.constantPool().any(::isWriting),
        )
    }

    private fun referencesOf(model: ClassModel): Set<String> {
        val names = model.constantPool().flatMap(::namesOf)
        val own = names.filter { name -> name.startsWith(prefix) }
        return own.mapTo(mutableSetOf(), ::placeOf)
    }

    private fun namesOf(entry: PoolEntry): List<String> {
        val name = (entry as? ClassEntry)?.let(::nameOf)
        val text = (entry as? Utf8Entry)?.stringValue().orEmpty()
        val described = DESCRIPTOR.findAll(text).map { match -> match.groupValues[1] }
        return described.toList() + listOfNotNull(name)
    }

    private fun isWriting(entry: PoolEntry): Boolean {
        val called = entry as? MemberRefEntry ?: return false
        val owner = called.owner().asInternalName()
        val name = called.name().stringValue()
        return WRITING.any { [place, names] -> owner.startsWith(place) && names.any(name::startsWith) }
    }

    private fun nameOf(entry: ClassEntry): String = entry.asInternalName()

    private fun placeOf(name: String): String {
        val outer = name.substringBefore('$')
        return outer.removePrefix(prefix).replace(oldChar = '/', newChar = '.')
    }
}
