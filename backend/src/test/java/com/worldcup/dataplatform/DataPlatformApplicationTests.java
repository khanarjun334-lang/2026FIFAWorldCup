package com.worldcup.dataplatform;

import static org.assertj.core.api.Assertions.assertThat;

import com.worldcup.dataplatform.health.HealthController;
import org.junit.jupiter.api.Test;

class DataPlatformApplicationTests {

    @Test
    void healthEndpointReturnsUpStatus() {
        HealthController controller = new HealthController();

        assertThat(controller.health())
                .containsEntry("status", "UP")
                .containsEntry("service", "world-cup-data-platform");
    }
}
