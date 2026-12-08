package com.example.androidaijourney

import org.junit.Assert.assertEquals
import org.junit.Test

class SamplerTest {

    @Test
    fun probabilities_addUpToOne() {
        for (temperature in listOf(0.1, 0.5, 1.0, 2.0)) {
            val total = probabilities(scores, temperature).sumOf { it.second }
            assertEquals(1.0, total, 1e-9)
        }
    }

    @Test
    fun topK1_alwaysPicksFlexible() {
        val words = shortlist(probabilities(scores, 2.0), topK = 1, topP = 1.0)
        repeat(100) {
            assertEquals("flexible", pick(words))
        }
    }
}
