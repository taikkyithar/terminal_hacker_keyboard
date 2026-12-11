package com.keygrid.ime.data

import org.json.JSONArray
import org.json.JSONObject

/** A saved command fragment, committed verbatim by the snippet panel. */
data class Snippet(
    val id: String,
    val title: String,
    val body: String,
    val category: String = "general",
) {
    fun toJson(): JSONObject = JSONObject()
        .put("id", id)
        .put("title", title)
        .put("body", body)
        .put("category", category)

    companion object {
        fun fromJson(o: JSONObject) = Snippet(
            id = o.optString("id"),
            title = o.optString("title"),
            body = o.optString("body"),
            category = o.optString("category", "general"),
        )

        fun listToJson(items: List<Snippet>): String {
            val arr = JSONArray()
            items.forEach { arr.put(it.toJson()) }
            return arr.toString()
        }

        fun listFromJson(raw: String?): List<Snippet> {
            if (raw.isNullOrBlank()) return emptyList()
            return runCatching {
                val arr = JSONArray(raw)
                (0 until arr.length()).map { fromJson(arr.getJSONObject(it)) }
            }.getOrDefault(emptyList())
        }

        val DEFAULTS: List<Snippet> = listOf(
            Snippet("s1", "tmux session", "tmux new -s main", "tmux"),
            Snippet("s2", "tmux attach", "tmux attach -t main", "tmux"),
            Snippet("s3", "ssh keepalive", "ssh -o ServerAliveInterval=30 user@host", "ssh"),
            Snippet("s4", "ssh local forward", "ssh -N -L 8080:127.0.0.1:80 user@host", "ssh"),
            Snippet("s5", "listening ports", "ss -tulpn", "recon"),
            Snippet("s6", "largest paths", "du -ah / | sort -rh | head -20", "disk"),
            Snippet("s7", "follow unit log", "journalctl -fu nginx", "logs"),
            Snippet("s8", "recursive grep", "grep -rn \"pattern\" .", "search"),
            Snippet("s9", "key permissions", "chmod 600 ~/.ssh/id_ed25519", "ssh"),
            Snippet("s10", "pull remote file", "scp user@host:/var/log/app.log .", "transfer"),
        )
    }
}
