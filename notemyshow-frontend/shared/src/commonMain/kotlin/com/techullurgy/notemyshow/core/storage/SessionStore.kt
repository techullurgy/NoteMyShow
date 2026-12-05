package com.techullurgy.notemyshow.core.storage

import com.techullurgy.notemyshow.common.dto.AuthSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.json.Json

/** Source of truth for the signed-in session; observed by the root navigation. */
interface SessionStore {
    val session: StateFlow<AuthSession?>
    fun save(session: AuthSession)
    fun clear()
}

class PersistentSessionStore(
    private val storage: KeyValueStorage,
    private val json: Json,
) : SessionStore {

    override val session: StateFlow<AuthSession?>
        field = MutableStateFlow(restore())

    override fun save(session: AuthSession) {
        storage.putString(KEY, json.encodeToString(AuthSession.serializer(), session))
        this.session.value = session
    }

    override fun clear() {
        storage.putString(KEY, null)
        session.value = null
    }

    private fun restore(): AuthSession? = storage.getString(KEY)?.let {
        runCatching { json.decodeFromString(AuthSession.serializer(), it) }.getOrNull()
    }

    private companion object {
        const val KEY = "nms.session"
    }
}
