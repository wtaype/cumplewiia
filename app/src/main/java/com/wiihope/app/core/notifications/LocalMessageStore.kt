package com.cumplewii.app.core.notifications

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class LocalMessage(
    val id: String = "",
    val title: String = "",
    val body: String = "",
    val type: String = "esperanza",
    val screen: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val read: Boolean = false,
)

data class NotificationPrefs(
    val reminders: Boolean = true,
    val blog: Boolean = true,
    val hope: Boolean = true,
)

object LocalMessageStore {
    private const val PREFS = "CumpleWii_local_messages"
    private const val KEY_MESSAGES = "messages"
    private const val KEY_REMINDERS = "pref_reminders"
    private const val KEY_BLOG = "pref_blog"
    private const val KEY_HOPE = "pref_hope"
    private const val MAX_MESSAGES = 80

    fun loadMessages(context: Context): List<LocalMessage> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_MESSAGES, "[]")
            .orEmpty()
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { index ->
                val obj = arr.getJSONObject(index)
                LocalMessage(
                    id = obj.optString("id"),
                    title = obj.optString("title"),
                    body = obj.optString("body"),
                    type = obj.optString("type", "esperanza"),
                    screen = obj.optString("screen"),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                    read = obj.optBoolean("read", false),
                )
            }
        }.getOrDefault(emptyList())
    }

    fun saveMessage(context: Context, message: LocalMessage) {
        val current = loadMessages(context)
        val clean = message.copy(id = message.id.ifBlank { System.currentTimeMillis().toString() })
        saveMessages(context, (listOf(clean) + current.filterNot { it.id == clean.id }).take(MAX_MESSAGES))
    }

    fun markRead(context: Context, id: String) {
        saveMessages(context, loadMessages(context).map { if (it.id == id) it.copy(read = true) else it })
    }

    fun clear(context: Context) {
        saveMessages(context, emptyList())
    }

    fun loadPrefs(context: Context): NotificationPrefs {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return NotificationPrefs(
            reminders = prefs.getBoolean(KEY_REMINDERS, true),
            blog = prefs.getBoolean(KEY_BLOG, true),
            hope = prefs.getBoolean(KEY_HOPE, true),
        )
    }

    fun savePrefs(context: Context, prefs: NotificationPrefs) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_REMINDERS, prefs.reminders)
            .putBoolean(KEY_BLOG, prefs.blog)
            .putBoolean(KEY_HOPE, prefs.hope)
            .apply()
    }

    private fun saveMessages(context: Context, messages: List<LocalMessage>) {
        val arr = JSONArray()
        messages.forEach { msg ->
            arr.put(
                JSONObject()
                    .put("id", msg.id)
                    .put("title", msg.title)
                    .put("body", msg.body)
                    .put("type", msg.type)
                    .put("screen", msg.screen)
                    .put("createdAt", msg.createdAt)
                    .put("read", msg.read),
            )
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_MESSAGES, arr.toString())
            .apply()
    }
}
