// Пример плагина SDK 2.0: команда /ping отвечает текстом из настроек плагина.
// Без STL: плагину не нужна libc++, достаточно libc и lunogram_plugin.h.
#include <stdio.h>
#include <string.h>

#include "lunogram_plugin.h"

namespace {

const LgHost* g_host = nullptr;

void log(int level, const char* text) { lg_log(g_host, level, text); }

void sendPong(long long chatId, long long replyTo) {
    // Текст ответа и режим «ответом на команду» задаёт пользователь в настройках плагина.
    char pong[256] = "pong";
    char* settings = lg_call(g_host, "settings_all", "{}");
    if (settings) {
        lg_json_get_string(settings, "pong_text", pong, sizeof(pong));
        int asReply = lg_json_get_bool(settings, "reply_to_command", 1);
        lg_free(g_host, settings);
        if (!asReply) replyTo = 0;
    }

    char escaped[600];
    if (lg_json_escape(pong, escaped, sizeof(escaped)) < 0) return;

    char args[800];
    snprintf(args, sizeof(args), "{\"chat_id\":%lld,\"text\":\"%s\",\"reply_to\":%lld}", chatId, escaped, replyTo);
    char* response = lg_call(g_host, "send_message", args);
    if (!lg_ok(response)) log(LG_LOG_WARN, response ? response : "send_message: нет ответа");
    lg_free(g_host, response);
}

void onLoad(const LgHost* host) {
    g_host = host;
    char line[200];
    snprintf(line, sizeof(line), "loaded: id=%s, host API %u.%u, data=%s",
             host->plugin_id ? host->plugin_id : "?", static_cast<unsigned>(host->api_version),
             static_cast<unsigned>(host->api_minor), host->data_dir ? host->data_dir : "?");
    log(LG_LOG_INFO, line);
}

void onEnable() {
    // Команды и действия регистрируются при каждом включении: при выключении хост их снимает.
    char* response = lg_call(g_host, "register_command",
                             "{\"name\":\"ping\",\"description\":\"Ответить pong\",\"usage\":\"/ping\"}");
    if (!lg_ok(response)) log(LG_LOG_ERROR, response ? response : "register_command: нет ответа");
    lg_free(g_host, response);
    log(LG_LOG_INFO, "enabled");
}

void onDisable() { log(LG_LOG_INFO, "disabled"); }

void onEvent(const char* event, const char* json) {
    if (!event || !json) return;
    if (strcmp(event, "command") == 0) {
        char name[40];
        if (lg_json_get_string(json, "name", name, sizeof(name)) < 0 || strcmp(name, "ping") != 0) return;
        sendPong(lg_json_get_int64(json, "chat_id", 0), lg_json_get_int64(json, "reply_to", 0));
    } else if (strcmp(event, "settings_changed") == 0) {
        char key[64];
        char line[128];
        if (lg_json_get_string(json, "key", key, sizeof(key)) < 0) return;
        snprintf(line, sizeof(line), "setting changed: %s", key);
        log(LG_LOG_DEBUG, line);
    }
}

// Хук не меняет текст: плагин только показывает, как он вызывается (NULL = «без изменений»).
char* onHook(const char*, const char*) { return nullptr; }

const LgPlugin kPlugin = {LG_PLUGIN_API_VERSION, onLoad, onEnable, onDisable, onEvent, onHook};

}  // namespace

extern "C" LG_EXPORT const LgPlugin* lunogram_plugin_entry(void) { return &kPlugin; }
