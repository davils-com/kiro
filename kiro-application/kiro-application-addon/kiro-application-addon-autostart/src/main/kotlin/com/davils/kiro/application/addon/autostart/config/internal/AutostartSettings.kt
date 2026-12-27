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

package com.davils.kiro.application.addon.autostart.config.internal

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal class AutostartSettings(
    @SerialName("enabled")
    val isEnabled: Boolean? = null,
    @SerialName("locked")
    val isLocked: Boolean = false,
    @SerialName("wish")
    val isWished: Boolean? = null,
) {
    private val facts: List<Any?> get() = listOf(isEnabled, isLocked, isWished)

    fun withWish(isNext: Boolean?): AutostartSettings =
        AutostartSettings(isEnabled = isEnabled, isLocked = isLocked, isWished = isNext)

    override fun equals(other: Any?): Boolean = other is AutostartSettings && other.facts == facts

    override fun hashCode(): Int = facts.hashCode()

    override fun toString(): String =
        "AutostartSettings(isSet=${isEnabled != null}, isLocked=$isLocked, hasWish=${isWished != null})"
}
