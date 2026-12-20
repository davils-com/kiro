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
@file:OptIn(DavilsInternal::class)

package com.davils.kiro.application.addon.secret.audit

import com.davils.kore.core.annotation.DavilsInternal
import com.davils.kore.core.collection.immutableList
import com.davils.kore.core.validation.Validatable
import com.davils.kore.core.validation.ValidationScope
import com.davils.krypt.core.audit.AuditSink

/**
 * The validated description of the audit trail.
 *
 * Immutable and thread-safe.
 *
 * @property isRequired whether an access that cannot be recorded is refused.
 * @param sinks where the entries go as well.
 * @since 1.0.0
 */
public class AuditConfiguration internal constructor(public val isRequired: Boolean, sinks: List<AuditSink>) :
    Validatable {
    internal val sinks: List<AuditSink> = sinks.immutableList()

    override fun ValidationScope.validate(): Unit = Unit

    /**
     * Shows the settings.
     *
     * @return the configuration as text.
     * @since 1.0.0
     */
    override fun toString(): String = "AuditConfiguration(isRequired=$isRequired, sinks=${sinks.size})"
}
