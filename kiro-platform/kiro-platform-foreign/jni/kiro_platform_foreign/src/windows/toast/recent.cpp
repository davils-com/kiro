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

#include "recent.h"

#include <algorithm>

namespace kiro::toast {

namespace {

constexpr std::size_t LIMIT = 256;

}

void Recent::keep(const std::wstring& tag, std::shared_ptr<Shown> toast) {
    drop(tag);
    Entry oldest;
    std::scoped_lock const guard(lock);
    entries.emplace_back(tag, std::move(toast));
    if (entries.size() > LIMIT) {
        oldest = std::move(entries.front());
        entries.pop_front();
    }
}

void Recent::drop(const std::wstring& tag) {
    Entry dropped;
    std::scoped_lock const guard(lock);
    auto const place = std::ranges::find(entries, tag, &Entry::first);
    if (place != entries.end()) {
        dropped = std::move(*place);
        entries.erase(place);
    }
}

}
