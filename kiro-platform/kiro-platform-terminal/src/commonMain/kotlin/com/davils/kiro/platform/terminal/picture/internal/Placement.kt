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

package com.davils.kiro.platform.terminal.picture.internal

import com.davils.kiro.platform.terminal.picture.PictureCut

internal class Placement(
    val stored: StoredPicture,
    val cut: PictureCut,
    val size: PictureSize,
    val column: Int,
    val number: Long = 0,
    val depth: Int = 0,
    val isCovered: Boolean = false,
) {
    private val era: Int = stored.era

    var isEnded: Boolean = false

    val isShown: Boolean get() = !isEnded && stored.era == era && stored.picture != null
}
