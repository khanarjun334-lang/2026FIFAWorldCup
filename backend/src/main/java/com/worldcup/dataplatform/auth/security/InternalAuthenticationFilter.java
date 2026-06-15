package com.worldcup.dataplatform.auth.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.worldcup.dataplatform.common.api.ApiResponse;
import com.worldcup.dataplatform.common.error.ErrorCode;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.ReadListener;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletRequestWrapper;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 5)
public class InternalAuthenticationFilter extends OncePerRequestFilter {

    private static final String BEARER_PREFIX = "Bearer ";
    private static final String SIGNATURE_HEADER = "X-Signature";
    private static final String TIMESTAMP_HEADER = "X-Timestamp";
    private static final String NONCE_HEADER = "X-Nonce";
    private static final String HMAC_ALGORITHM = "HmacSHA256";

    private final InternalAuthProperties properties;
    private final ObjectMapper objectMapper;
    private final InternalNonceStore nonceStore;

    public InternalAuthenticationFilter(
            InternalAuthProperties properties,
            ObjectMapper objectMapper,
            InternalNonceStore nonceStore
    ) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.nonceStore = nonceStore;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/api/internal/");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        if (!StringUtils.hasText(properties.token()) || !StringUtils.hasText(properties.signatureSecret())) {
            writeFailure(response, ErrorCode.UNAUTHORIZED, "internal authentication is not configured");
            return;
        }

        String token = extractBearerToken(request);
        if (!constantTimeEquals(token, properties.token())) {
            writeFailure(response, ErrorCode.UNAUTHORIZED, "invalid internal access token");
            return;
        }

        String signature = request.getHeader(SIGNATURE_HEADER);
        String timestamp = request.getHeader(TIMESTAMP_HEADER);
        String nonce = request.getHeader(NONCE_HEADER);
        if (!StringUtils.hasText(signature) || !StringUtils.hasText(timestamp) || !StringUtils.hasText(nonce)) {
            writeFailure(response, ErrorCode.SIGNATURE_INVALID, "missing internal signature headers");
            return;
        }
        if (!isFreshTimestamp(timestamp)) {
            writeFailure(response, ErrorCode.SIGNATURE_INVALID, "internal signature timestamp is invalid");
            return;
        }

        CachedBodyRequest cachedRequest = new CachedBodyRequest(request);
        String expectedSignature = hmacSha256Hex(
                canonicalRequest(
                        cachedRequest.getMethod(),
                        pathWithQuery(cachedRequest),
                        bodySha256(cachedRequest.body()),
                        timestamp,
                        nonce
                ),
                properties.signatureSecret()
        );
        if (!constantTimeEquals(signature, expectedSignature)) {
            writeFailure(response, ErrorCode.SIGNATURE_INVALID, "internal signature is invalid");
            return;
        }
        if (!nonceStore.markIfUnused(nonce.trim(), properties.timestampSkewSeconds())) {
            writeFailure(response, ErrorCode.SIGNATURE_INVALID, "internal signature nonce is replayed");
            return;
        }

        filterChain.doFilter(cachedRequest, response);
    }

    private String extractBearerToken(HttpServletRequest request) {
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (!StringUtils.hasText(authorization) || !authorization.startsWith(BEARER_PREFIX)) {
            return null;
        }
        return authorization.substring(BEARER_PREFIX.length());
    }

    private boolean isFreshTimestamp(String timestamp) {
        try {
            long epochSecond = Long.parseLong(timestamp);
            long delta = Math.abs(Instant.now().getEpochSecond() - epochSecond);
            return delta <= properties.timestampSkewSeconds();
        } catch (NumberFormatException exception) {
            return false;
        }
    }

    private String pathWithQuery(HttpServletRequest request) {
        String queryString = request.getQueryString();
        if (!StringUtils.hasText(queryString)) {
            return request.getRequestURI();
        }
        return request.getRequestURI() + "?" + queryString;
    }

    private String bodySha256(byte[] body) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(body));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available", exception);
        }
    }

    private String canonicalRequest(String method, String pathWithQuery, String bodySha256, String timestamp, String nonce) {
        return timestamp + "\n" + nonce + "\n" + method + "\n" + pathWithQuery + "\n" + bodySha256;
    }

    private String hmacSha256Hex(String value, String secret) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM));
            return HexFormat.of().formatHex(mac.doFinal(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException | InvalidKeyException exception) {
            throw new IllegalStateException("HMAC-SHA256 is not available", exception);
        }
    }

    private boolean constantTimeEquals(String actual, String expected) {
        if (actual == null || expected == null) {
            return false;
        }
        return MessageDigest.isEqual(
                actual.getBytes(StandardCharsets.UTF_8),
                expected.getBytes(StandardCharsets.UTF_8)
        );
    }

    private void writeFailure(HttpServletResponse response, ErrorCode errorCode, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getWriter(), ApiResponse.fail(errorCode, message));
    }

    private static class CachedBodyRequest extends HttpServletRequestWrapper {

        private final byte[] body;

        CachedBodyRequest(HttpServletRequest request) throws IOException {
            super(request);
            this.body = request.getInputStream().readAllBytes();
        }

        byte[] body() {
            return body.clone();
        }

        @Override
        public ServletInputStream getInputStream() {
            ByteArrayInputStream inputStream = new ByteArrayInputStream(body);
            return new ServletInputStream() {
                @Override
                public boolean isFinished() {
                    return inputStream.available() == 0;
                }

                @Override
                public boolean isReady() {
                    return true;
                }

                @Override
                public void setReadListener(ReadListener readListener) {
                    // Synchronous request processing does not need async read notifications.
                }

                @Override
                public int read() {
                    return inputStream.read();
                }
            };
        }

        @Override
        public BufferedReader getReader() {
            Charset charset = getCharacterEncoding() == null
                    ? StandardCharsets.UTF_8
                    : Charset.forName(getCharacterEncoding());
            return new BufferedReader(new InputStreamReader(getInputStream(), charset));
        }
    }
}
