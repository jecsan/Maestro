package maestro.orchestra.yaml

import com.fasterxml.jackson.core.JsonLocation
import com.google.common.truth.Truth.assertThat
import maestro.orchestra.OnDeviceCommand
import org.junit.jupiter.api.Test
import java.nio.file.Paths

internal class YamlOnDeviceParsingTest {

    @Test
    fun `onDevice block converts to OnDeviceCommand`() {
        val innerCommand = YamlFluentCommand(
            tapOn = StringElementSelector("Send"),
            _location = JsonLocation(null, -1, -1, -1),
        )
        val yamlCommand = YamlFluentCommand(
            onDevice = YamlOnDevice(
                name = "sender",
                commands = listOf(innerCommand),
            ),
            _location = JsonLocation(null, -1, -1, -1),
        )

        val commands = yamlCommand.toCommands(Paths.get("test.yaml"), "com.example.app")
        assertThat(commands).hasSize(1)

        val command = commands[0].asCommand()
        assertThat(command).isInstanceOf(OnDeviceCommand::class.java)

        val onDevice = command as OnDeviceCommand
        assertThat(onDevice.deviceName).isEqualTo("sender")
        assertThat(onDevice.commands).hasSize(1)
    }

    @Test
    fun `onDevice with label passes through`() {
        val yamlCommand = YamlFluentCommand(
            onDevice = YamlOnDevice(
                name = "receiver",
                commands = emptyList(),
                label = "Check receiver",
            ),
            _location = JsonLocation(null, -1, -1, -1),
        )

        val commands = yamlCommand.toCommands(Paths.get("test.yaml"), "com.example.app")
        val onDevice = commands[0].asCommand() as OnDeviceCommand
        assertThat(onDevice.label).isEqualTo("Check receiver")
    }

    @Test
    fun `onDevice with optional flag passes through`() {
        val yamlCommand = YamlFluentCommand(
            onDevice = YamlOnDevice(
                name = "device1",
                commands = emptyList(),
                optional = true,
            ),
            _location = JsonLocation(null, -1, -1, -1),
        )

        val commands = yamlCommand.toCommands(Paths.get("test.yaml"), "com.example.app")
        val onDevice = commands[0].asCommand() as OnDeviceCommand
        assertThat(onDevice.optional).isTrue()
    }

    @Test
    fun `onDevice with multiple inner commands`() {
        val innerCommands = listOf(
            YamlFluentCommand(
                tapOn = StringElementSelector("Button1"),
                _location = JsonLocation(null, -1, -1, -1),
            ),
            YamlFluentCommand(
                tapOn = StringElementSelector("Button2"),
                _location = JsonLocation(null, -1, -1, -1),
            ),
        )
        val yamlCommand = YamlFluentCommand(
            onDevice = YamlOnDevice(
                name = "device1",
                commands = innerCommands,
            ),
            _location = JsonLocation(null, -1, -1, -1),
        )

        val commands = yamlCommand.toCommands(Paths.get("test.yaml"), "com.example.app")
        val onDevice = commands[0].asCommand() as OnDeviceCommand
        assertThat(onDevice.commands).hasSize(2)
    }
}
