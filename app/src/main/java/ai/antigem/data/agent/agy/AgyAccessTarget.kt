package ai.antigem.data.agent.agy

import ai.antigem.data.context.GlobalContext
import ai.antigem.data.local.chroot.ChrootManager
import ai.antigem.data.preferences.AuthPreferences
import java.net.URI
import java.util.UUID
import kotlinx.coroutines.flow.first

internal data class AgyAccessTarget(private val identity: List<String>, val label: String) {
    fun ownerKey(workspace: String): String = UUID.nameUUIDFromBytes(
        (identity + workspace).joinToString("\u0000").toByteArray(Charsets.UTF_8)
    ).toString()

    companion object {
        suspend fun capture(auth: AuthPreferences): AgyAccessTarget {
            val computer = AuthPreferences.pcOverride
            if (computer != null) {
                return AgyAccessTarget(listOf("pc", computer.pcId), computer.pcName.ifBlank { computer.host })
            }
            val bridge = AuthPreferences.currentBridgeHttpUrl.trimEnd('/')
            val hub = AuthPreferences.currentHubUrl.trimEnd('/')
            val place = GlobalContext.runPlace
            val (identity, label) = when (place) {
                GlobalContext.RunPlace.PC -> error("The selected PC changed")
                GlobalContext.RunPlace.ANTIGEM -> listOf("termux") to "Termux"
                GlobalContext.RunPlace.CHROOT -> {
                    val root = checkNotNull(ChrootManager.activeInstallNow()) { "No active chroot" }
                    listOf("chroot", root.path, root.user) to root.name
                }
                GlobalContext.RunPlace.SERVER -> {
                    val host = auth.termuxSshHost.first()
                    val user = auth.termuxSshUser.first()
                    val port = auth.termuxSshPort.first()
                    val name = if (AuthPreferences.currentRemoteTunnel) host else
                        runCatching { URI(bridge).host }.getOrNull().orEmpty().ifBlank { host }
                    listOf("remote", user, host, port.toString()) to name
                }
            }
            check(AuthPreferences.pcOverride == null && GlobalContext.runPlace == place &&
                AuthPreferences.currentBridgeHttpUrl.trimEnd('/') == bridge &&
                AuthPreferences.currentHubUrl.trimEnd('/') == hub) { "The active host changed" }
            return AgyAccessTarget(identity + listOf(bridge, hub), label)
        }
    }
}
