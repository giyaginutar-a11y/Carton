package com.example

import com.example.data.local.normalizeUserAvatarType
import org.junit.Assert.assertEquals
import org.junit.Test

class UserProfileTest {
    @Test
    fun normalizesUnsupportedDefaultAvatarToFox() {
        assertEquals("fox", normalizeUserAvatarType("default"))
    }

    @Test
    fun preservesSupportedAvatarTypes() {
        assertEquals("boy", normalizeUserAvatarType(" BOY "))
        assertEquals("girl", normalizeUserAvatarType("girl"))
        assertEquals("custom", normalizeUserAvatarType("custom"))
    }
}
