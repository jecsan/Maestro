package maestro.orchestra

import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Test

internal class OnDeviceCommandTest {

    @Test
    fun `OnDeviceCommand has correct description`() {
        val command = OnDeviceCommand(
            deviceName = "sender",
            commands = listOf(MaestroCommand(BackPressCommand())),
        )
        assertThat(command.description()).isEqualTo("On device 'sender'")
    }

    @Test
    fun `OnDeviceCommand subCommands returns inner commands`() {
        val inner = listOf(MaestroCommand(BackPressCommand()))
        val command = OnDeviceCommand(deviceName = "sender", commands = inner)
        assertThat(command.subCommands()).isEqualTo(inner)
    }

    @Test
    fun `MaestroCommand wraps OnDeviceCommand`() {
        val onDevice = OnDeviceCommand(deviceName = "receiver", commands = emptyList())
        val wrapped = MaestroCommand(onDevice)
        assertThat(wrapped.asCommand()).isEqualTo(onDevice)
    }

    @Test
    fun `MaestroConfig devices field defaults to null`() {
        val config = MaestroConfig()
        assertThat(config.devices).isNull()
    }

    @Test
    fun `MaestroConfig devices field can be set`() {
        val devices = mapOf("sender" to "emulator-5554", "receiver" to "emulator-5556")
        val config = MaestroConfig(devices = devices)
        assertThat(config.devices).isEqualTo(devices)
    }
}
