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

internal object ContentFilter {
    private const val NAME: String = "[a-z0-9._-]+"
    private const val SPECIAL: String = ".[]()*+?^$|{}\\"
    private const val PASS: String = "ignore-previous-rules"
    private const val DOCUMENT: String = """"resource-type":["document"]"""

    private val inline: List<String> = listOf("^data:", "^blob:", "^about:")
    private val secure: List<String> = listOf("^https://", "^wss://")
    private val own: List<String> = listOf(WebOrigin.Application, WebOrigin.Text).map { origin -> "^$origin/" }

    fun of(policy: WebPolicy): String {
        val files = own.map { pattern -> "${triggerOf(pattern)},${topOf(pattern)}" }
        val pages = allowedBy(policy.pages).map { pattern -> "${triggerOf(pattern)},$DOCUMENT" }
        val resources = (inline + allowedBy(policy.resources)).map(::triggerOf)
        val triggers = listOf(files, pages, resources).flatten()
        val exceptions = triggers.map { trigger -> rule(trigger = trigger, action = PASS) }
        val entries = listOf(rule(trigger = triggerOf(".*"), action = "block")) + exceptions
        return entries.joinToString(separator = ",", prefix = "[", postfix = "]")
    }

    private fun allowedBy(rules: OriginRules): List<String> =
        rules.rules.flatMap(::patternsOf) + secure.takeIf { rules.isAnySecure }.orEmpty()

    private fun patternsOf(rule: OriginRule): List<String> {
        val socket = mapOf("https" to "wss", "http" to "ws")[rule.scheme]
        val end = rule.port?.let { port -> ":$port/" } ?: "/"
        val host = NAME.takeIf { rule.isWide }.orEmpty() + escaped(".".takeIf { rule.isWide }.orEmpty() + rule.host)
        return listOfNotNull(rule.scheme, socket).map { scheme -> "^$scheme://$host$end" }
    }

    private fun escaped(host: String): String = host.asIterable().joinToString("") { letter ->
        "\\".takeIf { letter in SPECIAL }.orEmpty() + letter
    }

    private fun triggerOf(pattern: String): String = """"url-filter":${ScriptText.quoted(pattern)}"""

    private fun topOf(pattern: String): String = """"if-top-url":[${ScriptText.quoted(pattern)}]"""

    private fun rule(trigger: String, action: String): String = """{"trigger":{$trigger},"action":{"type":"$action"}}"""
}
