package com.worldcup.dataplatform.publicapi.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.common.pagination.PageResult;
import com.worldcup.dataplatform.publicapi.dto.PublicMatchQuery;
import com.worldcup.dataplatform.publicapi.dto.PublicMatchResponse;
import com.worldcup.dataplatform.publication.mapper.PublicationSnapshotMapper;
import com.worldcup.dataplatform.publication.model.PublicationSnapshot;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class PublicMatchService {

    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;
    private static final String ENTITY_TYPE_MATCH = "MATCH";
    private static final String ENTITY_TYPE_TEAM = "TEAM";

    private final PublicationSnapshotMapper publicationSnapshotMapper;
    private final ObjectMapper objectMapper;

    public PublicMatchService(PublicationSnapshotMapper publicationSnapshotMapper, ObjectMapper objectMapper) {
        this.publicationSnapshotMapper = publicationSnapshotMapper;
        this.objectMapper = objectMapper;
    }

    public PageResult<PublicMatchResponse> findPage(PublicMatchQuery query) {
        int page = normalizePage(query.page());
        int pageSize = normalizePageSize(query.pageSize());
        String status = trimToNull(query.status());
        Map<Long, String> teamNames = currentTeamNamesById();
        List<PublicMatchResponse> filtered = groupedCurrentSnapshots(ENTITY_TYPE_MATCH).entrySet().stream()
                .map(entry -> toResponse(entry.getKey(), entry.getValue(), teamNames))
                .filter(match -> query.competitionId() == null || query.competitionId().equals(match.competitionId()))
                .filter(match -> query.teamId() == null
                        || query.teamId().equals(match.homeTeamId())
                        || query.teamId().equals(match.awayTeamId()))
                .filter(match -> status == null || status.equals(match.status()))
                .sorted(this::compareMatch)
                .toList();
        int offset = (page - 1) * pageSize;
        long total = filtered.size();
        List<PublicMatchResponse> pageItems = offset >= filtered.size()
                ? List.of()
                : filtered.subList(offset, Math.min(offset + pageSize, filtered.size()));
        return PageResult.of(page, pageSize, total, pageItems);
    }

    public PublicMatchResponse findById(Long matchId) {
        validateMatchId(matchId);
        List<PublicationSnapshot> snapshots = publicationSnapshotMapper.selectCurrentListByEntity(
                ENTITY_TYPE_MATCH,
                String.valueOf(matchId)
        );
        if (snapshots.isEmpty()) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "match not found");
        }
        return toResponse(String.valueOf(matchId), snapshots, currentTeamNamesById());
    }

    private PublicMatchResponse toResponse(String entityId, List<PublicationSnapshot> snapshots, Map<Long, String> teamNames) {
        Map<String, Object> facts = currentFactsByKey(snapshots);
        Long homeTeamId = longFact(facts, "home_team_id");
        Long awayTeamId = longFact(facts, "away_team_id");
        return new PublicMatchResponse(
                parseEntityId(entityId),
                longFact(facts, "competition_id"),
                homeTeamId,
                awayTeamId,
                teamNames.get(homeTeamId),
                teamNames.get(awayTeamId),
                stringFact(facts, "match_time"),
                stringFact(facts, "venue"),
                stringFact(facts, "stage_name"),
                stringFact(facts, "status"),
                stringFact(facts, "score"),
                objectFact(facts, "key_events", List.of())
        );
    }

    private Map<Long, String> currentTeamNamesById() {
        Map<Long, String> namesById = new LinkedHashMap<>();
        for (Map.Entry<String, List<PublicationSnapshot>> entry : groupedCurrentSnapshots(ENTITY_TYPE_TEAM).entrySet()) {
            Map<String, Object> facts = currentFactsByKey(entry.getValue());
            namesById.put(parseEntityId(entry.getKey()), stringFact(facts, "name"));
        }
        return namesById;
    }

    private Map<String, List<PublicationSnapshot>> groupedCurrentSnapshots(String entityType) {
        Map<String, List<PublicationSnapshot>> snapshotsByEntityId = new LinkedHashMap<>();
        for (PublicationSnapshot snapshot : publicationSnapshotMapper.selectCurrentListByEntityType(entityType)) {
            snapshotsByEntityId.computeIfAbsent(snapshot.getEntityId(), ignored -> new ArrayList<>()).add(snapshot);
        }
        return snapshotsByEntityId;
    }

    private Map<String, Object> currentFactsByKey(List<PublicationSnapshot> snapshots) {
        Map<String, Object> facts = new LinkedHashMap<>();
        for (PublicationSnapshot snapshot : snapshots) {
            if (!StringUtils.hasText(snapshot.getFactKey())) {
                throw new BusinessException(ErrorCode.INTERNAL_ERROR, "public snapshot is missing factKey");
            }
            Map<?, ?> payload = asMap(fromJson(snapshot.getSnapshotJson()), "public snapshot payload is invalid");
            facts.putIfAbsent(snapshot.getFactKey(), payload.get("valueJson"));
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

    private Long longFact(Map<String, Object> facts, String factKey) {
        Object value = scalarValue(facts.get(factKey));
        if (value == null) {
            return null;
        }
        if (value instanceof Number number) {
            return number.longValue();
        }
        try {
            return Long.valueOf(String.valueOf(value));
        } catch (NumberFormatException exception) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "public match numeric fact is invalid");
        }
    }

    private Object objectFact(Map<String, Object> facts, String factKey, Object defaultValue) {
        Object value = scalarValue(facts.get(factKey));
        if (value == null) {
            return defaultValue;
        }
        if (value instanceof String text && StringUtils.hasText(text)) {
            return fromJson(text);
        }
        return value;
    }

    private Object scalarValue(Object valueJson) {
        if (valueJson instanceof Map<?, ?> map && map.containsKey("value")) {
            return map.get("value");
        }
        return valueJson;
    }

    private Object fromJson(String json) {
        try {
            return objectMapper.readValue(json, Object.class);
        } catch (JsonProcessingException exception) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "failed to deserialize public match snapshot");
        }
    }

    private Map<?, ?> asMap(Object value, String message) {
        if (value instanceof Map<?, ?> map) {
            return map;
        }
        throw new BusinessException(ErrorCode.INTERNAL_ERROR, message);
    }

    private Long parseEntityId(String entityId) {
        try {
            return Long.valueOf(entityId);
        } catch (NumberFormatException exception) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "public match entityId is invalid");
        }
    }

    private int compareMatch(PublicMatchResponse left, PublicMatchResponse right) {
        int matchTimeComparison = nullToLatest(left.matchTime()).compareTo(nullToLatest(right.matchTime()));
        if (matchTimeComparison != 0) {
            return matchTimeComparison;
        }
        return left.id().compareTo(right.id());
    }

    private String nullToLatest(String value) {
        return value == null ? "9999-12-31T23:59:59" : value;
    }

    private String trimToNull(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
    }

    private void validateMatchId(Long matchId) {
        if (matchId == null || matchId < 1) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "matchId is invalid");
        }
    }

    private int normalizePage(Integer page) {
        if (page == null || page < 1) {
            return DEFAULT_PAGE;
        }
        return page;
    }

    private int normalizePageSize(Integer pageSize) {
        if (pageSize == null || pageSize < 1) {
            return DEFAULT_PAGE_SIZE;
        }
        return Math.min(pageSize, MAX_PAGE_SIZE);
    }
}
