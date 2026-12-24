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

package com.davils.kiro.platform.web.drive.internal

import com.davils.kiro.platform.web.address.WebOrigin
import com.davils.kiro.platform.web.policy.OriginRule
import com.davils.kiro.platform.web.policy.WebPolicy

internal class ContentSecurity(private val policy: WebPolicy) {
    private val pages: List<String> =
        policy.pages.rules.map(OriginRule::toString) + listOfNotNull("https:".takeIf { policy.pages.isAnySecure })

    private val resources: List<String> =
        policy.resources.rules.flatMap(::sourcesOf) + SECURE.takeIf { policy.resources.isAnySecure }.orEmpty()

    fun headerOf(origin: WebOrigin): String {
        val isText = origin == WebOrigin.Text
        val sandbox = "sandbox" to TEXT + scripting()
        return written(rulesOf(OWN.takeUnless { isText }.orEmpty()) + listOfNotNull(sandbox.takeIf { isText }))
    }

    fun guestOf(): String = written(rulesOf(emptyList()))

    fun frameOf(): String {
        val more = listOf(
            FRAMES to pages + INLINE,
            "form-action" to pages,
            "object-src" to emptyList(),
            "base-uri" to emptyList(),
        )
        return written(contents(emptyList()) + more)
    }

    fun hostOf(): String = written(listOf(FRAMES to pages))

    fun scripting(): List<String> = listOfNotNull("allow-scripts".takeIf { policy.isScriptAllowed })

    private fun rulesOf(own: List<String>): List<Pair<String, List<String>>> =
        contents(own) + (FRAMES to listOf("*") + own + INLINE)

    private fun contents(own: List<String>): List<Pair<String, List<String>>> {
        val sources = listOf(own, resources, INLINE).flatten()
        val scripts = listOf(WRITTEN, "'unsafe-eval'") + sources
        return listOf(
            "default-src" to sources,
            "style-src" to listOf(WRITTEN) + sources,
            "script-src" to scripts.takeIf { policy.isScriptAllowed }.orEmpty(),
        )
    }

    private fun sourcesOf(rule: OriginRule): List<String> {
        val written = rule.toString()
        return listOf(written, written.replaceFirst(oldValue = "http", newValue = "ws"))
    }

    private fun written(rules: List<Pair<String, List<String>>>): String =
        rules.joinToString("; ") { [name, values] -> "$name ${values.ifEmpty { NOTHING }.joinToString(" ")}" }

    private companion object {
        const val WRITTEN: String = "'unsafe-inline'"
        const val FRAMES: String = "frame-src"
        val OWN: List<String> = listOf("'self'")
        val NOTHING: List<String> = listOf("'none'")
        val INLINE: List<String> = listOf("data:", "blob:")
        val SECURE: List<String> = listOf("https:", "wss:")
        val TEXT: List<String> = listOf("allow-downloads", "allow-forms", "allow-modals", "allow-popups")
    }
}
