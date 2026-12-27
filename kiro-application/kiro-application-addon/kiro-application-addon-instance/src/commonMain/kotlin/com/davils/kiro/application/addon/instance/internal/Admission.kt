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

package com.davils.kiro.application.addon.instance.internal

import com.davils.katalog.files.FilePath
import com.davils.kiro.application.addon.instance.ForwardRejection
import com.davils.kiro.application.addon.instance.Limits
import com.davils.kiro.application.core.activation.Activation
import com.davils.kiro.application.core.activation.ActivationSource
import com.davils.kore.core.failure.isolated

private const val AUTHORITY: String = "//"

private const val USER: Char = '@'

private const val SCHEME_END: Char = ':'

private const val FIRST_VISIBLE: Char = '!'

private const val LAST_VISIBLE: Char = '~'

private const val BACKSLASH: Char = '\\'

private val AUTHORITY_ENDS: CharArray = charArrayOf('/', '?', '#')

private val RELATIVE_NAMES: Set<String> = setOf(".", "..")

internal class Admission(private val grammar: Grammar, private val schemes: Set<String>, private val bounds: Bounds) {
    fun forwarded(forward: Forward): Decoded<Activation> {
        val files = forward.files.mapNotNull(::fileOf)
        val isAutostart = forward.arguments.firstOrNull() == Limits.AUTOSTART_ARGUMENT
        val arguments = forward.arguments.drop(1).takeIf { _ -> isAutostart } ?: forward.arguments
        val problem = problemOf(forward = forward, arguments = arguments, files = files)
        if (problem != null) return Decoded.Refused(problem)
        return activationOf(
            source = ActivationSource.Autostart.takeIf { _ -> isAutostart } ?: ActivationSource.Forwarded,
            arguments = arguments,
            files = files,
            links = forward.links,
            token = forward.token,
        )
    }

    fun launched(raw: List<String>): Launch {
        val split = grammar.split(raw)
        val files = split.files.mapNotNull(::fileOf).take(bounds.files)
        val links = split.links.filter { link -> rejectionOf(link) == null }.take(bounds.links)
        val ignored = split.unknown.size + split.files.size - files.size + split.links.size - links.size
        val source = ActivationSource.Autostart.takeIf { _ -> split.isAutostart } ?: ActivationSource.Launch
        val activation = activationOf(source = source, arguments = split.arguments, files = files, links = links)
        return Launch(activation = (activation as? Decoded.Value)?.value, ignored = ignored)
    }

    fun rejectionOf(link: String): ForwardRejection? {
        val scheme = link.substringBefore(delimiter = SCHEME_END, missingDelimiterValue = "")
        val lower = scheme.lowercase()
        val isVisible = link.all { character -> character in FIRST_VISIBLE..LAST_VISIBLE && character != BACKSLASH }
        val isWellFormed = link.length <= Limits.MAX_TEXT_LENGTH &&
            isVisible &&
            isScheme(lower) &&
            !hasUser(link.drop(scheme.length + 1))
        return ForwardRejection.InvalidLink.takeUnless { _ -> isWellFormed }
            ?: ForwardRejection.DisallowedScheme.takeUnless { _ -> lower in schemes }
    }

    private fun problemOf(forward: Forward, arguments: List<String>, files: List<FilePath>): ForwardRejection? {
        val isTooLarge = arguments.size > bounds.arguments ||
            forward.files.size > bounds.files ||
            forward.links.size > bounds.links
        return ForwardRejection.TooLarge.takeIf { _ -> isTooLarge }
            ?: ForwardRejection.UnknownArgument.takeUnless { _ -> grammar.isDeclared(arguments) }
            ?: forward.links.firstNotNullOfOrNull(::rejectionOf)
            ?: ForwardRejection.InvalidFile.takeIf { _ -> files.size != forward.files.size }
    }

    private fun hasUser(rest: String): Boolean {
        val authority = rest.removePrefix(AUTHORITY)
        val isAuthority = rest.startsWith(AUTHORITY)
        val end = authority.indexOfAny(AUTHORITY_ENDS).takeIf { index -> index >= 0 } ?: authority.length
        return isAuthority && USER in authority.substring(startIndex = 0, endIndex = end)
    }

    private fun fileOf(text: String): FilePath? {
        val path = FilePath.parseOrNull(text)
        val isPlain = path != null && path.isAbsolute && path.names.none { name -> name in RELATIVE_NAMES }
        return path.takeIf { _ -> isPlain && text.length <= Limits.MAX_TEXT_LENGTH }
    }

    private fun activationOf(
        source: ActivationSource,
        arguments: List<String>,
        files: List<FilePath>,
        links: List<String>,
        token: String? = null,
    ): Decoded<Activation> {
        val made = isolated {
            Activation(source = source, arguments = arguments, files = files, links = links, token = token)
        }
        val activation = made.getOrNull() ?: return Decoded.Refused(ForwardRejection.TooLarge)
        return Decoded.Value(activation)
    }
}
