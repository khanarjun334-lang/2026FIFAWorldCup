package com.worldcup.dataplatform.common.error;

public enum ErrorCode {
    BAD_REQUEST("BAD_REQUEST", "bad request"),
    UNAUTHORIZED("UNAUTHORIZED", "unauthorized"),
    FORBIDDEN("FORBIDDEN", "forbidden"),
    NOT_FOUND("NOT_FOUND", "not found"),
    CONFLICT("CONFLICT", "conflict"),
    SIGNATURE_INVALID("SIGNATURE_INVALID", "signature invalid"),
    INTERNAL_ERROR("INTERNAL_ERROR", "internal error");

    private final String code;
    private final String defaultMessage;

    ErrorCode(String code, String defaultMessage) {
        this.code = code;
        this.defaultMessage = defaultMessage;
    }

    public String code() {
        return code;
    }

    public String defaultMessage() {
        return defaultMessage;
    }
}
