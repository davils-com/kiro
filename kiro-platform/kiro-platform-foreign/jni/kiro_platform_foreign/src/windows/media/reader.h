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

#pragma once

#include "base/com.h"
#include "sample.h"

#include <cstdint>
#include <memory>
#include <mfapi.h>
#include <mfidl.h>
#include <mfreadwrite.h>
#include <mutex>
#include <optional>
#include <string>
#include <vector>

namespace kiro::media {

enum class Kind : std::uint8_t { SOUND, FILM };

struct Shape {
    UINT32 width = 0;
    UINT32 height = 0;
    UINT32 across = 0;
    UINT32 down = 0;
    UINT32 frames = 0;
    UINT32 seconds = 0;
    UINT32 codec = 0;
    UINT32 degrees = 0;
};

struct Pictures {
    UINT32 width = 0;
    UINT32 height = 0;
    INT32 stride = 0;

    [[nodiscard]] friend bool operator==(const Pictures&, const Pictures&) = default;
};

struct Sound {
    UINT32 rate = 0;
    UINT32 channels = 0;

    [[nodiscard]] friend bool operator==(const Sound&, const Sound&) = default;
};

struct Step {
    DWORD flags = 0;
    bool isChanged = false;
    std::int64_t time = 0;
    std::shared_ptr<Sample> sample;
};

[[nodiscard]] bool isReady();

class Reader {
public:
    Reader(IStream* source, const std::optional<std::wstring>& type, Kind kind);

    [[nodiscard]] std::int64_t length() const;
    [[nodiscard]] Shape shape() const;
    [[nodiscard]] Sound listen();
    [[nodiscard]] Pictures watch(UINT32 width, UINT32 height, UINT32 degrees);
    void seek(std::int64_t ticks);
    [[nodiscard]] Step take();

private:
    [[nodiscard]] ComPtr<IMFMediaType> chosen() const;
    [[nodiscard]] UINT32 ownChannels() const;
    [[nodiscard]] HRESULT go(std::int64_t ticks);
    [[nodiscard]] bool isOther(DWORD flags) const;
    [[nodiscard]] Step first();
    [[nodiscard]] Step read();
    void agree(ComPtr<IMFMediaType> type);
    void keepRate() const;
    [[nodiscard]] bool isPlayable(DWORD candidate) const;
    [[nodiscard]] std::vector<DWORD> streamsOf(bool isBackward) const;
    void select(bool isBackward);
    void requireWhole() const;

    Kind kind;
    DWORD stream = 0;
    ComPtr<IMFSourceReader> reader;
    ComPtr<IMFMediaType> wish;
    std::mutex lock;
    std::optional<Step> kept;
    Sound sound;
    Pictures pictures;
    bool isBroken = false;
};

}
