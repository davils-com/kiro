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
import com.davils.kiro.platform.web.policy.OriginRules
import com.davils.kiro.platform.web.policy.WebPolicy

internal class ContentSecurity(private val policy: WebPolicy, private val isNamingFrames: Boolean = false) {
    private val everyPage: List<String> = listOfNotNull("https:".takeIf { policy.pages.isAnySecure })

    private val pages: List<String> = spelledOf(policy.pages) + everyPage

    private val named: List<String> = (policy.pages.rules.map(::nameOf) + everyPage).distinct()

    private val spelled: List<String> = sourcesOf(spelledOf(policy.resources))

    private val resources: List<String> = sourcesOf(policy.resources.rules.map(::nameOf))

    fun headerOf(origin: WebOrigin): String {
        val isText = origin == WebOrigin.Text
        val sandbox = "sandbox" to TEXT + scripting()
        val frames = named.takeIf { isNamingFrames } ?: listOf("*")
        val rules = rulesOf(own = OWN.takeUnless { isText }.orEmpty(), frames = frames)
        return written(rules + listOfNotNull(sandbox.takeIf { isText }))
    }

    fun guestOf(): String = written(rulesOf(own = emptyList(), frames = named))

    fun frameOf(): String {
        val more = listOf(
            FRAMES to pages + INLINE,
            "form-action" to pages,
            "object-src" to emptyList(),
            "base-uri" to emptyList(),
        )
        return written(contents(own = emptyList(), others = spelled) + more)
    }

    fun hostOf(): String = written(listOf(FRAMES to pages))

    fun scripting(): List<String> = listOfNotNull("allow-scripts".takeIf { policy.isScriptAllowed })

    private fun rulesOf(own: List<String>, frames: List<String>): List<Pair<String, List<String>>> =
        contents(own = own, others = resources) + (FRAMES to frames + own + INLINE)

    private fun contents(own: List<String>, others: List<String>): List<Pair<String, List<String>>> {
        val sources = listOf(own, others, INLINE).flatten()
        val scripts = listOf(WRITTEN, "'unsafe-eval'") + sources
        return listOf(
            "default-src" to sources,
            "style-src" to listOf(WRITTEN) + sources,
            "script-src" to scripts.takeIf { policy.isScriptAllowed }.orEmpty(),
        )
    }

    private fun sourcesOf(names: List<String>): List<String> {
        val sources = names.flatMap { name -> listOf(name, name.replaceFirst(oldValue = "http", newValue = "ws")) }
        return (sources + SECURE.takeIf { policy.resources.isAnySecure }.orEmpty()).distinct()
    }

    private fun spelledOf(rules: OriginRules): List<String> = rules.rules.filter(::isSpelled).map(OriginRule::toString)

    private fun nameOf(rule: OriginRule): String = rule.toString().takeIf { isSpelled(rule) } ?: "${rule.scheme}:"

    private fun isSpelled(rule: OriginRule): Boolean = rule.host.none(UNSPELLED::contains)

    private fun written(rules: List<Pair<String, List<String>>>): String =
        rules.joinToString("; ") { [name, values] -> "$name ${values.ifEmpty { NOTHING }.joinToString(" ")}" }

    private companion object {
        const val WRITTEN: String = "'unsafe-inline'"
        const val FRAMES: String = "frame-src"
        const val UNSPELLED: String = "[_"
        val OWN: List<String> = listOf("'self'")
        val NOTHING: List<String> = listOf("'none'")
        val INLINE: List<String> = listOf("data:", "blob:")
        val SECURE: List<String> = listOf("https:", "wss:")
        val TEXT: List<String> = listOf("allow-downloads", "allow-forms", "allow-modals", "allow-popups")
    }
}
