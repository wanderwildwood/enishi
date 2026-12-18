package com.wanderwildwood.enishi.ui

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackToAllTest {
    @Test
    fun backFromAllLeavesTheApp() {
        assertFalse(backGoesToAll(TAB_ALL))
    }

    @Test
    fun backFromFavoritesOrGroupsGoesToAll() {
        assertTrue(backGoesToAll(TAB_FAVOURITES))
        assertTrue(backGoesToAll(TAB_GROUPS))
    }
}
