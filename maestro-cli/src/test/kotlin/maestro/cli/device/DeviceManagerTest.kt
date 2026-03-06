package maestro.cli.device

import com.google.common.truth.Truth.assertThat
import maestro.cli.util.PortAllocator
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path

internal class DeviceManagerTest {

    @TempDir
    lateinit var tempDir: Path

    @Test
    fun `get throws for unknown device name`() {
        val manager = DeviceManager(PortAllocator(lockDir = tempDir.toFile()))
        val exception = assertThrows<IllegalStateException> {
            manager.get("nonexistent")
        }
        assertThat(exception.message).contains("nonexistent")
        assertThat(exception.message).contains("not configured")
    }

    @Test
    fun `registeredDeviceNames is empty initially`() {
        val manager = DeviceManager(PortAllocator(lockDir = tempDir.toFile()))
        assertThat(manager.registeredDeviceNames()).isEmpty()
    }
}
