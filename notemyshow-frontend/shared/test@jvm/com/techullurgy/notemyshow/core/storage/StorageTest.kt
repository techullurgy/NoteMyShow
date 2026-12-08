package com.techullurgy.notemyshow.core.storage

import com.techullurgy.notemyshow.core.network.AppJson
import com.techullurgy.notemyshow.testutil.TestData
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class KeyValueStorageTest {
    @Test
    fun putGetAndRemoveWithNull() {
        val storage = InMemoryKeyValueStorage()
        assertNull(storage.getString("k"))

        storage.putString("k", "v")
        assertEquals("v", storage.getString("k"))

        storage.putString("k", "w")
        assertEquals("w", storage.getString("k"))

        storage.putString("k", null)
        assertNull(storage.getString("k"))
    }
}

class PreferencesStoreTest {
    @Test
    fun defaultsToSystemThemeAndNoCity() {
        val store = PreferencesStore(InMemoryKeyValueStorage())
        assertEquals(ThemeMode.System, store.themeMode.value)
        assertNull(store.cityId.value)
    }

    @Test
    fun choicesArePublishedAndSurviveRestart() {
        val storage = InMemoryKeyValueStorage()
        PreferencesStore(storage).apply {
            setThemeMode(ThemeMode.Dark)
            setCity("mumbai")
            assertEquals(ThemeMode.Dark, themeMode.value)
            assertEquals("mumbai", cityId.value)
        }

        val restored = PreferencesStore(storage)
        assertEquals(ThemeMode.Dark, restored.themeMode.value)
        assertEquals("mumbai", restored.cityId.value)
    }

    @Test
    fun unknownStoredThemeFallsBackToSystem() {
        val storage = InMemoryKeyValueStorage().apply { putString("nms.theme", "Sepia") }
        assertEquals(ThemeMode.System, PreferencesStore(storage).themeMode.value)
    }
}

class PersistentSessionStoreTest {
    @Test
    fun startsSignedOut() {
        assertNull(PersistentSessionStore(InMemoryKeyValueStorage(), AppJson).session.value)
    }

    @Test
    fun savedSessionIsPublishedAndRestored() {
        val storage = InMemoryKeyValueStorage()
        PersistentSessionStore(storage, AppJson).save(TestData.session)

        assertEquals(TestData.session, PersistentSessionStore(storage, AppJson).session.value)
    }

    @Test
    fun clearRemovesSessionEverywhere() {
        val storage = InMemoryKeyValueStorage()
        val store = PersistentSessionStore(storage, AppJson)
        store.save(TestData.session)

        store.clear()

        assertNull(store.session.value)
        assertNull(PersistentSessionStore(storage, AppJson).session.value)
    }

    @Test
    fun corruptedStoredSessionIsIgnored() {
        val storage = InMemoryKeyValueStorage().apply { putString("nms.session", "{not json") }
        assertNull(PersistentSessionStore(storage, AppJson).session.value)
    }
}
