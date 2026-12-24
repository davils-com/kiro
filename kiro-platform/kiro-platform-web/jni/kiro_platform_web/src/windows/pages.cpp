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

#include "pages.h"

namespace kiro::web {

Pages& Pages::all() {
    static Pages known;
    return known;
}

std::int64_t Pages::open() {
    auto const page = std::make_shared<Page>();
    page->start();
    std::scoped_lock const guard(lock);
    last += 1;
    pages.emplace(last, page);
    return last;
}

std::shared_ptr<Page> Pages::find(std::int64_t id) {
    std::scoped_lock const guard(lock);
    auto const place = pages.find(id);
    return place == pages.end() ? nullptr : place->second;
}

std::optional<Bytes> Pages::receive(std::int64_t id) {
    auto const page = find(id);
    auto message = page ? page->receive() : std::nullopt;
    if (!message) {
        std::scoped_lock const guard(lock);
        pages.erase(id);
    }
    return message;
}

void Pages::close(std::int64_t id) {
    if (auto const page = find(id)) {
        page->close();
    }
}

}
