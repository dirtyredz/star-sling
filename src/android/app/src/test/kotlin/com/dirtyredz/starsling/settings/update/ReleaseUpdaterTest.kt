package com.dirtyredz.starsling.settings.update

import org.junit.Assert.assertThrows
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
}
