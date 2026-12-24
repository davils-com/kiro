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

package com.davils.kiro.ui.web.surface.internal

import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.davils.kiro.platform.web.drive.WebSurface
import com.davils.kiro.platform.web.page.WebPage
import com.davils.kiro.platform.web.view.NativeView
import com.davils.kiro.platform.web.view.PaintedView

@Composable
internal actual fun PageSurface(page: WebPage, look: PageLook, modifier: Modifier) {
    val surface = (page as? WebSurface)?.surface
    val native = surface as? NativeView
    if (native != null) return NativeSurface(view = native, look = look, modifier = modifier)
    val painted = surface as? PaintedView ?: return Spacer(modifier)
    PaintedSurface(view = painted, look = look, modifier = modifier)
}
