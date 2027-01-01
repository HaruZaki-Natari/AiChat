package ai.antigem.data.agent.agy

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class AgyAccessTargetTest {
    @Test fun renamingAHostKeepsItsPresetOwner() {
        val original = AgyAccessTarget(listOf("pc", "computer-one"), "Work PC")
        val renamed = original.copy(label = "Renamed PC")

        assertEquals(original.ownerKey(""), renamed.ownerKey(""))
    }

    @Test fun differentHostsDoNotSharePresetOwners() {
        val identities = listOf(
            listOf("termux"),
            listOf("chroot", "/linux/one", "user"),
            listOf("chroot", "/linux/two", "user"),
            listOf("chroot", "/linux/one", "other-user"),
            listOf("pc", "computer-one"),
            listOf("pc", "computer-two"),
            listOf("remote", "user", "server-one", "22"),
            listOf("remote", "user", "server-two", "22"),
            listOf("remote", "other-user", "server-one", "22"),
            listOf("remote", "user", "server-one", "2222")
        )
        val owners = identities.map { AgyAccessTarget(it, "Host").ownerKey("") }

        assertEquals(identities.size, owners.toSet().size)
    }

    @Test fun workspaceScopesCannotShareAnOwner() {
        val target = AgyAccessTarget(listOf("pc", "computer-one"), "Work PC")

        assertNotEquals(target.ownerKey(""), target.ownerKey("/project"))
        assertNotEquals(target.ownerKey("/one"), target.ownerKey("/two"))
    }

    @Test fun identityFieldBoundariesCannotCollide() {
        val first = AgyAccessTarget(listOf("remote", "ab", "c"), "Host")
        val second = AgyAccessTarget(listOf("remote", "a", "bc"), "Host")

        assertNotEquals(first.ownerKey(""), second.ownerKey(""))
        assertEquals(first.ownerKey(""), first.copy().ownerKey(""))
    }
}
