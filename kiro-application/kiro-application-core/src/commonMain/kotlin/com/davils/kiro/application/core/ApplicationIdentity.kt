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

package com.davils.kiro.application.core

import com.davils.kore.core.identity.UuidV7
import com.davils.kore.core.naming.NameRule
import com.davils.kore.core.naming.nameRule
import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope
import com.davils.kore.core.version.SemanticVersion

/**
 * The identity of an application: its name, its version and the identifier of this instance.
 *
 * Immutable and thread-safe.
 *
 * @property name the name, a lower-case label such as `atlas` or `control-room`.
 * @property instance the identifier of this instance of the application.
 * @since 1.0.0
 */
public class ApplicationIdentity internal constructor(
    public val name: String,
    private val versionText: String,
    public val instance: UuidV7,
) : Validatable {
    private val parsedVersion: SemanticVersion? = versionOf(versionText)

    /**
     * The version of the application, as a semantic version.
     *
     * @since 1.0.0
     */
    public val version: SemanticVersion = parsedVersion ?: PLACEHOLDER_VERSION

    override fun ValidationScope.validate() {
        if (!NAME_RULE.matches(name)) {
            fail(::name, NAME_MESSAGE, ViolationCodes.INVALID_NAME)
        }
        if (parsedVersion != null) return
        fail(::version, VERSION_MESSAGE, ViolationCodes.INVALID_VERSION)
    }

    override fun equals(other: Any?): Boolean {
        if (other !is ApplicationIdentity) return false
        return name == other.name && versionText == other.versionText && instance == other.instance
    }

    override fun hashCode(): Int {
        val named = name.hashCode() * HASH_FACTOR + versionText.hashCode()
        return named * HASH_FACTOR + instance.hashCode()
    }

    override fun toString(): String = "$name@$instance"

    private companion object {
        private const val HASH_FACTOR: Int = 31

        private const val NAME_MESSAGE: String = "must be a lower-case label of at most " +
            "${Limits.MAX_APPLICATION_NAME_LENGTH} characters of letters, digits and single dashes, such as atlas"

        private const val VERSION_MESSAGE: String = "must be a semantic version of at most " +
            "${Limits.MAX_VERSION_LENGTH} characters, such as 1.4.0"

        private val PLACEHOLDER_VERSION: SemanticVersion = SemanticVersion(major = 0, minor = 0, patch = 0)

        private val NAME_RULE: NameRule = nameRule {
            isStrict = true
            maxLength = Limits.MAX_APPLICATION_NAME_LENGTH
            example = "atlas"
        }

        private fun versionOf(text: String): SemanticVersion? {
            if (text.length > Limits.MAX_VERSION_LENGTH) return null
            return SemanticVersion.parseOrNull(text)
        }
    }
}
