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

#ifndef KIRO_WEB_MESSAGE_H
#define KIRO_WEB_MESSAGE_H

#include <glib.h>

#define MESSAGE_LARGEST ((gsize)4 * 1024 * 1024)
#define MESSAGE_LARGEST_COMMAND ((gsize)8 * 1024 * 1024)
#define MESSAGE_LARGEST_FILE ((gsize)65 * 1024 * 1024)
#define MESSAGE_HEADER ((gsize)5)
#define MESSAGE_ROOM ((gsize)64)

typedef enum Command {
    COMMAND_OPEN = 1,
    COMMAND_LOAD = 2,
    COMMAND_RELOAD = 3,
    COMMAND_STOP = 4,
    COMMAND_MOVE = 5,
    COMMAND_ZOOM = 6,
    COMMAND_PRINT = 7,
    COMMAND_SEND = 8,
    COMMAND_EVALUATE = 9,
    COMMAND_FIND = 10,
    COMMAND_RESIZE = 11,
    COMMAND_SHOW = 12,
    COMMAND_READ = 13,
    COMMAND_POINT = 14,
    COMMAND_SCROLL = 15,
    COMMAND_TYPE = 16,
    COMMAND_COMPOSE = 17,
    COMMAND_WRITE = 18,
    COMMAND_FOCUS = 19,
    COMMAND_DECIDED = 20,
    COMMAND_ANSWERED = 21,
    COMMAND_SERVED = 22,
    COMMAND_GRANTED = 23,
    COMMAND_CHOSEN = 24,
} Command;

typedef enum Event {
    EVENT_READY = 1,
    EVENT_MOVED = 2,
    EVENT_LOADED = 3,
    EVENT_TITLED = 4,
    EVENT_PROGRESSED = 5,
    EVENT_REMEMBERED = 6,
    EVENT_FAILED = 7,
    EVENT_CALLED = 8,
    EVENT_OFFERED = 9,
    EVENT_ASKED = 10,
    EVENT_DECIDE = 11,
    EVENT_WISHED = 12,
    EVENT_WANTED = 13,
    EVENT_EVALUATED = 14,
    EVENT_SEARCHED = 15,
    EVENT_SHARED = 16,
    EVENT_PAINTED = 17,
    EVENT_POINTED = 18,
    EVENT_LEFT = 19,
    EVENT_WRITING = 20,
    EVENT_MENU = 21,
    EVENT_MENU_CLOSED = 22,
    EVENT_FOCUSED = 23,
    EVENT_RENAMED = 24,
} Event;

typedef struct Reader {
    const guint8* data;
    gsize size;
    gsize at;
    gboolean is_broken;
} Reader;

guint8 reader_byte(Reader* reader);
guint32 reader_number(Reader* reader);
gdouble reader_decimal(Reader* reader);
GBytes* reader_bytes(Reader* reader);
char* reader_text(Reader* reader);
gboolean reader_is_done(const Reader* reader);

GByteArray* message_new(Event event);
void message_byte(GByteArray* message, guint8 value);
void message_flag(GByteArray* message, gboolean value);
void message_number(GByteArray* message, guint32 value);
void message_wide(GByteArray* message, guint64 value);
void message_decimal(GByteArray* message, gdouble value);
void message_text(GByteArray* message, const char* text);
void message_words(GByteArray* message, const char* text, gsize limit);
void message_part(GByteArray* message, const char* text, gsize size);
GByteArray* message_sealed(GByteArray* message);

#endif
