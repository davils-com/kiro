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

#include "profile.h"

#include <errno.h>
#include <fcntl.h>
#include <glib/gstdio.h>
#include <string.h>
#include <sys/file.h>
#include <unistd.h>

#define PRIVATE 0700
#define PRIVATE_FILE 0600
#define PROCESSES "/proc"
#define PAGES "WebKitWebProces"
#define PARENT 4
#define DECIMAL 10

typedef struct Filtering {
    char* folder;
    ProfileFiltered done;
} Filtering;

int profile_lock(const char* folder, const char** problem) {
    if (strlen(folder) == 0) {
        return PROFILE_NONE;
    }
    if (!g_path_is_absolute(folder)) {
        *problem = "The folder of the profile has no whole path";
        return PROFILE_BROKEN;
    }
    if (g_mkdir_with_parents(folder, PRIVATE) != 0) {
        *problem = g_strerror(errno);
        return PROFILE_BROKEN;
    }
    g_autofree char* path = g_build_filename(folder, "lock", NULL);
    const int descriptor = open(path, O_RDWR | O_CREAT | O_CLOEXEC | O_NOFOLLOW, PRIVATE_FILE);
    if (descriptor < 0) {
        *problem = g_strerror(errno);
        return PROFILE_BROKEN;
    }
    if (flock(descriptor, LOCK_EX | LOCK_NB) != 0) {
        const int error = errno;
        close(descriptor);
        *problem = error == EWOULDBLOCK ? "Another page uses this profile" : g_strerror(error);
        return error == EWOULDBLOCK ? PROFILE_IN_USE : PROFILE_BROKEN;
    }
    return descriptor;
}

static gboolean profile_is_bare(const char* id) {
    g_autofree char* path = g_build_filename(PROCESSES, id, "stat", NULL);
    g_autofree char* written = NULL;
    if (!g_ascii_isdigit(*id) || !g_file_get_contents(path, &written, NULL, NULL)) {
        return FALSE;
    }
    const char* name = strchr(written, '(');
    const char* state = strrchr(written, ')');
    const gboolean is_page = name != NULL && g_str_has_prefix(name + 1, PAGES);
    return is_page && state != NULL && strlen(state) > PARENT &&
           g_ascii_strtoll(state + PARENT, NULL, DECIMAL) == (gint64)getpid();
}

gboolean profile_is_locked_up(void) {
    static gboolean is_known = FALSE;
    GDir* processes = is_known ? NULL : g_dir_open(PROCESSES, 0, NULL);
    if (processes == NULL) {
        return is_known;
    }
    const char* id = g_dir_read_name(processes);
    while (id != NULL && !profile_is_bare(id)) {
        id = g_dir_read_name(processes);
    }
    is_known = id == NULL;
    g_dir_close(processes);
    return is_known;
}

static WebKitWebsiteDataManager* profile_manager(const char* folder) {
    if (strlen(folder) == 0) {
        return webkit_website_data_manager_new_ephemeral();
    }
    g_autofree char* data = g_build_filename(folder, "data", NULL);
    g_autofree char* cache = g_build_filename(folder, "cache", NULL);
    return webkit_website_data_manager_new("base-data-directory", data, "base-cache-directory", cache, NULL);
}

WebKitWebContext* profile_context(const char* folder) {
    WebKitWebsiteDataManager* manager = profile_manager(folder);
    webkit_website_data_manager_set_tls_errors_policy(manager, WEBKIT_TLS_ERRORS_POLICY_FAIL);
    WebKitWebContext* context = webkit_web_context_new_with_website_data_manager(manager);
    webkit_web_context_set_sandbox_enabled(context, TRUE);
    WebKitCookieManager* cookies = webkit_web_context_get_cookie_manager(context);
    webkit_cookie_manager_set_accept_policy(cookies, WEBKIT_COOKIE_POLICY_ACCEPT_NO_THIRD_PARTY);
    if (strlen(folder) > 0) {
        g_autofree char* path = g_build_filename(folder, "cookies.sqlite", NULL);
        webkit_cookie_manager_set_persistent_storage(cookies, path, WEBKIT_COOKIE_PERSISTENT_STORAGE_SQLITE);
    }
    g_object_unref(manager);
    return context;
}

static void profile_remove(const char* folder) {
    GDir* entries = g_dir_open(folder, 0, NULL);
    const char* name = entries != NULL ? g_dir_read_name(entries) : NULL;
    while (name != NULL) {
        g_autofree char* path = g_build_filename(folder, name, NULL);
        g_unlink(path);
        name = g_dir_read_name(entries);
    }
    if (entries != NULL) {
        g_dir_close(entries);
    }
    g_rmdir(folder);
}

static void profile_filtered(GObject* source, GAsyncResult* result, gpointer data) {
    Filtering* filtering = data;
    g_autoptr(GError) error = NULL;
    WebKitUserContentFilterStore* store = WEBKIT_USER_CONTENT_FILTER_STORE(source);
    WebKitUserContentFilter* filter = webkit_user_content_filter_store_save_finish(store, result, &error);
    filtering->done(filter, error != NULL ? error->message : NULL);
    if (filter != NULL) {
        webkit_user_content_filter_unref(filter);
    }
    profile_remove(filtering->folder);
    g_free(filtering->folder);
    g_free(filtering);
}

void profile_filter(const char* rules, ProfileFiltered done) {
    g_autoptr(GError) error = NULL;
    char* folder = g_dir_make_tmp("kiro-web-view-XXXXXX", &error);
    if (folder == NULL) {
        done(NULL, error->message);
        return;
    }
    Filtering* filtering = g_new0(Filtering, 1);
    filtering->folder = folder;
    filtering->done = done;
    WebKitUserContentFilterStore* store = webkit_user_content_filter_store_new(folder);
    GBytes* source = g_bytes_new(rules, strlen(rules));
    webkit_user_content_filter_store_save(store, "kiro", source, NULL, profile_filtered, filtering);
    g_bytes_unref(source);
    g_object_unref(store);
}
