package maestro.orchestra.yaml

data class YamlOnDevice(
    val name: String = "",
    val commands: List<YamlFluentCommand> = emptyList(),
    val label: String? = null,
    val optional: Boolean = false,
)
