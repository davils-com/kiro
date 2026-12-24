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

#include "places.h"

namespace kiro::web {

Places& Places::all() {
    static Places every;
    return every;
}

void Places::enter(const std::filesystem::path& place) {
    std::scoped_lock const guard(lock);
    known[place] += 1;
}

void Places::leave(const std::filesystem::path& place) {
    std::scoped_lock const guard(lock);
    auto const found = known.find(place);
    if (found == known.end()) {
        return;
    }
    found->second -= 1;
    if (found->second == 0) {
        known.erase(found);
    }
}

bool Places::has(const std::filesystem::path& place) {
    std::scoped_lock const guard(lock);
    return known.contains(place);
}

}
