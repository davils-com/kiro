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

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.gallery.theme
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.ThemeProvider
import com.davils.kiro.ui.effects.reveal.Reveal

@Composable
internal fun RevealDemo() {
    val current = theme
    var isDark by remember { mutableStateOf(false) }
    val shown = remember(current, isDark) {
        val wanted = Theme.dark().takeIf { isDark } ?: Theme.light()
        wanted.copy(motion = current.motion)
    }
    Reveal(key = isDark, modifier = Modifier.artFrame(current, height = 200.dp)) {
        ThemeProvider(theme = shown) { RevealedCard(onSwitch = { isDark = !isDark }) }
    }
}

@Composable
private fun RevealedCard(onSwitch: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().background(theme.colors.surface.canvas).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("The new theme opens where you press.")
        Button(onClick = onSwitch) { Text("Switch the theme") }
    }
}
