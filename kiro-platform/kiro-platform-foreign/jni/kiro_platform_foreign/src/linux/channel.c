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

#include "channel.h"

#include <errno.h>
#include <glib-unix.h>
#include <string.h>
#include <unistd.h>

#define CHUNK 65536
#define ROUNDS 16
#define QUEUE_LARGEST ((gsize)64 * 1024 * 1024)

typedef struct Channel {
    int input;
    int output;
    ChannelHandler handler;
    ChannelEnded ended;
    GByteArray* received;
    GQueue* waiting;
    gsize written;
    gsize queued;
    guint watch;
    gboolean is_closed;
} Channel;

static Channel channel;

static gboolean channel_end(const char* reason) {
    if (reason != NULL) {
        g_printerr("kiro-web-view: %s\n", reason);
    }
    channel.is_closed = TRUE;
    channel.ended();
    return G_SOURCE_REMOVE;
}

static gsize channel_limit(guint8 type) {
    return type == COMMAND_SERVED ? MESSAGE_LARGEST_FILE : MESSAGE_LARGEST_COMMAND;
}

static gboolean channel_take(void) {
    gsize at = 0;
    gboolean is_good = TRUE;
    GByteArray* received = channel.received;
    while (is_good && received->len - at >= MESSAGE_HEADER) {
        guint32 size = 0;
        memcpy(&size, received->data + at, sizeof(size));
        size = GUINT32_FROM_LE(size);
        const guint8 type = received->data[at + sizeof(size)];
        if (size == 0 || size > channel_limit(type)) {
            is_good = FALSE;
            break;
        }
        if (received->len - at - sizeof(size) < size) {
            break;
        }
        Reader reader = {.data = received->data + at + MESSAGE_HEADER, .size = size - 1};
        is_good = channel.handler(type, &reader);
        at += sizeof(size) + size;
    }
    if (at > 0) {
        g_byte_array_remove_range(received, 0, (guint)at);
    }
    return is_good;
}

static gboolean channel_read(gint descriptor, GIOCondition condition, gpointer data) {
    (void)condition;
    (void)data;
    guint8 chunk[CHUNK];
    for (int round = 0; round < ROUNDS; round++) {
        const ssize_t count = read(descriptor, chunk, sizeof(chunk));
        if (count == 0) {
            return channel_end(NULL);
        }
        if (count < 0 && errno == EINTR) {
            continue;
        }
        if (count < 0) {
            return errno == EAGAIN ? G_SOURCE_CONTINUE : channel_end("The application cannot be read");
        }
        g_byte_array_append(channel.received, chunk, (guint)count);
        if (!channel_take()) {
            return channel_end("The application sent something else than a command");
        }
    }
    return G_SOURCE_CONTINUE;
}

static gboolean channel_drain(void) {
    while (!g_queue_is_empty(channel.waiting)) {
        GByteArray* message = g_queue_peek_head(channel.waiting);
        const ssize_t count = write(channel.output, message->data + channel.written, message->len - channel.written);
        if (count < 0 && errno == EINTR) {
            continue;
        }
        if (count < 0) {
            return errno == EAGAIN;
        }
        channel.written += (gsize)count;
        channel.queued -= (gsize)count;
        if (channel.written == message->len) {
            channel.written = 0;
            g_byte_array_unref(g_queue_pop_head(channel.waiting));
        }
    }
    return TRUE;
}

static gboolean channel_write(gint descriptor, GIOCondition condition, gpointer data) {
    (void)descriptor;
    (void)condition;
    (void)data;
    if (!channel_drain()) {
        channel.watch = 0;
        return channel_end(NULL);
    }
    if (g_queue_is_empty(channel.waiting)) {
        channel.watch = 0;
        return G_SOURCE_REMOVE;
    }
    return G_SOURCE_CONTINUE;
}

void channel_open(int input, int output, ChannelHandler handler, ChannelEnded ended) {
    channel.input = input;
    channel.output = output;
    channel.handler = handler;
    channel.ended = ended;
    channel.received = g_byte_array_new();
    channel.waiting = g_queue_new();
    g_unix_set_fd_nonblocking(input, TRUE, NULL);
    g_unix_set_fd_nonblocking(output, TRUE, NULL);
    g_unix_fd_add(input, G_IO_IN | G_IO_HUP | G_IO_ERR, channel_read, NULL);
}

gboolean channel_send(GByteArray* message) {
    const gboolean is_fitting = message->len <= MESSAGE_LARGEST + MESSAGE_ROOM;
    if (channel.is_closed || !is_fitting) {
        g_byte_array_unref(message);
        return FALSE;
    }
    g_queue_push_tail(channel.waiting, message_sealed(message));
    channel.queued += message->len;
    if (!channel_drain()) {
        channel_end(NULL);
        return FALSE;
    }
    if (channel.queued > QUEUE_LARGEST) {
        channel_end("The application does not listen");
        return FALSE;
    }
    if (!g_queue_is_empty(channel.waiting) && channel.watch == 0) {
        channel.watch = g_unix_fd_add(channel.output, G_IO_OUT | G_IO_ERR | G_IO_HUP, channel_write, NULL);
    }
    return TRUE;
}
