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

package com.davils.kiro.platform.web.engine

import com.davils.kiro.platform.web.drive.internal.DesktopEngines

/**
 * Returns WebKit on macOS, the WebView2 Runtime on Windows and WebKitGTK on Linux.
 *
 * All of them need `--enable-native-access=ALL-UNNAMED` and a desktop. The main thread of macOS shows the pages, so a
 * window of the application has to exist or AWT has to run.
 *
 * @return the engine.
 * @since 1.0.0
 */
public actual fun systemWebEngine(): WebEngine = DesktopEngines.current()
