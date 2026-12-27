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

package com.davils.kiro.ui.components.menu.fixture

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.rightClick
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.contextmenu.ContextMenu
import com.davils.kiro.ui.components.dropdownmenu.DropdownMenu
import com.davils.kiro.ui.components.menu.MenuScope
import com.davils.kiro.ui.components.menubar.Menubar
import com.davils.kiro.ui.components.text.Text

internal const val HOST: String = "Open the menu"
private const val AREA: String = "area"
private val origin = Offset(x = 4f, y = 4f)

internal enum class MenuHost {
    Dropdown,
    Context,
    Bar,
}

@Composable
internal fun MenuHost.Menu(content: MenuScope.() -> Unit): Unit = when (this) {
    MenuHost.Dropdown -> Dropdown(content)
    MenuHost.Context -> Context(content)
    MenuHost.Bar -> Menubar { menu(label = HOST, content = content) }
}

@Composable
private fun Dropdown(content: MenuScope.() -> Unit) {
    var isOpen by remember { mutableStateOf(false) }
    Box(modifier = Modifier.fillMaxSize()) {
        DropdownMenu(
            expanded = isOpen,
            onExpandedChange = { isWanted -> isOpen = isWanted },
            trigger = { Button(onClick = { isOpen = true }) { Text(HOST) } },
            content = content,
        )
    }
}

@Composable
private fun Context(content: MenuScope.() -> Unit) {
    ContextMenu(menu = content, modifier = Modifier.size(300.dp).testTag(AREA)) { Text(HOST) }
}

@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.open(host: MenuHost) {
    if (host == MenuHost.Context) onNodeWithTag(AREA).performMouseInput { rightClick(origin) }
    if (host != MenuHost.Context) onNodeWithText(HOST).performClick()
    settle()
}
