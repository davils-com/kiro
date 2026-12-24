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

package com.davils.kiro.platform.web.address.internal

internal object Ports {
    private const val HIGHEST: Int = 65_535
    private const val SECURE: Int = 443
    private const val INSECURE: Int = 80
    private const val DIGITS: Int = 5

    private val usual: Map<String, Int> = mapOf("https" to SECURE, "http" to INSECURE)

    fun usual(scheme: String): Int = usual[scheme] ?: 0

    fun portOf(scheme: String, rest: String): Int? {
        if (rest.isEmpty()) return usual(scheme)
        val digits = rest.drop(1)
        val isNumber = rest.first() == ':' && digits.length in 1..DIGITS && digits.all { digit -> digit in '0'..'9' }
        val number = digits.takeIf { isNumber }?.toInt() ?: 0
        return number.takeIf { found -> found in 1..HIGHEST }
    }
}
