package com.worldcup.dataplatform.publicapi.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.publicapi.dto.PublicCompetitionResponse;
import com.worldcup.dataplatform.publicapi.dto.PublicHomeMetricResponse;
import com.worldcup.dataplatform.publicapi.dto.PublicHomeOverviewResponse;
import com.worldcup.dataplatform.publicapi.dto.PublicMatchResponse;
import com.worldcup.dataplatform.publicapi.dto.PublicSearchResultResponse;
import com.worldcup.dataplatform.publication.mapper.PublicationSnapshotMapper;
import com.worldcup.dataplatform.publication.model.PublicationSnapshot;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class PublicHomeService {

    private static final int COMPETITION_LIMIT = 3;
    private static final int FEATURED_MATCH_LIMIT = 3;
    private static final String ENTITY_TYPE_COMPETITION = "COMPETITION";
    private static final String ENTITY_TYPE_MATCH = "MATCH";
    private static final String ENTITY_TYPE_PLAYER = "PLAYER";
    private static final String ENTITY_TYPE_TEAM = "TEAM";

    private final PublicationSnapshotMapper publicationSnapshotMapper;
    private final ObjectMapper objectMapper;

    public PublicHomeService(PublicationSnapshotMapper publicationSnapshotMapper, ObjectMapper objectMapper) {
        this.publicationSnapshotMapper = publicationSnapshotMapper;
        this.objectMapper = objectMapper;
    }

    public PublicHomeOverviewResponse overview() {
        Map<String, List<PublicationSnapshot>> competitionSnapshots = groupedCurrentSnapshots(ENTITY_TYPE_COMPETITION);
        Map<String, List<PublicationSnapshot>> teamSnapshots = groupedCurrentSnapshots(ENTITY_TYPE_TEAM);
        Map<String, List<PublicationSnapshot>> playerSnapshots = groupedCurrentSnapshots(ENTITY_TYPE_PLAYER);
        Map<String, List<PublicationSnapshot>> matchSnapshots = groupedCurrentSnapshots(ENTITY_TYPE_MATCH);

        Map<Long, String> teamNames = teamNamesById(teamSnapshots);
        List<PublicCompetitionResponse> competitions = competitionSnapshots.entrySet().stream()
                .map(entry -> toCompetitionResponse(entry.getKey(), entry.getValue()))
                .sorted(this::compareCompetition)
                .limit(COMPETITION_LIMIT)
                .toList();
        List<PublicMatchResponse> upcomingMatches = matchSnapshots.entrySet().stream()
                .map(entry -> toMatchResponse(entry.getKey(), entry.getValue(), teamNames))
                .filter(this::isUpcomingMatch)
                .sorted(this::compareMatch)
                .toList();
        List<PublicMatchResponse> featuredMatches = upcomingMatches.stream()
                .limit(FEATURED_MATCH_LIMIT)
                .toList();

        return new PublicHomeOverviewResponse(
                List.of(
                        new PublicHomeMetricResponse("competitions", "Published competitions", competitionSnapshots.size()),
                        new PublicHomeMetricResponse("teams", "Published teams", teamSnapshots.size()),
                        new PublicHomeMetricResponse("players", "Published players", playerSnapshots.size()),
                        new PublicHomeMetricResponse("upcomingMatches", "Upcoming matches", upcomingMatches.size())
                ),
                competitions,
                featuredMatches,
                searchSuggestions(competitions, featuredMatches, playerSnapshots, teamSnapshots)
        );
    }

    private List<PublicSearchResultResponse> searchSuggestions(
            List<PublicCompetitionResponse> competitions,
            List<PublicMatchResponse> featuredMatches,
            Map<String, List<PublicationSnapshot>> playerSnapshots,
            Map<String, List<PublicationSnapshot>> teamSnapshots
    ) {
        List<PublicSearchResultResponse> suggestions = new ArrayList<>();
        competitions.stream()
                .findFirst()
                .map(competition -> new PublicSearchResultResponse(
                        ENTITY_TYPE_COMPETITION,
                        competition.id(),
                        competition.name(),
                        joinedSubtitle(competition.season(), competition.type()),
                        "/competitions/" + competition.id()
                ))
                .ifPresent(suggestions::add);
        featuredMatches.stream()
                .findFirst()
                .map(match -> new PublicSearchResultResponse(
                        ENTITY_TYPE_MATCH,
                        match.id(),
                        joinedTitle(match.homeTeamName(), match.awayTeamName()),
                        joinedSubtitle(match.stageName(), match.venue()),
                        "/matches/" + match.id()
                ))
                .ifPresent(suggestions::add);
        playerSnapshots.entrySet().stream()
                .map(entry -> playerSuggestion(entry.getKey(), entry.getValue()))
                .sorted(this::compareSuggestion)
                .findFirst()
                .ifPresent(suggestions::add);
        teamSnapshots.entrySet().stream()
                .map(entry -> teamSuggestion(entry.getKey(), entry.getValue()))
                .sorted(this::compareSuggestion)
                .findFirst()
                .ifPresent(suggestions::add);
        return List.copyOf(suggestions);
    }

    private PublicSearchResultResponse playerSuggestion(String entityId, List<PublicationSnapshot> snapshots) {
        Map<String, Object> facts = currentFactsByKey(snapshots);
        Long id = parseEntityId(entityId, "public home player entityId is invalid");
        return new PublicSearchResultResponse(
                ENTITY_TYPE_PLAYER,
                id,
                stringFact(facts, "name"),
                joinedSubtitle(stringFact(facts, "position"), stringFact(facts, "current_club")),
                "/players/" + id
        );
    }

    private PublicSearchResultResponse teamSuggestion(String entityId, List<PublicationSnapshot> snapshots) {
        Map<String, Object> facts = currentFactsByKey(snapshots);
        Long id = parseEntityId(entityId, "public home team entityId is invalid");
        return new PublicSearchResultResponse(
                ENTITY_TYPE_TEAM,
                id,
                stringFact(facts, "name"),
                stringFact(facts, "country"),
                "/teams/" + id
        );
    }

    private Map<Long, String> teamNamesById(Map<String, List<PublicationSnapshot>> teamSnapshots) {
        Map<Long, String> namesById = new LinkedHashMap<>();
        for (Map.Entry<String, List<PublicationSnapshot>> entry : teamSnapshots.entrySet()) {
            Map<String, Object> facts = currentFactsByKey(entry.getValue());
            namesById.put(parseEntityId(entry.getKey(), "public home team entityId is invalid"), stringFact(facts, "name"));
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

    private PublicCompetitionResponse toCompetitionResponse(String entityId, List<PublicationSnapshot> snapshots) {
        Map<String, Object> facts = currentFactsByKey(snapshots);
        return new PublicCompetitionResponse(
                parseEntityId(entityId, "public home competition entityId is invalid"),
                stringFact(facts, "name"),
                stringFact(facts, "type"),
                stringFact(facts, "season"),
                stringFact(facts, "host_region"),
                stringFact(facts, "status"),
                objectFact(facts, "stage_config", List.of())
        );
    }

    private PublicMatchResponse toMatchResponse(
            String entityId,
            List<PublicationSnapshot> snapshots,
            Map<Long, String> teamNames
    ) {
        Map<String, Object> facts = currentFactsByKey(snapshots);
        Long homeTeamId = longFact(facts, "home_team_id");
        Long awayTeamId = longFact(facts, "away_team_id");
        return new PublicMatchResponse(
                parseEntityId(entityId, "public home match entityId is invalid"),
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

    private Map<String, Object> currentFactsByKey(List<PublicationSnapshot> snapshots) {
        Map<String, Object> facts = new LinkedHashMap<>();
        for (PublicationSnapshot snapshot : snapshots) {
            if (!StringUtils.hasText(snapshot.getFactKey())) {
                throw new BusinessException(ErrorCode.INTERNAL_ERROR, "public snapshot is missing factKey");
            }
            Map<?, ?> payload = asMap(fromJson(snapshot.getSnapshotJson()), "public home snapshot payload is invalid");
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
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "public home numeric fact is invalid");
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
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "failed to deserialize public home snapshot");
        }
    }

    private Map<?, ?> asMap(Object value, String message) {
        if (value instanceof Map<?, ?> map) {
            return map;
        }
        throw new BusinessException(ErrorCode.INTERNAL_ERROR, message);
    }

    private Long parseEntityId(String entityId, String message) {
        try {
            return Long.valueOf(entityId);
        } catch (NumberFormatException exception) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, message);
        }
    }

    private boolean isUpcomingMatch(PublicMatchResponse match) {
        String status = match.status();
        return !"FINISHED".equals(status) && !"CANCELLED".equals(status) && !"POSTPONED".equals(status);
    }

    private int compareCompetition(PublicCompetitionResponse left, PublicCompetitionResponse right) {
        int seasonComparison = nullToEmpty(right.season()).compareTo(nullToEmpty(left.season()));
        if (seasonComparison != 0) {
            return seasonComparison;
        }
        return right.id().compareTo(left.id());
    }

    private int compareMatch(PublicMatchResponse left, PublicMatchResponse right) {
        int matchTimeComparison = nullToLatest(left.matchTime()).compareTo(nullToLatest(right.matchTime()));
        if (matchTimeComparison != 0) {
            return matchTimeComparison;
        }
        return left.id().compareTo(right.id());
    }

    private int compareSuggestion(PublicSearchResultResponse left, PublicSearchResultResponse right) {
        String leftTitle = left.title() == null ? "" : left.title();
        String rightTitle = right.title() == null ? "" : right.title();
        int titleComparison = leftTitle.compareToIgnoreCase(rightTitle);
        if (titleComparison != 0) {
            return titleComparison;
        }
        return left.id().compareTo(right.id());
    }

    private String joinedTitle(String homeTeamName, String awayTeamName) {
        if (StringUtils.hasText(homeTeamName) && StringUtils.hasText(awayTeamName)) {
            return homeTeamName + " vs " + awayTeamName;
        }
        return firstNonBlank(homeTeamName, awayTeamName);
    }

    private String joinedSubtitle(String first, String second) {
        if (StringUtils.hasText(first) && StringUtils.hasText(second)) {
            return first + " - " + second;
        }
        return firstNonBlank(first, second);
    }

    private String firstNonBlank(String first, String second) {
        if (StringUtils.hasText(first)) {
            return first;
        }
        return second;
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private String nullToLatest(String value) {
        return value == null ? "9999-12-31T23:59:59" : value;
    }
}
