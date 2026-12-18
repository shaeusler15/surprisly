package com.github.shaeusler15.surprisly

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateCheckTest {

    @Test
    fun `newer versions are detected`() {
        assertTrue(isNewerVersion("0.8.0", "0.7.1"))
        assertTrue(isNewerVersion("0.7.2", "0.7.1"))
        assertTrue(isNewerVersion("1.0.0", "0.9.9"))
        assertTrue(isNewerVersion("v0.8.0", "0.7.1"))
        assertTrue(isNewerVersion("0.10.0", "0.9.0"))
    }

    @Test
    fun `same or older versions are not updates`() {
        assertFalse(isNewerVersion("0.7.1", "0.7.1"))
        assertFalse(isNewerVersion("0.7.0", "0.7.1"))
        assertFalse(isNewerVersion("0.6.9", "0.7.0"))
    }
}
