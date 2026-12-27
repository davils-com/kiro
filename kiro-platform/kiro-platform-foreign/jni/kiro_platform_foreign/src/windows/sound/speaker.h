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

#include <audioclient.h>
#include <optional>
#include <span>
#include <string>

namespace kiro::sound {

struct Layout {
    DWORD rate = 0;
    WORD channels = 0;
    DWORD places = 0;
};

class Speaker {
public:
    Speaker(const std::optional<std::wstring>& endpoint, const Layout& layout);

    [[nodiscard]] UINT32 size() const;
    [[nodiscard]] UINT32 waiting() const;
    void start() const;
    void stop() const;
    void discard() const;
    void put(std::span<const float> samples) const;

private:
    WORD channels;
    UINT32 frames = 0;
    ComPtr<IAudioClient> client;
    ComPtr<IAudioRenderClient> renderer;
};

}
