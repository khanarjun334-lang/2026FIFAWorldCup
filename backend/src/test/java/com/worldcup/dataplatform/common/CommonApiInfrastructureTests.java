package com.worldcup.dataplatform.common;

import static org.assertj.core.api.Assertions.assertThat;

import com.worldcup.dataplatform.common.api.ApiResponse;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import java.util.Map;
import org.junit.jupiter.api.Test;

class CommonApiInfrastructureTests {

    @Test
    void apiResponseWrapsSuccessfulPayload() {
        ApiResponse<Map<String, String>> response = ApiResponse.ok(Map.of("status", "UP"), "trace-1");

        assertThat(response.success()).isTrue();
        assertThat(response.code()).isEqualTo("0");
        assertThat(response.message()).isEqualTo("ok");
        assertThat(response.data()).containsEntry("status", "UP");
        assertThat(response.traceId()).isEqualTo("trace-1");
    }

    @Test
    void apiResponseWrapsFailureCode() {
        ApiResponse<Void> response = ApiResponse.fail(ErrorCode.BAD_REQUEST, "bad input", "trace-2");

        assertThat(response.success()).isFalse();
        assertThat(response.code()).isEqualTo("BAD_REQUEST");
        assertThat(response.message()).isEqualTo("bad input");
        assertThat(response.data()).isNull();
        assertThat(response.traceId()).isEqualTo("trace-2");
    }

    @Test
    void businessExceptionCarriesErrorCode() {
        BusinessException exception = new BusinessException(ErrorCode.NOT_FOUND, "missing");

        assertThat(exception.errorCode()).isEqualTo(ErrorCode.NOT_FOUND);
        assertThat(exception.getMessage()).isEqualTo("missing");
    }
}
