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

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.davils.kiro.platform.web.page.WebContent
import com.davils.kiro.ui.code.webpreview.WebPreview
import com.davils.kiro.ui.code.webpreview.rememberWebPreviewState
import com.davils.kiro.ui.web.view.WebView
import com.davils.kiro.ui.web.view.rememberWebViewState
import com.davils.kiro.ui.web.view.webViewStyle

private const val START: String = "http://localhost:5173/"

private const val PAGE: String = """<!doctype html>
<html lang="en">
<title>Preview</title>
<body style="margin: 24px; font: 16px system-ui; background: #fff; color: #1b1f24">
<h1>%name%</h1>
<p>Drawn by the web engine of the system.</p>
</body>
</html>"""

private fun pageOf(url: String): String {
    val name = url.substringAfterLast('/').filter(Char::isLetterOrDigit)
    return PAGE.replace(oldValue = "%name%", newValue = name.ifEmpty { "Start" })
}

@Composable
internal fun WebPreviewWebViewDemo() {
    WebPreview(state = rememberWebPreviewState(initialUrl = START), modifier = Modifier.width(560.dp)) { url ->
        val page = rememberWebViewState()
        LaunchedEffect(page, url) { page.load(WebContent.Text(pageOf(url))) }
        WebView(state = page, modifier = Modifier.fillMaxSize(), style = webViewStyle().copy(border = null))
    }
}
