package com.dirtyredz.starsling.settings.update

import org.junit.Assert.assertEquals
import org.junit.Test

class PackageInspectorTest {
    @Test fun fallsBackToLegacySignaturesWhenSigningInfoYieldsNone() {
        val legacy = arrayOf("legacy")
        assertEquals(listOf("legacy"), selectSigners(null, legacy))
        assertEquals(listOf("legacy"), selectSigners(emptyArray(), legacy))
        assertEquals(listOf("current"), selectSigners(arrayOf("current"), legacy))
        assertEquals(emptyList<String>(), selectSigners<String>(null, null))
        assertEquals(emptyList<String>(), selectSigners(emptyArray<String>(), emptyArray()))
    }
}
