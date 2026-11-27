package com.aimcode.tilas.core.billing

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertTrue

class AllFreeFeatureGateTest {
    @Test
    fun everyFeatureIsUnlocked() = runTest {
        val gate = AllFreeFeatureGate()
        PremiumFeature.entries.forEach { feature ->
            assertTrue(gate.isUnlocked(feature))
            assertTrue(gate.observe(feature).first())
        }
    }
}
