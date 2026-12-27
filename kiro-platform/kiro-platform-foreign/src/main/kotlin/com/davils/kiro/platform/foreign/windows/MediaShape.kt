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
 * How the pictures of a film lie in its file, before they are decoded.
 *
 * @property width the width of a picture in pixels.
 * @property height the height of a picture in pixels.
 * @property across the width of a pixel compared with [down], or `0` when the file does not tell it.
 * @property down the height of a pixel compared with [across], or `0` when the file does not tell it.
 * @property frames how many pictures come in [seconds], or `0` when the file does not tell it.
 * @property seconds how long [frames] take, or `0` when the file does not tell it.
 * @property codec the four letters of the codec, the first one in the lowest byte.
 * @property degrees how far the pictures are turned counterclockwise.
 * @since 1.0.0
 */
@DavilsInternal
public class MediaShape(
    public val width: Int,
    public val height: Int,
    public val across: Int,
    public val down: Int,
    public val frames: Int,
    public val seconds: Int,
    public val codec: Int,
    public val degrees: Int,
)
