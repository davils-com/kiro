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
package com.davils.kiro.application.addon.secret.audit

import com.davils.kore.core.annotation.DavilsDsl
import com.davils.kore.core.dsl.ValidatingBuilder
import com.davils.krypt.core.audit.AuditSink

/**
 * Describes the audit trail of a vault, which is always written to `logs://secrets/audit.log`. It holds what was done,
 * to which secret, when and how it ended, never a value.
 *
 * Not thread-safe: a builder is used only while its block runs.
 *
 * @since 1.0.0
 */
@DavilsDsl
public class AuditBuilder internal constructor() : ValidatingBuilder<AuditConfiguration>() {
    private val sinks: MutableList<AuditSink> = mutableListOf()

    override val subject: String get() = "audit"

    /**
     * Whether an access that cannot be recorded is refused; `false` by default, so that a full disk does not keep the
     * application from its secrets. Either way the log and the health tell it.
     *
     * @since 1.0.0
     */
    public var isRequired: Boolean = false
        set(value) {
            checkOpen()
            field = value
        }

    /**
     * Hands every entry on as well, such as to a system that collects them on another machine. It has five seconds for
     * each.
     *
     * @param sink where the entries go.
     * @since 1.0.0
     */
    public fun sink(sink: AuditSink) {
        checkOpen()
        sinks += sink
    }

    override fun assemble(): AuditConfiguration = AuditConfiguration(isRequired = isRequired, sinks = sinks)
}
