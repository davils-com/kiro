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

package com.davils.kiro.ui.components.resizable

import androidx.compose.runtime.Immutable

private const val TOTAL: Float = 100f

@Immutable
internal data class Conversion(val sign: Float, val available: Float, val step: Float)

internal fun Conversion.percentOf(pixels: Float): Float = sign * pixels / available * TOTAL

internal fun Conversion.pixelsOf(percent: Float): Float = sign * percent / TOTAL * available
