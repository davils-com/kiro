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

package com.davils.kiro.platform.audio.session

/**
 * Returns the media controls of the operating system: Now Playing on macOS, the System Media Transport Controls on
 * Windows, MPRIS on Linux and the Media Session of a browser.
 *
 * macOS and Windows need `--enable-native-access`. A browser decides itself when it shows a page, and most show one
 * only while it plays through a media element.
 *
 * @return the controls.
 * @since 1.0.0
 */
public expect fun systemMediaControls(): MediaControls
