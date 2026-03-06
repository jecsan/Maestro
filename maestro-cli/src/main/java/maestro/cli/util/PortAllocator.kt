package maestro.cli.util

import java.io.File
import java.net.ServerSocket
import java.util.concurrent.ConcurrentHashMap

class PortAllocator(
    private val lockDir: File = File(System.getProperty("user.home"), ".maestro/ports"),
    private val basePort: Int = BASE_PORT,
    private val maxPort: Int = MAX_PORT,
) {
    private val usedPorts = ConcurrentHashMap<Int, Boolean>()

    fun allocate(): Int {
        lockDir.mkdirs()
        for (port in basePort..maxPort) {
            if (tryAcquire(port)) return port
        }
        error("No available ports in range $basePort-$maxPort")
    }

    fun allocateExplicit(port: Int): Int {
        lockDir.mkdirs()
        if (tryAcquire(port)) return port
        error("Port $port is not available")
    }

    fun release(port: Int) {
        usedPorts.remove(port)
        File(lockDir, "$port.lock").delete()
    }

    private fun tryAcquire(port: Int): Boolean {
        if (usedPorts.putIfAbsent(port, true) != null) return false
        val lockFile = File(lockDir, "$port.lock")
        return try {
            if (lockFile.createNewFile()) {
                if (!isPortInUse(port)) {
                    lockFile.deleteOnExit()
                    true
                } else {
                    lockFile.delete()
                    usedPorts.remove(port)
                    false
                }
            } else {
                // Lock file exists from another process — check if stale
                if (!isPortInUse(port)) {
                    lockFile.deleteOnExit()
                    true
                } else {
                    usedPorts.remove(port)
                    false
                }
            }
        } catch (e: Exception) {
            usedPorts.remove(port)
            false
        }
    }

    private fun isPortInUse(port: Int): Boolean {
        return try {
            ServerSocket(port).use { false }
        } catch (e: Exception) {
            true
        }
    }

    companion object {
        const val BASE_PORT = 7001
        const val MAX_PORT = 7128
    }
}
