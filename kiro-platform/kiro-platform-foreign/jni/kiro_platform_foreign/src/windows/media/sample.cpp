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

#include "sample.h"

#include <utility>

namespace kiro::media {

namespace {

constexpr std::int64_t UNKNOWN = -1;

}

Sample::Sample(ComPtr<IMFSample> sample) : sample(std::move(sample)) {}

Sample::~Sample() {
    if (buffer) {
        buffer->Unlock();
    }
}

std::int64_t Sample::duration() const {
    LONGLONG ticks = 0;
    return SUCCEEDED(sample->GetSampleDuration(&ticks)) ? ticks : UNKNOWN;
}

std::span<BYTE> Sample::content() {
    if (!buffer) {
        ComPtr<IMFMediaBuffer> whole;
        must(sample->ConvertToContiguousBuffer(&whole));
        BYTE* data = nullptr;
        DWORD size = 0;
        must(whole->Lock(&data, nullptr, &size));
        buffer = std::move(whole);
        lent = std::span(data, size);
    }
    return lent;
}

}
