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
package com.davils.kiro.application.addon.secret.audit.internal

internal class AuditAnchor(val start: String?, val seal: String?, val told: String? = null) {
    val last: String? get() = seal ?: start

    val seals: Set<String> get() = setOfNotNull(seal, told)

    fun with(told: String?): AuditAnchor = AuditAnchor(start = start, seal = seal, told = told)
}
