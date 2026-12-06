package com.techullurgy.notemyshow.testutil

import com.techullurgy.notemyshow.common.dto.AuthSession
import com.techullurgy.notemyshow.common.dto.UserProfileDto
import com.techullurgy.notemyshow.common.sample.SampleCatalog
import com.techullurgy.notemyshow.core.format.AppClock
import com.techullurgy.notemyshow.core.storage.InMemoryKeyValueStorage
import com.techullurgy.notemyshow.core.storage.PreferencesStore
import com.techullurgy.notemyshow.core.storage.SessionStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.currentTime
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Instant

/** Clock under the test's control; [advance] moves it without touching coroutine time. */
class FakeClock(var current: Instant = Fixtures.now) : AppClock {
    override fun now(): Instant = current
    fun advance(by: Duration) {
        current += by
    }
}

/** Clock that follows the virtual time of a [TestScope], so delay() and now() move together. */
class VirtualClock(private val scope: TestScope, private val start: Instant = Fixtures.now) : AppClock {
    override fun now(): Instant = start + scope.currentTime.milliseconds
}

class FakeSessionStore(initial: AuthSession? = null) : SessionStore {
    private val state = MutableStateFlow(initial)
    override val session: StateFlow<AuthSession?> = state
    var saves = 0
        private set
    var clears = 0
        private set

    override fun save(session: AuthSession) {
        saves++
        state.value = session
    }

    override fun clear() {
        clears++
        state.value = null
    }
}

fun preferences(city: String? = null): PreferencesStore =
    PreferencesStore(InMemoryKeyValueStorage()).also { store -> city?.let(store::setCity) }

object TestData {
    val user = UserProfileDto("u1", "Asha", "asha@example.com", "+919876543210", emailVerified = true, phoneVerified = false)
    val session = AuthSession("access-1", "refresh-1", 900, user)
    val movies = SampleCatalog.movies
    val movie = movies.first()
    val theatres = SampleCatalog.theatres
    val theatre = theatres.first()
    val cities = SampleCatalog.cities
}
