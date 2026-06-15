package com.worldcup.dataplatform.publicapi.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.common.pagination.PageResult;
import com.worldcup.dataplatform.publicapi.dto.PublicCompetitionMatchResponse;
import com.worldcup.dataplatform.publicapi.dto.PublicCompetitionQuery;
import com.worldcup.dataplatform.publicapi.dto.PublicCompetitionResponse;
import com.worldcup.dataplatform.publication.mapper.PublicationSnapshotMapper;
import com.worldcup.dataplatform.publication.model.PublicationSnapshot;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class PublicCompetitionService {

    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;
    private static final String ENTITY_TYPE_COMPETITION = "COMPETITION";
    private static final String ENTITY_TYPE_MATCH = "MATCH";

    private final PublicationSnapshotMapper publicationSnapshotMapper;
    private final ObjectMapper objectMapper;

    public PublicCompetitionService(PublicationSnapshotMapper publicationSnapshotMapper, ObjectMapper objectMapper) {
        this.publicationSnapshotMapper = publicationSnapshotMapper;
        this.objectMapper = objectMapper;
    }

    public PublicCompetitionResponse findById(Long competitionId) {
        validateCompetitionId(competitionId);
        List<PublicationSnapshot> snapshots = publicationSnapshotMapper.selectCurrentListByEntity(
                ENTITY_TYPE_COMPETITION,
                String.valueOf(competitionId)
        );
        if (snapshots.isEmpty()) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "competition not found");
        }
        return toResponse(String.valueOf(competitionId), snapshots);
    }

    public PageResult<PublicCompetitionResponse> findPage(PublicCompetitionQuery query) {
        int page = normalizePage(query.page());
        int pageSize = normalizePageSize(query.pageSize());
        PublicCompetitionQuery normalizedQuery = new PublicCompetitionQuery(
                trimToNull(query.type()),
                trimToNull(query.status()),
                trimToNull(query.season()),
                page,
                pageSize
        );
        List<PublicCompetitionResponse> filtered = groupedCompetitionSnapshots().entrySet().stream()
                .map(entry -> toResponse(entry.getKey(), entry.getValue()))
                .filter(competition -> matches(normalizedQuery.type(), competition.type()))
                .filter(competition -> matches(normalizedQuery.status(), competition.status()))
                .filter(competition -> matches(normalizedQuery.season(), competition.season()))
                .sorted(this::compareCompetition)
                .toList();
        int offset = (page - 1) * pageSize;
        long total = filtered.size();
        List<PublicCompetitionResponse> pageItems = offset >= filtered.size()
                ? List.of()
                : filtered.subList(offset, Math.min(offset + pageSize, filtered.size()));
        return PageResult.of(
                page,
                pageSize,
                total,
                pageItems
        );
    }

    public PageResult<PublicCompetitionMatchResponse> findMatches(
            Long competitionId,
            String status,
            Integer requestedPage,
            Integer requestedPageSize
    ) {
        validateCompetitionId(competitionId);
        findById(competitionId);
        int page = normalizePage(requestedPage);
        int pageSize = normalizePageSize(requestedPageSize);
        String normalizedStatus = trimToNull(status);
        List<PublicCompetitionMatchResponse> filtered = groupedCurrentSnapshots(ENTITY_TYPE_MATCH).entrySet().stream()
                .map(entry -> toMatchResponse(entry.getKey(), entry.getValue()))
                .filter(match -> competitionId.equals(match.competitionId()))
                .filter(match -> matches(normalizedStatus, match.status()))
                .sorted(this::compareCompetitionMatch)
                .toList();
        int offset = (page - 1) * pageSize;
        long total = filtered.size();
        List<PublicCompetitionMatchResponse> pageItems = offset >= filtered.size()
                ? List.of()
                : filtered.subList(offset, Math.min(offset + pageSize, filtered.size()));
        return PageResult.of(
                page,
                pageSize,
                total,
                pageItems
        );
    }

    private Map<String, List<PublicationSnapshot>> groupedCompetitionSnapshots() {
        return groupedCurrentSnapshots(ENTITY_TYPE_COMPETITION);
    }

    private Map<String, List<PublicationSnapshot>> groupedCurrentSnapshots(String entityType) {
        Map<String, List<PublicationSnapshot>> snapshotsByEntityId = new LinkedHashMap<>();
        for (PublicationSnapshot snapshot : publicationSnapshotMapper.selectCurrentListByEntityType(entityType)) {
            snapshotsByEntityId.computeIfAbsent(snapshot.getEntityId(), ignored -> new ArrayList<>()).add(snapshot);
        }
        return snapshotsByEntityId;
    }

    private PublicCompetitionResponse toResponse(String entityId, List<PublicationSnapshot> snapshots) {
        Map<String, Object> facts = currentFactsByKey(snapshots);
        return new PublicCompetitionResponse(
                parseEntityId(entityId),
                stringFact(facts, "name"),
                stringFact(facts, "type"),
                stringFact(facts, "season"),
                stringFact(facts, "host_region"),
                stringFact(facts, "status"),
                stageConfigFact(facts)
        );
    }

    private PublicCompetitionMatchResponse toMatchResponse(String entityId, List<PublicationSnapshot> snapshots) {
        Map<String, Object> facts = currentFactsByKey(snapshots);
        return new PublicCompetitionMatchResponse(
                parseEntityId(entityId),
                longFact(facts, "competition_id"),
                longFact(facts, "home_team_id"),
                longFact(facts, "away_team_id"),
                stringFact(facts, "match_time"),
                stringFact(facts, "stage_name"),
                stringFact(facts, "status"),
                stringFact(facts, "venue"),
                stringFact(facts, "score")
        );
    }

    private Map<String, Object> currentFactsByKey(List<PublicationSnapshot> snapshots) {
        Map<String, Object> facts = new LinkedHashMap<>();
        for (PublicationSnapshot snapshot : snapshots) {
            if (!StringUtils.hasText(snapshot.getFactKey())) {
                throw new BusinessException(ErrorCode.INTERNAL_ERROR, "public snapshot is missing factKey");
            }
            Map<?, ?> payload = asMap(fromJson(snapshot.getSnapshotJson()), "public competition snapshot is invalid");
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

    private Object stageConfigFact(Map<String, Object> facts) {
        Object value = scalarValue(facts.get("stage_config"));
        if (value == null) {
            return List.of();
        }
        if (value instanceof String text) {
            if (!StringUtils.hasText(text)) {
                return List.of();
            }
            return fromJson(text);
        }
        return value;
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
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "public snapshot numeric fact is invalid");
        }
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
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "failed to deserialize public competition snapshot");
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
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "public competition entityId is invalid");
        }
    }

    private boolean matches(String expected, String actual) {
        return expected == null || expected.equals(actual);
    }

    private int compareCompetition(PublicCompetitionResponse left, PublicCompetitionResponse right) {
        int seasonComparison = nullToEmpty(right.season()).compareTo(nullToEmpty(left.season()));
        if (seasonComparison != 0) {
            return seasonComparison;
        }
        return right.id().compareTo(left.id());
    }

    private int compareCompetitionMatch(PublicCompetitionMatchResponse left, PublicCompetitionMatchResponse right) {
        int matchTimeComparison = nullToLatest(left.matchTime()).compareTo(nullToLatest(right.matchTime()));
        if (matchTimeComparison != 0) {
            return matchTimeComparison;
        }
        return left.id().compareTo(right.id());
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private String nullToLatest(String value) {
        return value == null ? "9999-12-31T23:59:59" : value;
    }

    private void validateCompetitionId(Long competitionId) {
        if (competitionId == null || competitionId < 1) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "competitionId is invalid");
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

    private String trimToNull(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
    }
}
