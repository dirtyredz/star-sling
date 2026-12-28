package com.dirtyredz.starsling.settings.update

import java.io.ByteArrayOutputStream
import java.net.URL
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class GitHubReleaseTest {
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
