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

#include "page.h"

#include <cstdint>
#include <memory>

namespace kiro::web {

class Pages {
public:
    [[nodiscard]] static Pages& all();

    [[nodiscard]] std::int64_t open();
    [[nodiscard]] std::shared_ptr<Page> find(std::int64_t id);
    [[nodiscard]] std::optional<Bytes> receive(std::int64_t id);
    void close(std::int64_t id);

private:
    std::mutex lock;
    std::unordered_map<std::int64_t, std::shared_ptr<Page>> pages;
    std::int64_t last = 0;
};

}
