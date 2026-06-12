package com.worldcup.dataplatform.common.api;

import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.common.web.TraceIdHolder;

public record ApiResponse<T>(
        boolean success,
        String code,
        String message,
        T data,
        String traceId
) {

    public static <T> ApiResponse<T> ok(T data) {
        return ok(data, TraceIdHolder.current());
    }

    public static <T> ApiResponse<T> ok(T data, String traceId) {
        return new ApiResponse<>(true, "0", "ok", data, traceId);
    }

    public static <T> ApiResponse<T> fail(ErrorCode errorCode, String message) {
        return fail(errorCode, message, TraceIdHolder.current());
    }

    public static <T> ApiResponse<T> fail(ErrorCode errorCode, String message, String traceId) {
        return new ApiResponse<>(false, errorCode.code(), message, null, traceId);
    }
}
