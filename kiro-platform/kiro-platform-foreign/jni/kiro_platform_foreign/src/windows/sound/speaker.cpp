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

#include "speaker.h"

#include "endpoints.h"

#include <cstring>
#include <ks.h>
#include <ksmedia.h>

namespace kiro::sound {

namespace {

constexpr REFERENCE_TIME LATENCY = 2'000'000;
constexpr DWORD CONVERTING = AUDCLNT_STREAMFLAGS_AUTOCONVERTPCM | AUDCLNT_STREAMFLAGS_SRC_DEFAULT_QUALITY;
constexpr WORD BITS = 32;
constexpr WORD EXTRA = sizeof(WAVEFORMATEXTENSIBLE) - sizeof(WAVEFORMATEX);

WAVEFORMATEXTENSIBLE shapeOf(const Layout& layout) {
    auto const frame = static_cast<WORD>(layout.channels * sizeof(float));
    return {
        .Format =
            {
                .wFormatTag = WAVE_FORMAT_EXTENSIBLE,
                .nChannels = layout.channels,
                .nSamplesPerSec = layout.rate,
                .nAvgBytesPerSec = layout.rate * frame,
                .nBlockAlign = frame,
                .wBitsPerSample = BITS,
                .cbSize = EXTRA,
            },
        .Samples = {.wValidBitsPerSample = BITS},
        .dwChannelMask = layout.places,
        .SubFormat = KSDATAFORMAT_SUBTYPE_IEEE_FLOAT,
    };
}

}

Speaker::Speaker(const std::optional<std::wstring>& endpoint, const Layout& layout) : channels(layout.channels) {
    must(channels > 0 ? S_OK : E_INVALIDARG);
    must(endpointOf(endpoint)->Activate(__uuidof(IAudioClient), CLSCTX_ALL, nullptr, &client));
    WAVEFORMATEXTENSIBLE const shape = shapeOf(layout);
    must(client->Initialize(AUDCLNT_SHAREMODE_SHARED, CONVERTING, LATENCY, 0, &shape.Format, nullptr));
    must(client->GetBufferSize(&frames));
    must(client->GetService(IID_PPV_ARGS(&renderer)));
}

UINT32 Speaker::size() const {
    return frames;
}

UINT32 Speaker::waiting() const {
    UINT32 left = 0;
    must(client->GetCurrentPadding(&left));
    return left;
}

void Speaker::start() const {
    must(client->Start());
}

void Speaker::stop() const {
    must(client->Stop());
}

void Speaker::discard() const {
    must(client->Reset());
}

void Speaker::put(std::span<const float> samples) const {
    auto const count = static_cast<UINT32>(samples.size() / channels);
    if (count == 0) {
        return;
    }
    BYTE* data = nullptr;
    must(renderer->GetBuffer(count, &data));
    std::memcpy(data, samples.data(), std::size_t{count} * channels * sizeof(float));
    must(renderer->ReleaseBuffer(count, 0));
}

}
