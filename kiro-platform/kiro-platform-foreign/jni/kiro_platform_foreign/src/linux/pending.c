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

#include "pending.h"

#define PENDING_MOST 4096

struct Pending {
    GHashTable* values;
    guint32 last;
};

Pending* pending_new(GDestroyNotify release) {
    Pending* pending = g_new0(Pending, 1);
    pending->values = g_hash_table_new_full(g_direct_hash, g_direct_equal, NULL, release);
    return pending;
}

guint32 pending_keep(Pending* pending, gpointer value) {
    if (g_hash_table_size(pending->values) >= PENDING_MOST) {
        return 0;
    }
    do {
        pending->last++;
    } while (pending->last == 0 || g_hash_table_contains(pending->values, GUINT_TO_POINTER(pending->last)));
    g_hash_table_insert(pending->values, GUINT_TO_POINTER(pending->last), value);
    return pending->last;
}

gpointer pending_take(Pending* pending, guint32 id) {
    gpointer value = NULL;
    g_hash_table_steal_extended(pending->values, GUINT_TO_POINTER(id), NULL, &value);
    return value;
}

void pending_free(Pending* pending) {
    g_hash_table_unref(pending->values);
    g_free(pending);
}
