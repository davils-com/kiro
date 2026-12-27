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
#include "base/subscription.h"

#include <cstdint>
#include <functional>
#include <string>
#include <vector>
#include <windows.media.h>

namespace kiro::sound {

struct Song {
    std::wstring title;
    std::wstring artist;
    std::wstring album;
    std::vector<BYTE> cover;
};

struct Status {
    bool isPlaying = false;
    bool hasNext = false;
    bool hasPrevious = false;
    double speed = 1;
};

struct Keys {
    std::function<void(std::int32_t)> onPressed;
    std::function<void(std::int64_t)> onPlaced;
};

class Transport {
public:
    Transport(HWND window, std::wstring app, const Keys& keys);
    Transport(const Transport&) = delete;
    Transport(Transport&&) = delete;
    Transport& operator=(const Transport&) = delete;
    Transport& operator=(Transport&&) = delete;
    ~Transport();

    void enable(const Status& status) const;
    void describe(const Song& song) const;
    void place(std::int64_t length, std::int64_t position) const;
    void clear() const;

private:
    [[nodiscard]] ComPtr<ABI::Windows::Media::ISystemMediaTransportControlsDisplayUpdater> emptied() const;

    std::wstring app;
    ComPtr<ABI::Windows::Media::ISystemMediaTransportControls> controls;
    ComPtr<ABI::Windows::Media::ISystemMediaTransportControls2> timeline;
    Subscription pressed;
    Subscription placed;
};

}
