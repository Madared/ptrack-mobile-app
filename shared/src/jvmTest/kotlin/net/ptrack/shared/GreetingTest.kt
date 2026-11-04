package net.ptrack.shared

import kotlin.test.Test
import kotlin.test.assertTrue

class GreetingTest {
    @Test
    fun testGreet() {
        assertTrue(Greeting().greet() == "ptrack")
    }
}
