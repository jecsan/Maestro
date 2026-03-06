package maestro.cli.device

import maestro.Maestro
import maestro.cli.util.PortAllocator
import java.util.concurrent.ConcurrentHashMap

class DeviceManager(
    private val portAllocator: PortAllocator,
) {
    private val drivers = ConcurrentHashMap<String, Maestro>()
    private val ports = ConcurrentHashMap<String, Int>()

    fun register(name: String, maestro: Maestro, port: Int) {
        drivers[name] = maestro
        ports[name] = port
    }

    fun get(name: String): Maestro =
        drivers[name] ?: error("Device '$name' not configured in flow's devices: block")

    fun registeredDeviceNames(): Set<String> = drivers.keys.toSet()

    fun closeAll() {
        drivers.values.forEach { runCatching { it.close() } }
        ports.values.forEach { portAllocator.release(it) }
        drivers.clear()
        ports.clear()
    }
}
