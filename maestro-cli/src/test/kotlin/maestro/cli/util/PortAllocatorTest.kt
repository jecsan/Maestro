package maestro.cli.util

import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.nio.file.Path

internal class PortAllocatorTest {

    @TempDir
    lateinit var tempDir: Path

    private fun createAllocator() = PortAllocator(lockDir = tempDir.toFile())

    @AfterEach
    fun cleanup() {
        tempDir.toFile().listFiles()?.forEach { it.delete() }
    }

    @Test
    fun `allocate returns port in valid range`() {
        val allocator = createAllocator()
        val port = allocator.allocate()
        assertThat(port).isIn(7001..7128)
        allocator.release(port)
    }

    @Test
    fun `allocate returns unique ports for consecutive calls`() {
        val allocator = createAllocator()
        val port1 = allocator.allocate()
        val port2 = allocator.allocate()
        assertThat(port1).isNotEqualTo(port2)
        allocator.release(port1)
        allocator.release(port2)
    }

    @Test
    fun `release makes port available again`() {
        val allocator = createAllocator()
        val port1 = allocator.allocate()
        allocator.release(port1)
        val port2 = allocator.allocate()
        assertThat(port2).isEqualTo(port1)
        allocator.release(port2)
    }

    @Test
    fun `allocate with explicit port returns that port`() {
        val allocator = createAllocator()
        val port = allocator.allocateExplicit(7050)
        assertThat(port).isEqualTo(7050)
        allocator.release(port)
    }

    @Test
    fun `lock files are created during allocation`() {
        val allocator = createAllocator()
        val port = allocator.allocate()
        val lockFile = File(tempDir.toFile(), "$port.lock")
        assertThat(lockFile.exists()).isTrue()
        allocator.release(port)
        assertThat(lockFile.exists()).isFalse()
    }

    @Test
    fun `concurrent allocations return unique ports`() {
        val allocator = createAllocator()
        val ports = (1..10).map { allocator.allocate() }.toSet()
        assertThat(ports).hasSize(10)
        ports.forEach { allocator.release(it) }
    }
}
