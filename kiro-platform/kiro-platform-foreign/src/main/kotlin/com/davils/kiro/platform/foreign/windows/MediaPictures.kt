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

package com.davils.kiro.platform.foreign.windows

import com.davils.kore.core.annotation.DavilsInternal

/**
 * The format of the decoded pictures of a film, whose pixels are blue, green, red and a byte without a meaning.
 *
 * @property width the width of a picture in pixels.
 * @property height the height of a picture in pixels.
 * @property stride how many bytes lie between two lines, negative when the last line comes first.
 * @since 1.0.0
 */
@DavilsInternal
public class MediaPictures(public val width: Int, public val height: Int, public val stride: Int)
