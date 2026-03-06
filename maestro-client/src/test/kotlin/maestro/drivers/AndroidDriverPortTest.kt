package maestro.drivers

import com.google.common.truth.Truth.assertThat
import org.junit.jupiter.api.Test

internal class AndroidDriverPortTest {

    @Test
    fun `DEVICE_PORT constant is 7001`() {
        assertThat(AndroidDriver.DEVICE_PORT).isEqualTo(7001)
    }
}
