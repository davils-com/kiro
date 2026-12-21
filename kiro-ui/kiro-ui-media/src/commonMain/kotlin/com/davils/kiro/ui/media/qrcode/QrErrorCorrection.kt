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

package com.davils.kiro.ui.media.qrcode

/**
 * How much of a [QrCode] may be damaged or covered while it can still be read. A higher level makes the code larger
 * for the same text; a code with a center slot should take [High].
 *
 * @since 1.0.0
 */
public enum class QrErrorCorrection {
    /**
     * About 7 % of the code may be lost.
     *
     * @since 1.0.0
     */
    Low,

    /**
     * About 15 % of the code may be lost.
     *
     * @since 1.0.0
     */
    Medium,

    /**
     * About 25 % of the code may be lost.
     *
     * @since 1.0.0
     */
    Quartile,

    /**
     * About 30 % of the code may be lost.
     *
     * @since 1.0.0
     */
    High,
}
