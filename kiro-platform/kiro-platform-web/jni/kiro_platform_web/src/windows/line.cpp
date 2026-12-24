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

#include "line.h"

#include <chrono>

namespace kiro::web {

namespace {

constexpr std::chrono::milliseconds PATIENCE = std::chrono::seconds(2);

bool isDecision(const Bytes& message, std::uint32_t id) {
    Reader reader(message);
    bool const isAnswer = reader.byte() == static_cast<std::uint8_t>(Command::Decided);
    return isAnswer && reader.number() == id;
}

}

Line::Line(Mailbox& inbox, Mailbox& outbox) : inbox(inbox), outbox(outbox) {}

void Line::tell(Writer& event) {
    if (!outbox.push(event.take())) {
        inbox.close();
    }
}

void Line::end() {
    inbox.close();
}

void Line::fail(Failure failure, std::string_view detail) {
    tell(Writer(Event::Failed).byte(static_cast<std::uint8_t>(failure)).words(detail));
}

void Line::ask(std::uint32_t id, Stage stage, std::uint8_t flags, std::string_view address) {
    Writer event(Event::Decide);
    tell(event.number(id).byte(static_cast<std::uint8_t>(stage)).byte(flags).words(address));
}

bool Line::isAllowed(Stage stage, std::uint8_t flags, std::string_view address) {
    std::uint32_t const id = next();
    ask(id, stage, flags, address);
    auto const answer = inbox.find([id](const Bytes& message) { return isDecision(message, id); }, PATIENCE);
    if (!answer) {
        return false;
    }
    Reader reader(*answer);
    static_cast<void>(reader.byte());
    static_cast<void>(reader.number());
    return reader.flag();
}

std::uint32_t Line::next() {
    last += 1;
    return last;
}

}
