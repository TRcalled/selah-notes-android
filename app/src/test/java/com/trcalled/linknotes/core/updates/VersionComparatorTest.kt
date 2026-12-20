package com.trcalled.linknotes.core.updates

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VersionComparatorTest {

    @Test
    fun detectsNewerMajorMinorAndPatchVersions() {
        assertTrue(VersionComparator.isNewer("1.0.0", "v1.0.1"))
        assertTrue(VersionComparator.isNewer("1.0.0", "v1.1.0"))
        assertTrue(VersionComparator.isNewer("1.0.0", "v2.0.0"))
        assertTrue(VersionComparator.isNewer("0.9.9", "1.0.0"))
        assertTrue(VersionComparator.isNewer("1.0.0-alpha", "v1.0.0"))
    }

    @Test
    fun returnsFalseForSameOrOlderVersions() {
        assertFalse(VersionComparator.isNewer("1.0.0", "v1.0.0"))
        assertFalse(VersionComparator.isNewer("1.0.0", "1.0.0"))
        assertFalse(VersionComparator.isNewer("1.2.0", "v1.1.9"))
        assertFalse(VersionComparator.isNewer("2.0.0", "v1.9.9"))
        assertFalse(VersionComparator.isNewer("1.0.0", "v1.0.0-alpha"))
    }

    @Test
    fun safelyHandlesInvalidVersionStrings() {
        assertFalse(VersionComparator.isNewer("1.0.0", ""))
        assertFalse(VersionComparator.isNewer("1.0.0", "nightly"))
        assertFalse(VersionComparator.isNewer("invalid", "v2.0.0"))
    }
}
