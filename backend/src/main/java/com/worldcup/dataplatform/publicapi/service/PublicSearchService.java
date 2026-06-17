package com.worldcup.dataplatform.publicapi.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.publicapi.dto.PublicSearchResponse;
import com.worldcup.dataplatform.publicapi.dto.PublicSearchResultResponse;
import com.worldcup.dataplatform.publication.mapper.PublicationSnapshotMapper;
import com.worldcup.dataplatform.publication.model.PublicationSnapshot;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class PublicSearchService {

    private static final int MIN_KEYWORD_LENGTH = 2;
    private static final String ENTITY_TYPE_COMPETITION = "COMPETITION";
    private static final String ENTITY_TYPE_MATCH = "MATCH";
    private static final String ENTITY_TYPE_PLAYER = "PLAYER";
    private static final String ENTITY_TYPE_TEAM = "TEAM";
    private static final Set<String> DEFAULT_TYPES = Set.of(
            ENTITY_TYPE_COMPETITION,
            ENTITY_TYPE_MATCH,
            ENTITY_TYPE_PLAYER,
            ENTITY_TYPE_TEAM
    );
    private static final Map<String, Integer> TYPE_ORDER = Map.of(
            ENTITY_TYPE_COMPETITION, 1,
            ENTITY_TYPE_MATCH, 2,
            ENTITY_TYPE_PLAYER, 3,
            ENTITY_TYPE_TEAM, 4
    );

    private final PublicationSnapshotMapper publicationSnapshotMapper;
    private final ObjectMapper objectMapper;

    public PublicSearchService(PublicationSnapshotMapper publicationSnapshotMapper, ObjectMapper objectMapper) {
        this.publicationSnapshotMapper = publicationSnapshotMapper;
        this.objectMapper = objectMapper;
    }

    public PublicSearchResponse search(String rawKeyword, String rawTypes) {
        String keyword = normalizeKeyword(rawKeyword);
        if (keyword.length() < MIN_KEYWORD_LENGTH) {
            return new PublicSearchResponse(List.of());
        }
        Set<String> requestedTypes = requestedTypes(rawTypes);
        Map<Long, String> teamNames = currentTeamNamesById();
        List<SearchCandidate> candidates = new ArrayList<>();
        if (requestedTypes.contains(ENTITY_TYPE_COMPETITION)) {
            candidates.addAll(competitionCandidates());
        }
        if (requestedTypes.contains(ENTITY_TYPE_MATCH)) {
            candidates.addAll(matchCandidates(teamNames));
        }
        if (requestedTypes.contains(ENTITY_TYPE_PLAYER)) {
            candidates.addAll(playerCandidates());
        }
        if (requestedTypes.contains(ENTITY_TYPE_TEAM)) {
            candidates.addAll(teamCandidates());
        }
        List<PublicSearchResultResponse> results = candidates.stream()
                .filter(candidate -> candidate.searchText().contains(keyword))
                .sorted(this::compareCandidate)
                .map(SearchCandidate::response)
                .toList();
        return new PublicSearchResponse(results);
    }

    private List<SearchCandidate> competitionCandidates() {
        return groupedCurrentSnapshots(ENTITY_TYPE_COMPETITION).entrySet().stream()
                .map(entry -> {
                    Map<String, Object> facts = currentFactsByKey(entry.getValue());
                    Long id = parseEntityId(entry.getKey());
                    PublicSearchResultResponse response = new PublicSearchResultResponse(
                            ENTITY_TYPE_COMPETITION,
                            id,
                            stringFact(facts, "name"),
                            firstNonBlank(stringFact(facts, "season"), stringFact(facts, "type")),
                            "/competitions/" + id
                    );
                    return new SearchCandidate(response, searchText(
                            response.title(),
                            response.subtitle(),
                            stringFact(facts, "host_region")
                    ));
                })
                .toList();
    }

    private List<SearchCandidate> teamCandidates() {
        return groupedCurrentSnapshots(ENTITY_TYPE_TEAM).entrySet().stream()
                .map(entry -> {
                    Map<String, Object> facts = currentFactsByKey(entry.getValue());
                    Long id = parseEntityId(entry.getKey());
                    PublicSearchResultResponse response = new PublicSearchResultResponse(
                            ENTITY_TYPE_TEAM,
                            id,
                            stringFact(facts, "name"),
                            stringFact(facts, "country"),
                            "/teams/" + id
                    );
                    return new SearchCandidate(response, searchText(
                            response.title(),
                            response.subtitle(),
                            stringFact(facts, "coach_name"),
                            stringFact(facts, "formation")
                    ));
                })
                .toList();
    }

    private List<SearchCandidate> playerCandidates() {
        return groupedCurrentSnapshots(ENTITY_TYPE_PLAYER).entrySet().stream()
                .map(entry -> {
                    Map<String, Object> facts = currentFactsByKey(entry.getValue());
                    Long id = parseEntityId(entry.getKey());
                    String position = stringFact(facts, "position");
                    String currentClub = stringFact(facts, "current_club");
                    PublicSearchResultResponse response = new PublicSearchResultResponse(
                            ENTITY_TYPE_PLAYER,
                            id,
                            stringFact(facts, "name"),
                            joinedSubtitle(position, currentClub),
                            "/players/" + id
                    );
                    return new SearchCandidate(response, searchText(
                            response.title(),
                            response.subtitle(),
                            stringFact(facts, "country")
                    ));
                })
                .toList();
    }

    private List<SearchCandidate> matchCandidates(Map<Long, String> teamNames) {
        return groupedCurrentSnapshots(ENTITY_TYPE_MATCH).entrySet().stream()
                .map(entry -> {
                    Map<String, Object> facts = currentFactsByKey(entry.getValue());
                    Long id = parseEntityId(entry.getKey());
                    Long homeTeamId = longFact(facts, "home_team_id");
                    Long awayTeamId = longFact(facts, "away_team_id");
                    String homeTeamName = teamNames.get(homeTeamId);
                    String awayTeamName = teamNames.get(awayTeamId);
                    String title = firstNonBlank(
                            stringFact(facts, "title"),
                            joinedTitle(homeTeamName, awayTeamName)
                    );
                    PublicSearchResultResponse response = new PublicSearchResultResponse(
                            ENTITY_TYPE_MATCH,
                            id,
                            title,
                            joinedSubtitle(stringFact(facts, "match_time"), stringFact(facts, "stage_name")),
                            "/matches/" + id
                    );
                    return new SearchCandidate(response, searchText(
                            response.title(),
                            response.subtitle(),
                            homeTeamName,
                            awayTeamName,
                            stringFact(facts, "venue"),
                            stringFact(facts, "status")
                    ));
                })
                .toList();
    }

    private Map<Long, String> currentTeamNamesById() {
        Map<Long, String> namesById = new LinkedHashMap<>();
        for (Map.Entry<String, List<PublicationSnapshot>> entry : groupedCurrentSnapshots(ENTITY_TYPE_TEAM).entrySet()) {
            Map<String, Object> facts = currentFactsByKey(entry.getValue());
            namesById.put(parseEntityId(entry.getKey()), stringFact(facts, "name"));
        }
        return namesById;
    }

    private Set<String> requestedTypes(String rawTypes) {
        if (!StringUtils.hasText(rawTypes)) {
            return DEFAULT_TYPES;
        }
        Set<String> types = new LinkedHashSet<>();
        for (String item : rawTypes.split(",")) {
            String normalized = item.trim().toUpperCase(Locale.ROOT);
            if (StringUtils.hasText(normalized)) {
                types.add(normalized);
            }
        }
        return types;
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
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "public search numeric fact is invalid");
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
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "failed to deserialize public search snapshot");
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
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "public search entityId is invalid");
        }
    }

    private String normalizeKeyword(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return "";
        }
        return keyword.trim().toLowerCase(Locale.ROOT);
    }

    private String searchText(String... parts) {
        return String.join(" ", nonBlankParts(parts)).toLowerCase(Locale.ROOT);
    }

    private List<String> nonBlankParts(String... parts) {
        List<String> result = new ArrayList<>();
        for (String part : parts) {
            if (StringUtils.hasText(part)) {
                result.add(part);
            }
        }
        return result;
    }

    private String firstNonBlank(String first, String second) {
        if (StringUtils.hasText(first)) {
            return first;
        }
        return second;
    }

    private String joinedTitle(String homeTeamName, String awayTeamName) {
        if (StringUtils.hasText(homeTeamName) && StringUtils.hasText(awayTeamName)) {
            return homeTeamName + " vs " + awayTeamName;
        }
        return firstNonBlank(homeTeamName, awayTeamName);
    }

    private String joinedSubtitle(String first, String second) {
        if (StringUtils.hasText(first) && StringUtils.hasText(second)) {
            return first + " · " + second;
        }
        return firstNonBlank(first, second);
    }

    private int compareCandidate(SearchCandidate left, SearchCandidate right) {
        int typeComparison = Integer.compare(
                TYPE_ORDER.getOrDefault(left.response().type(), 99),
                TYPE_ORDER.getOrDefault(right.response().type(), 99)
        );
        if (typeComparison != 0) {
            return typeComparison;
        }
        String leftTitle = left.response().title() == null ? "" : left.response().title();
        String rightTitle = right.response().title() == null ? "" : right.response().title();
        int titleComparison = leftTitle.compareToIgnoreCase(rightTitle);
        if (titleComparison != 0) {
            return titleComparison;
        }
        return left.response().id().compareTo(right.response().id());
    }

    private record SearchCandidate(PublicSearchResultResponse response, String searchText) {
    }
}
