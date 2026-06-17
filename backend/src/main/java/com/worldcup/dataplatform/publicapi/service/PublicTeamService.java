package com.worldcup.dataplatform.publicapi.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.common.pagination.PageResult;
import com.worldcup.dataplatform.publicapi.dto.PublicTeamResponse;
import com.worldcup.dataplatform.publicapi.dto.PublicTeamScheduleMatchResponse;
import com.worldcup.dataplatform.publicapi.dto.PublicTeamSquadPlayerResponse;
import com.worldcup.dataplatform.publicapi.dto.PublicTeamSquadResponse;
import com.worldcup.dataplatform.publication.mapper.PublicationSnapshotMapper;
import com.worldcup.dataplatform.publication.model.PublicationSnapshot;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class PublicTeamService {

    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;
    private static final String ENTITY_TYPE_TEAM = "TEAM";
    private static final String ENTITY_TYPE_MATCH = "MATCH";
    private static final String ROLE_STARTER = "STARTER";

    private final PublicationSnapshotMapper publicationSnapshotMapper;
    private final ObjectMapper objectMapper;

    public PublicTeamService(PublicationSnapshotMapper publicationSnapshotMapper, ObjectMapper objectMapper) {
        this.publicationSnapshotMapper = publicationSnapshotMapper;
        this.objectMapper = objectMapper;
    }

    public PublicTeamResponse findById(Long teamId) {
        return readTeam(teamId).response();
    }

    public PublicTeamSquadResponse findSquad(Long teamId) {
        TeamSnapshot team = readTeam(teamId);
        Object squadValue = scalarValue(team.facts().get("squad"));
        if (squadValue instanceof String text && StringUtils.hasText(text)) {
            squadValue = fromJson(text);
        }
        SquadLists squadLists = toSquadLists(squadValue);
        return new PublicTeamSquadResponse(
                team.response().id(),
                team.response().formation(),
                squadLists.starters(),
                squadLists.substitutes()
        );
    }

    public PageResult<PublicTeamScheduleMatchResponse> findSchedule(Long teamId, Integer requestedPage, Integer requestedPageSize) {
        validateTeamId(teamId);
        readTeam(teamId);
        int page = normalizePage(requestedPage);
        int pageSize = normalizePageSize(requestedPageSize);
        Map<Long, String> teamNames = currentTeamNamesById();
        List<PublicTeamScheduleMatchResponse> filtered = groupedCurrentSnapshots(ENTITY_TYPE_MATCH).entrySet().stream()
                .map(entry -> toMatchSnapshot(entry.getKey(), entry.getValue()))
                .filter(match -> teamId.equals(match.homeTeamId()) || teamId.equals(match.awayTeamId()))
                .map(match -> toScheduleResponse(teamId, teamNames, match))
                .sorted(this::compareScheduleMatch)
                .toList();
        int offset = (page - 1) * pageSize;
        long total = filtered.size();
        List<PublicTeamScheduleMatchResponse> pageItems = offset >= filtered.size()
                ? List.of()
                : filtered.subList(offset, Math.min(offset + pageSize, filtered.size()));
        return PageResult.of(page, pageSize, total, pageItems);
    }

    private TeamSnapshot readTeam(Long teamId) {
        validateTeamId(teamId);
        String entityId = String.valueOf(teamId);
        List<PublicationSnapshot> snapshots = publicationSnapshotMapper.selectCurrentListByEntity(ENTITY_TYPE_TEAM, entityId);
        if (snapshots.isEmpty()) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "team not found");
        }
        Map<String, Object> facts = currentFactsByKey(snapshots);
        return new TeamSnapshot(
                new PublicTeamResponse(
                        teamId,
                        longFact(facts, "competition_id"),
                        stringFact(facts, "name"),
                        stringFact(facts, "country"),
                        stringFact(facts, "coach_name"),
                        stringFact(facts, "formation"),
                        stringFact(facts, "publish_status")
                ),
                facts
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

    private MatchSnapshot toMatchSnapshot(String entityId, List<PublicationSnapshot> snapshots) {
        Map<String, Object> facts = currentFactsByKey(snapshots);
        return new MatchSnapshot(
                parseEntityId(entityId),
                longFact(facts, "competition_id"),
                longFact(facts, "home_team_id"),
                longFact(facts, "away_team_id"),
                stringFact(facts, "match_time"),
                stringFact(facts, "stage_name"),
                stringFact(facts, "status")
        );
    }

    private PublicTeamScheduleMatchResponse toScheduleResponse(
            Long teamId,
            Map<Long, String> teamNames,
            MatchSnapshot match
    ) {
        boolean isHome = teamId.equals(match.homeTeamId());
        Long opponentTeamId = isHome ? match.awayTeamId() : match.homeTeamId();
        return new PublicTeamScheduleMatchResponse(
                match.id(),
                match.competitionId(),
                opponentTeamId,
                teamNames.get(opponentTeamId),
                isHome ? "HOME" : "AWAY",
                match.matchTime(),
                match.stageName(),
                match.status()
        );
    }

    private SquadLists toSquadLists(Object value) {
        List<PublicTeamSquadPlayerResponse> starters = new ArrayList<>();
        List<PublicTeamSquadPlayerResponse> substitutes = new ArrayList<>();
        if (value == null) {
            return new SquadLists(List.of(), List.of());
        }
        if (value instanceof Map<?, ?> map) {
            addKnownRolePlayers(starters, map.get("starters"));
            addKnownRolePlayers(substitutes, map.get("substitutes"));
            return new SquadLists(starters, substitutes);
        }
        if (value instanceof List<?> entries) {
            for (Object entry : entries) {
                Map<?, ?> player = asMap(entry, "public team squad item is invalid");
                PublicTeamSquadPlayerResponse response = toSquadPlayer(player);
                if (ROLE_STARTER.equalsIgnoreCase(stringValue(firstPresent(player, "roleType", "role_type")))) {
                    starters.add(response);
                } else {
                    substitutes.add(response);
                }
            }
            return new SquadLists(starters, substitutes);
        }
        throw new BusinessException(ErrorCode.INTERNAL_ERROR, "public team squad is invalid");
    }

    private void addKnownRolePlayers(List<PublicTeamSquadPlayerResponse> target, Object value) {
        if (value == null) {
            return;
        }
        if (!(value instanceof List<?> entries)) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "public team squad group is invalid");
        }
        for (Object entry : entries) {
            target.add(toSquadPlayer(asMap(entry, "public team squad item is invalid")));
        }
    }

    private PublicTeamSquadPlayerResponse toSquadPlayer(Map<?, ?> player) {
        return new PublicTeamSquadPlayerResponse(
                longValue(firstPresent(player, "playerId", "player_id")),
                stringValue(player.get("name")),
                stringValue(player.get("position")),
                integerValue(firstPresent(player, "shirtNumber", "shirt_number")),
                decimalValue(firstPresent(player, "profileScore", "profile_score"))
        );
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
        return longValue(scalarValue(facts.get(factKey)));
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
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "failed to deserialize public snapshot");
        }
    }

    private Map<?, ?> asMap(Object value, String message) {
        if (value instanceof Map<?, ?> map) {
            return map;
        }
        throw new BusinessException(ErrorCode.INTERNAL_ERROR, message);
    }

    private Object firstPresent(Map<?, ?> map, String firstKey, String secondKey) {
        if (map.containsKey(firstKey)) {
            return map.get(firstKey);
        }
        return map.get(secondKey);
    }

    private String stringValue(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private Long longValue(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number number) {
            return number.longValue();
        }
        try {
            return Long.valueOf(String.valueOf(value));
        } catch (NumberFormatException exception) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "public team numeric fact is invalid");
        }
    }

    private Integer integerValue(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number number) {
            return number.intValue();
        }
        try {
            return Integer.valueOf(String.valueOf(value));
        } catch (NumberFormatException exception) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "public team integer fact is invalid");
        }
    }

    private BigDecimal decimalValue(Object value) {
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
                throw new BusinessException(ErrorCode.INTERNAL_ERROR, "public team decimal fact is invalid");
            }
        }
        throw new BusinessException(ErrorCode.INTERNAL_ERROR, "public team decimal fact is invalid");
    }

    private Long parseEntityId(String entityId) {
        try {
            return Long.valueOf(entityId);
        } catch (NumberFormatException exception) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "public team entityId is invalid");
        }
    }

    private int compareScheduleMatch(PublicTeamScheduleMatchResponse left, PublicTeamScheduleMatchResponse right) {
        int matchTimeComparison = nullToLatest(left.matchTime()).compareTo(nullToLatest(right.matchTime()));
        if (matchTimeComparison != 0) {
            return matchTimeComparison;
        }
        return left.matchId().compareTo(right.matchId());
    }

    private String nullToLatest(String value) {
        return value == null ? "9999-12-31T23:59:59" : value;
    }

    private void validateTeamId(Long teamId) {
        if (teamId == null || teamId < 1) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "teamId is invalid");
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

    private record TeamSnapshot(PublicTeamResponse response, Map<String, Object> facts) {
    }

    private record MatchSnapshot(
            Long id,
            Long competitionId,
            Long homeTeamId,
            Long awayTeamId,
            String matchTime,
            String stageName,
            String status
    ) {
    }

    private record SquadLists(
            List<PublicTeamSquadPlayerResponse> starters,
            List<PublicTeamSquadPlayerResponse> substitutes
    ) {
    }
}
