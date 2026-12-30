package com.wifihunter.ai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VendorLookupTest {
    @Test fun knownExamplePrefixReturnsDocumentedVendorLabel() {
        assertEquals("TP-Link (مثال OUI)", VendorLookup.fromBssid("F4:F2:6D:12:34:56"))
    }

    @Test fun unknownPrefixIsNotGuessed() {
        assertTrue(VendorLookup.fromBssid("00:00:00:11:22:33").contains("غير معروف"))
    }
}
