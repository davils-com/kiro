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

#include <cstdint>
#include <mfobjects.h>
#include <span>

namespace kiro::media {

class Sample {
public:
    explicit Sample(ComPtr<IMFSample> sample);
    Sample(const Sample&) = delete;
    Sample(Sample&&) = delete;
    Sample& operator=(const Sample&) = delete;
    Sample& operator=(Sample&&) = delete;
    ~Sample();

    [[nodiscard]] std::int64_t duration() const;
    [[nodiscard]] std::span<BYTE> content();

private:
    ComPtr<IMFSample> sample;
    ComPtr<IMFMediaBuffer> buffer;
    std::span<BYTE> lent;
};

}
