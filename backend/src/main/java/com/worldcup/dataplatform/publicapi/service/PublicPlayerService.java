package com.worldcup.dataplatform.publicapi.service;

import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.publicapi.dto.PublicPlayerResponse;
import com.worldcup.dataplatform.publicapi.dto.PublicSnapshotResponse;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class PublicPlayerService {

    private static final String ENTITY_TYPE_PLAYER = "PLAYER";

    private final PublicSnapshotService publicSnapshotService;

    public PublicPlayerService(PublicSnapshotService publicSnapshotService) {
        this.publicSnapshotService = publicSnapshotService;
    }

    public PublicPlayerResponse findById(Long playerId) {
        validatePlayerId(playerId);
        List<PublicSnapshotResponse> snapshots = publicSnapshotService.findCurrentByEntity(
                ENTITY_TYPE_PLAYER,
                String.valueOf(playerId)
        );
        Map<String, Object> facts = currentFactsByKey(snapshots);
        return new PublicPlayerResponse(
                playerId,
                stringFact(facts, "name"),
                stringFact(facts, "country"),
                stringFact(facts, "position"),
                stringFact(facts, "current_club"),
                decimalFact(facts, "market_value"),
                marketValueCurrency(facts),
                stringFact(facts, "injury_status")
        );
    }

    private Map<String, Object> currentFactsByKey(List<PublicSnapshotResponse> snapshots) {
        Map<String, Object> facts = new LinkedHashMap<>();
        for (PublicSnapshotResponse snapshot : snapshots) {
            Map<?, ?> payload = asMap(snapshot.snapshotJson(), "public snapshot payload is invalid");
            Object factKey = payload.get("factKey");
            if (!(factKey instanceof String text) || !StringUtils.hasText(text)) {
                throw new BusinessException(ErrorCode.INTERNAL_ERROR, "public snapshot is missing factKey");
            }
            facts.putIfAbsent(text, payload.get("valueJson"));
        }
        return facts;
    }

    private String stringFact(Map<String, Object> facts, String factKey) {
        Object value = scalarValue(facts.get(factKey));
        if (value == null) {
            return null;
        }
        return String.valueOf(value);
    }

    private BigDecimal decimalFact(Map<String, Object> facts, String factKey) {
        Object value = scalarValue(facts.get(factKey));
        if (value == null) {
            return null;
        }
        if (value instanceof Number number) {
            return new BigDecimal(number.toString());
        }
        if (value instanceof String text && StringUtils.hasText(text)) {
            try {
                return new BigDecimal(text);
            } catch (NumberFormatException exception) {
                throw new BusinessException(ErrorCode.INTERNAL_ERROR, "public player market value is invalid");
            }
        }
        throw new BusinessException(ErrorCode.INTERNAL_ERROR, "public player market value is invalid");
    }

    private String marketValueCurrency(Map<String, Object> facts) {
        Object marketValue = facts.get("market_value");
        if (marketValue instanceof Map<?, ?> map) {
            Object currency = map.get("currency");
            if (currency != null) {
                return String.valueOf(currency);
            }
        }
        return stringFact(facts, "market_value_currency");
    }

    private Object scalarValue(Object valueJson) {
        if (valueJson instanceof Map<?, ?> map) {
            if (map.containsKey("value")) {
                return map.get("value");
            }
            if (map.containsKey("amount")) {
                return map.get("amount");
            }
        }
        return valueJson;
    }

    private Map<?, ?> asMap(Object value, String message) {
        if (value instanceof Map<?, ?> map) {
            return map;
        }
        throw new BusinessException(ErrorCode.INTERNAL_ERROR, message);
    }

    private void validatePlayerId(Long playerId) {
        if (playerId == null || playerId < 1) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "playerId is invalid");
        }
    }
}
