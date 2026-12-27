package com.dirtyredz.starsling.sharing

import android.content.SharedPreferences
import com.dirtyredz.gameservices.sharing.credential
import com.dirtyredz.starsling.scores.UnknownToken
import org.junit.Assert.*
import org.junit.Test
import java.lang.reflect.Proxy
import java.util.concurrent.Callable
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CyclicBarrier
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger

class InstallationAdapterTest {
    private val saved: MutableMap<String, Any> = ConcurrentHashMap()
    private val issued = AtomicInteger()
    private val store = BoardStore(preferences())

    private inline fun <reified T> fake(crossinline answer: (T, String, List<Any?>) -> Any?): T =
        Proxy.newProxyInstance(T::class.java.classLoader, arrayOf(T::class.java)) { self, method, args ->
            answer(self as T, method.name, args.orEmpty().toList())
        } as T

    private fun preferences() = fake<SharedPreferences> { _, call, args ->
        when (call) {
            "contains" -> args[0] in saved
            "edit" -> editor()
            else -> saved[args[0]] ?: args[1]
        }
    }

    private fun editor() = fake<SharedPreferences.Editor> { editor, call, args ->
        if (call == "commit") true
        else editor.also { saved[args[0] as String] = requireNotNull(args[1]) }
    }

    /** Slow enough for every caller to arrive while the first registration is in flight. */
    private fun issue(): String {
        Thread.sleep(50)
        return "token-${issued.incrementAndGet()}"
    }

    /** Family callers check membership while account callers ask only for the token. */
    private fun race(rejected: String? = null): Set<String?> {
        val callers = 8
        val start = CyclicBarrier(callers)
        val pool = Executors.newFixedThreadPool(callers)
        try {
            return pool.invokeAll(List(callers) { index ->
                Callable {
                    val installation = InstallationAdapter(store)
                    start.await()
                    if (index % 2 == 0) installation.registered(::issue) {
                        store.token.also { if (it == rejected) throw UnknownToken() }
                    } else installation.credential(rejected, ::issue)
                }
            }).map { it.get() }.toSet()
        } finally {
            pool.shutdownNow()
        }
    }

    @Test fun concurrentFamilyAndAccountCallersRegisterOnce() {
        assertEquals(setOf("token-1"), race())
        assertEquals(1, issued.get())
        assertEquals("token-1", store.token)
        assertNull(store.load(true).membership.board)
        assertFalse(store.load(true).legacy)
    }

    @Test fun concurrentCallersReplaceARejectedTokenOnce() {
        saved["token"] = "retired"
        assertEquals(setOf("token-1"), race("retired"))
        assertEquals(1, issued.get())
        assertEquals("token-1", store.token)
    }

    @Test fun existingTokenIsReusedWithoutRegistration() {
        saved["token"] = "household"
        assertEquals(setOf("household"), race())
        assertEquals(0, issued.get())
        assertTrue(store.load(true).legacy)
    }

    @Test fun replacementTokenIsTriedOnlyOnce() {
        assertThrows(UnknownToken::class.java) {
            InstallationAdapter(store).registered<Unit>(::issue) { throw UnknownToken() }
        }
        assertEquals(2, issued.get())
    }
}
