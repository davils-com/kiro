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

package com.davils.kiro.ui.media.fixture

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.media.comparison.ComparisonStyles
import com.davils.kiro.ui.media.imagecropper.ImageCropperStyles
import com.davils.kiro.ui.media.imagezoom.ImageZoomStyles
import com.davils.kiro.ui.media.qrcode.QrCodeStyles
import com.davils.kiro.ui.media.signaturepad.Signature
import com.davils.kiro.ui.media.signaturepad.SignaturePadStyles
import com.davils.kiro.ui.media.signaturepad.SignatureStroke
import com.davils.kiro.ui.media.videoplayer.VideoAction
import com.davils.kiro.ui.media.videoplayer.VideoPlayerStyles
import kotlin.time.Duration.Companion.seconds

internal fun mediaSamples(): List<ValueSample> {
    val theme = Theme.light()
    val comparison = ComparisonStyles.Default.resolve(theme)
    val qrCode = QrCodeStyles.Default.resolve(theme)
    val zoom = ImageZoomStyles.Default.resolve(theme)
    val pad = SignaturePadStyles.Default.resolve(theme)
    val cropper = ImageCropperStyles.Default.resolve(theme)
    val video = VideoPlayerStyles.Default.resolve(theme)
    val stroke = SignatureStroke(points = listOf(Offset.Zero))
    val signature = Signature(strokes = listOf(stroke))
    return listOf(
        ValueSample(
            name = "ComparisonStyle",
            value = comparison,
            copy = comparison.copy(),
            changed = comparison.copy(handleSize = 1.dp),
        ),
        ValueSample(name = "QrCodeStyle", value = qrCode, copy = qrCode.copy(), changed = qrCode.copy(size = 1.dp)),
        ValueSample(name = "ImageZoomStyle", value = zoom, copy = zoom.copy(), changed = zoom.copy(margin = 1.dp)),
        ValueSample(name = "SignaturePadStyle", value = pad, copy = pad.copy(), changed = pad.copy(gap = 1.dp)),
        ValueSample(
            name = "ImageCropperStyle",
            value = cropper,
            copy = cropper.copy(),
            changed = cropper.copy(minSize = 1.dp),
        ),
        ValueSample(name = "VideoPlayerStyle", value = video, copy = video.copy(), changed = video.copy(gap = 1.dp)),
        ValueSample(
            name = "Seek",
            value = VideoAction.Seek(1.seconds),
            copy = VideoAction.Seek(1.seconds),
            changed = VideoAction.Seek(2.seconds),
        ),
        ValueSample(
            name = "Volume",
            value = VideoAction.Volume(1f),
            copy = VideoAction.Volume(1f),
            changed = VideoAction.Volume(0f),
        ),
        ValueSample(
            name = "Speed",
            value = VideoAction.Speed(1f),
            copy = VideoAction.Speed(1f),
            changed = VideoAction.Speed(2f),
        ),
        ValueSample(
            name = "SignatureStroke",
            value = stroke,
            copy = stroke.copy(),
            changed = stroke.copy(points = emptyList()),
        ),
        ValueSample(
            name = "Signature",
            value = signature,
            copy = signature.copy(),
            changed = signature.copy(typedName = "Ada"),
        ),
    )
}
