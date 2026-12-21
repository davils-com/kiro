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

package com.davils.kiro.gallery.demo

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconStyle
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Wifi
import com.davils.kiro.ui.media.qrcode.QrCode
import com.davils.kiro.ui.media.qrcode.QrErrorCorrection
import com.davils.kiro.ui.media.qrcode.qrCodeStyle

@Composable
internal fun QrCodeCenterDemo() {
    val style = qrCodeStyle().copy(moduleRadius = 0.5f, label = { "Join the guest network Atrium" })
    QrCode(
        text = "WIFI:T:WPA;S:Atrium Guests;P:welcome-2026;;",
        errorCorrection = QrErrorCorrection.High,
        style = style,
    ) { Icon(icon = Lucide.Wifi, contentDescription = null, style = IconStyle(size = 24.dp)) }
}
