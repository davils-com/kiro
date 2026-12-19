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

package com.davils.kiro.gradle.language

import org.gradle.api.DefaultTask
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.TaskAction
import org.gradle.work.DisableCachingByDefault
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration

private const val SUCCESS: Int = 200

private const val LARGEST_REGISTRY: Int = 8 * 1024 * 1024

private val patience: Duration = Duration.ofSeconds(60)

@DisableCachingByDefault(because = "It asks IANA for the current registry")
public abstract class UpdateLanguageData : DefaultTask() {
    @get:Input
    public abstract val address: Property<String>

    @get:Internal
    public abstract val registry: RegularFileProperty

    init {
        group = "kiro"
        description = "Takes over the current registry of language subtags of IANA and shows what changed."
        outputs.upToDateWhen { false }
    }

    @TaskAction
    public fun update() {
        val file = registry.get().asFile
        val offered = SubtagRegistryText(loaded())
        val update = RegistryUpdate(current = SubtagRegistryText(file.readText()), offered = offered)
        update.verify()
        if (update.isNewer) file.writeText(offered.text)
        logger.lifecycle(update.summary())
    }

    private fun loaded(): String {
        val source = URI(address.get())
        require(source.scheme == "https") { "The registry is loaded over HTTPS only: $source" }
        val client = HttpClient.newBuilder().connectTimeout(patience).followRedirects(HttpClient.Redirect.NEVER).build()
        val request = HttpRequest.newBuilder(source).timeout(patience).build()
        val bytes = client.use { open ->
            val response = open.send(request, HttpResponse.BodyHandlers.ofInputStream())
            val body = response.body().use { stream -> stream.readNBytes(LARGEST_REGISTRY + 1) }
            check(response.statusCode() == SUCCESS) { "IANA answered with ${response.statusCode()}" }
            body
        }
        check(bytes.size <= LARGEST_REGISTRY) { "The registry is larger than Kiro reads" }
        return bytes.decodeToString(throwOnInvalidSequence = true)
    }
}
