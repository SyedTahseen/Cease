package com.cease.io

import org.junit.Assert.assertEquals
import org.junit.Test

class AppCountTest {
    @Test
    fun singularForExactlyOne() = assertEquals("1 app", appCount(1))

    @Test
    fun pluralOtherwise() {
        assertEquals("0 apps", appCount(0))
        assertEquals("2 apps", appCount(2))
        assertEquals("12 apps", appCount(12))
    }
}
