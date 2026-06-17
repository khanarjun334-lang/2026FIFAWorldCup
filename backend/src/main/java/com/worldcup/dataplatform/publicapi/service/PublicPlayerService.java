package com.worldcup.dataplatform.publicapi.service;

import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.publicapi.dto.PublicPlayerCapabilityMetricResponse;
import com.worldcup.dataplatform.publicapi.dto.PublicPlayerEvidenceSummaryResponse;
import com.worldcup.dataplatform.publicapi.dto.PublicPlayerProfileResponse;
import com.worldcup.dataplatform.publicapi.dto.PublicPlayerResponse;
import com.worldcup.dataplatform.publicapi.dto.PublicSnapshotResponse;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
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
                stringFact(facts, "injury_status"),
                playerProfile(facts),
                stringListFact(facts, "role_tags", "tags", "items", "values"),
                capabilityMetrics(facts),
                evidenceSummary(facts)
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
        return decimalValue(value, "public player market value is invalid");
    }

    private PublicPlayerProfileResponse playerProfile(Map<String, Object> facts) {
        Map<?, ?> profile = mapFact(facts, "profile");
        String avatarUrl = firstString(profile, "avatarUrl", "avatar_url");
        if (avatarUrl == null) {
            avatarUrl = stringFact(facts, "avatar_url");
        }
        String birthDate = firstString(profile, "birthDate", "birth_date");
        if (birthDate == null) {
            birthDate = stringFact(facts, "birth_date");
        }
        Integer heightCm = integerValue(firstPresent(profile, "heightCm", "height_cm"),
                "public player profile heightCm is invalid");
        if (heightCm == null) {
            heightCm = integerFact(facts, "height_cm", "public player profile heightCm is invalid");
        }
        String preferredFoot = firstString(profile, "preferredFoot", "preferred_foot");
        if (preferredFoot == null) {
            preferredFoot = stringFact(facts, "preferred_foot");
        }
        Integer jerseyNumber = integerValue(firstPresent(profile, "jerseyNumber", "jersey_number"),
                "public player profile jerseyNumber is invalid");
        if (jerseyNumber == null) {
            jerseyNumber = integerFact(facts, "jersey_number", "public player profile jerseyNumber is invalid");
        }

        boolean empty = avatarUrl == null
                && birthDate == null
                && heightCm == null
                && preferredFoot == null
                && jerseyNumber == null;
        return new PublicPlayerProfileResponse(
                avatarUrl,
                birthDate,
                heightCm,
                preferredFoot,
                jerseyNumber,
                empty
        );
    }

    private List<PublicPlayerCapabilityMetricResponse> capabilityMetrics(Map<String, Object> facts) {
        Object value = collectionSource(facts.get("capability_metrics"), "metrics", "items", "values");
        if (value == null) {
            return List.of();
        }
        if (!(value instanceof Collection<?> collection)) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "public player capability metrics are invalid");
        }
        List<PublicPlayerCapabilityMetricResponse> metrics = new ArrayList<>();
        for (Object item : collection) {
            if (item instanceof Map<?, ?> map) {
                metrics.add(new PublicPlayerCapabilityMetricResponse(
                        firstString(map, "code", "key"),
                        firstString(map, "label", "name"),
                        decimalValue(firstPresent(map, "value", "score"),
                                "public player capability metric value is invalid"),
                        firstString(map, "unit")
                ));
            } else {
                String text = stringValue(item);
                if (text != null) {
                    metrics.add(new PublicPlayerCapabilityMetricResponse(text, text, null, null));
                }
            }
        }
        return metrics;
    }

    private PublicPlayerEvidenceSummaryResponse evidenceSummary(Map<String, Object> facts) {
        Map<?, ?> summary = mapFact(facts, "evidence_summary");
        if (summary == null) {
            return PublicPlayerEvidenceSummaryResponse.emptyState();
        }
        Integer totalCount = integerValue(firstPresent(summary, "totalCount", "total_count"),
                "public player evidence totalCount is invalid");
        if (totalCount == null) {
            totalCount = 0;
        }
        List<String> coveredCategories = stringList(firstPresent(
                summary,
                "coveredCategories",
                "covered_categories",
                "categories"
        ));
        Integer conflictCount = integerValue(firstPresent(summary, "conflictCount", "conflict_count"),
                "public player evidence conflictCount is invalid");
        if (conflictCount == null) {
            conflictCount = 0;
        }
        BigDecimal averageReliability = decimalValue(
                firstPresent(summary, "averageReliability", "average_reliability"),
                "public player evidence averageReliability is invalid"
        );
        String latestCapturedAt = firstString(summary, "latestCapturedAt", "latest_captured_at");
        boolean empty = totalCount == 0
                && coveredCategories.isEmpty()
                && conflictCount == 0
                && averageReliability == null
                && latestCapturedAt == null;
        return new PublicPlayerEvidenceSummaryResponse(
                totalCount,
                coveredCategories,
                conflictCount,
                averageReliability,
                latestCapturedAt,
                empty
        );
    }

    private Map<?, ?> mapFact(Map<String, Object> facts, String factKey) {
        Object value = scalarValue(facts.get(factKey));
        if (value == null) {
            return null;
        }
        if (value instanceof Map<?, ?> map) {
            return map;
        }
        throw new BusinessException(ErrorCode.INTERNAL_ERROR, "public player " + factKey + " fact is invalid");
    }

    private Integer integerFact(Map<String, Object> facts, String factKey, String message) {
        return integerValue(scalarValue(facts.get(factKey)), message);
    }

    private Integer integerValue(Object value, String message) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number number) {
            return number.intValue();
        }
        if (value instanceof String text && StringUtils.hasText(text)) {
            try {
                return Integer.valueOf(text);
            } catch (NumberFormatException exception) {
                throw new BusinessException(ErrorCode.INTERNAL_ERROR, message);
            }
        }
        throw new BusinessException(ErrorCode.INTERNAL_ERROR, message);
    }

    private BigDecimal decimalValue(Object value, String message) {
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
                throw new BusinessException(ErrorCode.INTERNAL_ERROR, message);
            }
        }
        throw new BusinessException(ErrorCode.INTERNAL_ERROR, message);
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

    private List<String> stringListFact(Map<String, Object> facts, String factKey, String... nestedKeys) {
        return stringList(collectionSource(facts.get(factKey), nestedKeys));
    }

    private Object collectionSource(Object valueJson, String... nestedKeys) {
        Object value = scalarValue(valueJson);
        if (value instanceof Map<?, ?> map) {
            return firstPresent(map, nestedKeys);
        }
        return value;
    }

    private List<String> stringList(Object value) {
        if (value == null) {
            return List.of();
        }
        List<String> values = new ArrayList<>();
        if (value instanceof Collection<?> collection) {
            for (Object item : collection) {
                String text = stringValue(item);
                if (text != null) {
                    values.add(text);
                }
            }
            return values;
        }
        String text = stringValue(value);
        if (text == null) {
            return List.of();
        }
        for (String item : text.split(",")) {
            if (StringUtils.hasText(item)) {
                values.add(item.trim());
            }
        }
        return values;
    }

    private String firstString(Map<?, ?> map, String... keys) {
        return stringValue(firstPresent(map, keys));
    }

    private Object firstPresent(Map<?, ?> map, String... keys) {
        if (map == null) {
            return null;
        }
        for (String key : keys) {
            if (map.containsKey(key)) {
                return map.get(key);
            }
        }
        return null;
    }

    private String stringValue(Object value) {
        if (value == null) {
            return null;
        }
        String text = String.valueOf(value);
        if (!StringUtils.hasText(text)) {
            return null;
        }
        return text;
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
