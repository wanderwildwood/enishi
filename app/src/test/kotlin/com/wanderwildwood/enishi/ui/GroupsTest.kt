package com.wanderwildwood.enishi.ui

import com.wanderwildwood.enishi.data.Account
import com.wanderwildwood.enishi.data.Group
import com.wanderwildwood.enishi.data.Person
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GroupsTest {
    private fun person(id: Long) = Person(id, "key$id", "Person $id", "P", starred = false)

    private val groups = listOf(Group(1, "Family", Account.PHONE, 2), Group(2, "Choir", Account.PHONE, 0))

    @Test
    fun aNameMustSaySomething() {
        assertFalse(groupNameOk("", groups))
        assertFalse(groupNameOk("   ", groups))
        assertTrue(groupNameOk("Neighbours", groups))
    }

    @Test
    fun aNameAnotherGroupHasIsRefusedWhateverItsCase() {
        assertFalse(groupNameOk("family", groups))
        assertFalse(groupNameOk(" Choir ", groups))
    }

    @Test
    fun aGroupMayKeepItsOwnName() {
        assertTrue(groupNameOk("Family", groups, self = 1))
        assertFalse(groupNameOk("Choir", groups, self = 1))
    }

    @Test
    fun onlyPeopleKeptThereAndNotYetInItCanJoin() {
        val people = listOf(10L, 11L, 12L, 13L).map { person(it) }
        val able = canJoin(people, keptThere = setOf(10, 11, 12), members = setOf(11))
        assertEquals(listOf(10L, 12L), able.map { it.id })
    }
}
