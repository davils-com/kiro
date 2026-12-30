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

package com.davils.kiro.application.addon.navigation.workspace.area

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceView
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceViewState
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.empty.Empty
import com.davils.kiro.ui.components.empty.EmptyContent
import com.davils.kiro.ui.components.empty.EmptyDescription
import com.davils.kiro.ui.components.empty.EmptyHeader
import com.davils.kiro.ui.components.empty.EmptyMedia
import com.davils.kiro.ui.components.empty.EmptyMediaVariant
import com.davils.kiro.ui.components.empty.EmptyTitle
import com.davils.kiro.ui.components.spinner.Spinner
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.icons.Icon
import kotlinx.coroutines.delay

/**
 * What a view of a workspace shows in place of its pages: a spinner while they are loaded, and otherwise what is wrong,
 * with a button that loads the view again if it was refused or failed. A view with pages, or a closed one, shows
 * nothing here.
 *
 * @param view the view.
 * @param onReload loads the view again, such as with `Workspace.reload`.
 * @param modifier the modifier of the placeholder.
 * @param style the look and the texts of the placeholder.
 * @since 1.0.0
 */
@Composable
public fun ViewPlaceholder(
    view: WorkspaceView,
    onReload: () -> Unit,
    modifier: Modifier = Modifier,
    style: ViewPlaceholderStyle = viewPlaceholderStyle(),
) {
    val state by view.state.collectAsState()
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when (state) {
            is WorkspaceViewState.Waiting -> {
                Loading(style)
            }

            WorkspaceViewState.Missing -> {
                Notice(notice = style.missing, style = style, onReload = null)
            }

            is WorkspaceViewState.Refused -> {
                Notice(notice = style.refused, style = style, onReload = onReload)
            }

            is WorkspaceViewState.Failed -> {
                Notice(notice = style.failed, style = style, onReload = onReload)
            }

            is WorkspaceViewState.Open, WorkspaceViewState.Closed -> {}
        }
    }
}

@Composable
private fun Loading(style: ViewPlaceholderStyle) {
    var isShown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(style.loadingDelay)
        isShown = true
    }
    if (isShown) Spinner(contentDescription = style.loadingLabel, style = style.loading)
}

@Composable
private fun Notice(notice: ViewNotice, style: ViewPlaceholderStyle, onReload: (() -> Unit)?) {
    Empty(style = style.empty) {
        EmptyHeader {
            notice.icon?.let { icon ->
                EmptyMedia(variant = EmptyMediaVariant.Icon) { Icon(icon = icon, contentDescription = null) }
            }
            EmptyTitle(notice.title)
            EmptyDescription(notice.description)
        }
        onReload?.let { reload ->
            EmptyContent {
                Button(onClick = reload, variant = style.reloadVariant) { Text(style.reloadLabel) }
            }
        }
    }
}
