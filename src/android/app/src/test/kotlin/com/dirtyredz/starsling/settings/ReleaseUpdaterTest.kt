package com.dirtyredz.starsling.settings

import java.io.ByteArrayOutputStream
import java.net.URL
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class ReleaseUpdaterTest {
    @Test fun onlyForwardUpdatesWithThePinnedSigner() {
        val current = PackageIdentity("com.dirtyredz.starsling", 3, setOf("pin"))
        val next = current.copy(versionCode = 4)
        verifyPackage(current, next, "pin")
        for (invalid in listOf(
            current, current.copy(versionCode = 2), next.copy(packageName = "other"),
            next.copy(signers = emptySet()), next.copy(signers = setOf("other")),
            next.copy(signers = setOf("pin", "other"))
        )) {
            assertThrows(IllegalArgumentException::class.java) { verifyPackage(current, invalid, "pin") }
        }
        assertThrows(IllegalArgumentException::class.java) { verifyPackage(current, next, "another") }
    }

    @Test fun restrictReleaseAndRedirects() {
        assertEquals("https://github.com/dirtyredz/star-sling/releases/download/v0.1.10/", releaseBase("v0.1.10"))
        assertTrue(newerRelease("v0.1.10", "0.1.2"))
        assertFalse(newerRelease("v0.1.2", "0.1.2"))
        assertFalse(newerRelease("v0.1.2", "0.2.0"))
        assertThrows(IllegalArgumentException::class.java) { releaseBase("v0.1.3/../other") }
        assertTrue(trusted(URL("https://release-assets.githubusercontent.com/file")))
        assertFalse(trusted(URL("http://github.com/file")))
        assertFalse(trusted(URL("https://github.com.example.org/file")))
    }

    @Test fun downloadChecksSizeAndHashesTheWrittenBytes() {
        val bytes = "abc".toByteArray()
        val output = ByteArrayOutputStream()
        val digest = runBlocking { copyRelease(bytes.inputStream(), output, 3) }
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", digest)
        assertArrayEquals(bytes, output.toByteArray())
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { copyRelease(bytes.inputStream(), output, 2) }
        }
    }
}
