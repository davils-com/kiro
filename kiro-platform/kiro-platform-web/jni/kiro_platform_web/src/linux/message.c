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

#include "message.h"

#include <string.h>

static gboolean reader_take(Reader* reader, void* target, gsize size) {
    if (reader->is_broken || reader->size - reader->at < size) {
        reader->is_broken = TRUE;
        memset(target, 0, size);
        return FALSE;
    }
    memcpy(target, reader->data + reader->at, size);
    reader->at += size;
    return TRUE;
}

guint8 reader_byte(Reader* reader) {
    guint8 value = 0;
    reader_take(reader, &value, sizeof(value));
    return value;
}

guint32 reader_number(Reader* reader) {
    guint32 value = 0;
    reader_take(reader, &value, sizeof(value));
    return GUINT32_FROM_LE(value);
}

gdouble reader_decimal(Reader* reader) {
    guint64 bits = 0;
    reader_take(reader, &bits, sizeof(bits));
    bits = GUINT64_FROM_LE(bits);
    gdouble value = 0;
    memcpy(&value, &bits, sizeof(value));
    return value;
}

GBytes* reader_bytes(Reader* reader) {
    const gsize size = reader_number(reader);
    if (reader->is_broken || reader->size - reader->at < size) {
        reader->is_broken = TRUE;
        return g_bytes_new_static("", 0);
    }
    GBytes* bytes = g_bytes_new(reader->data + reader->at, size);
    reader->at += size;
    return bytes;
}

char* reader_text(Reader* reader) {
    GBytes* bytes = reader_bytes(reader);
    gsize size = 0;
    const char* data = g_bytes_get_data(bytes, &size);
    if (size > 0 && !g_utf8_validate_len(data, size, NULL)) {
        reader->is_broken = TRUE;
        size = 0;
    }
    char* text = size > 0 ? g_strndup(data, size) : g_strdup("");
    g_bytes_unref(bytes);
    return text;
}

gboolean reader_is_done(const Reader* reader) {
    return !reader->is_broken && reader->at == reader->size;
}

GByteArray* message_new(Event event) {
    GByteArray* message = g_byte_array_new();
    message_number(message, 0);
    message_byte(message, (guint8)event);
    return message;
}

void message_byte(GByteArray* message, guint8 value) {
    g_byte_array_append(message, &value, sizeof(value));
}

void message_flag(GByteArray* message, gboolean value) {
    message_byte(message, value ? 1 : 0);
}

void message_number(GByteArray* message, guint32 value) {
    const guint32 written = GUINT32_TO_LE(value);
    g_byte_array_append(message, (const guint8*)&written, sizeof(written));
}

void message_wide(GByteArray* message, guint64 value) {
    const guint64 written = GUINT64_TO_LE(value);
    g_byte_array_append(message, (const guint8*)&written, sizeof(written));
}

void message_decimal(GByteArray* message, gdouble value) {
    guint64 bits = 0;
    memcpy(&bits, &value, sizeof(bits));
    message_wide(message, bits);
}

void message_text(GByteArray* message, const char* text) {
    message_words(message, text, G_MAXUINT16);
}

void message_words(GByteArray* message, const char* text, gsize limit) {
    char* valid = g_utf8_make_valid(text != NULL ? text : "", -1);
    gsize size = strlen(valid);
    if (size > limit) {
        size = (gsize)(g_utf8_find_prev_char(valid, valid + limit + 1) - valid);
    }
    message_part(message, valid, size);
    g_free(valid);
}

void message_part(GByteArray* message, const char* text, gsize size) {
    message_number(message, (guint32)size);
    g_byte_array_append(message, (const guint8*)text, (guint)size);
}

GByteArray* message_sealed(GByteArray* message) {
    const guint32 size = GUINT32_TO_LE((guint32)(message->len - sizeof(guint32)));
    memcpy(message->data, &size, sizeof(size));
    return message;
}
