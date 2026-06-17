package com.worldcup.dataplatform.projection.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.worldcup.dataplatform.projection.dto.ProjectionIntegrityIssueResponse;
import com.worldcup.dataplatform.projection.dto.ProjectionIntegrityResponse;
import com.worldcup.dataplatform.publication.mapper.PublicationSnapshotMapper;
import com.worldcup.dataplatform.publication.model.PublicationSnapshot;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class ProjectionIntegrityService {

    private static final String ENTITY_TYPE_COMPETITION = "COMPETITION";
    private static final String ENTITY_TYPE_TEAM = "TEAM";
    private static final String ENTITY_TYPE_PLAYER = "PLAYER";
    private static final String ENTITY_TYPE_MATCH = "MATCH";
    private static final String SEVERITY_ERROR = "ERROR";

    private final PublicationSnapshotMapper publicationSnapshotMapper;
    private final ObjectMapper objectMapper;

    public ProjectionIntegrityService(PublicationSnapshotMapper publicationSnapshotMapper, ObjectMapper objectMapper) {
        this.publicationSnapshotMapper = publicationSnapshotMapper;
        this.objectMapper = objectMapper;
    }

    public ProjectionIntegrityResponse checkPublicProjections() {
        List<ProjectionIntegrityIssueResponse> issues = new ArrayList<>();
        Map<String, EntityProjection> competitions = currentEntityProjections(ENTITY_TYPE_COMPETITION, issues);
        Map<String, EntityProjection> teams = currentEntityProjections(ENTITY_TYPE_TEAM, issues);
        Map<String, EntityProjection> players = currentEntityProjections(ENTITY_TYPE_PLAYER, issues);
        Map<String, EntityProjection> matches = currentEntityProjections(ENTITY_TYPE_MATCH, issues);

        checkPlayers(players, issues);
        checkTeamSquads(teams, players, issues);
        checkMatchSchedule(matches, competitions, teams, issues);

        List<ProjectionIntegrityIssueResponse> sortedIssues = issues.stream()
                .sorted(Comparator
                        .comparingInt((ProjectionIntegrityIssueResponse issue) -> entityTypeOrder(issue.entityType()))
                        .thenComparing(ProjectionIntegrityIssueResponse::entityId)
                        .thenComparing(ProjectionIntegrityIssueResponse::field)
                        .thenComparing(issue -> nullToEmpty(issue.referencedEntityId()))
                        .thenComparing(ProjectionIntegrityIssueResponse::message))
                .toList();
        return new ProjectionIntegrityResponse(LocalDateTime.now(), sortedIssues.size(), sortedIssues);
    }

    private Map<String, EntityProjection> currentEntityProjections(
            String entityType,
            List<ProjectionIntegrityIssueResponse> issues
    ) {
        Map<String, EntityProjection> projections = new LinkedHashMap<>();
        for (PublicationSnapshot snapshot : publicationSnapshotMapper.selectCurrentListByEntityType(entityType)) {
            EntityProjection projection = projections.computeIfAbsent(
                    snapshot.getEntityId(),
                    entityId -> new EntityProjection(entityType, entityId)
            );
            projection.rememberSnapshot(snapshot);
            Object valueJson = snapshotValueJson(snapshot, issues);
            if (valueJson != InvalidSnapshotValue.INSTANCE && StringUtils.hasText(snapshot.getFactKey())) {
                projection.addFact(snapshot, valueJson);
            }
        }
        return projections;
    }

    private Object snapshotValueJson(
            PublicationSnapshot snapshot,
            List<ProjectionIntegrityIssueResponse> issues
    ) {
        try {
            Object payload = objectMapper.readValue(snapshot.getSnapshotJson(), Object.class);
            if (payload instanceof Map<?, ?> map && map.containsKey("valueJson")) {
                return map.get("valueJson");
            }
            issues.add(issue(
                    snapshot.getEntityType(),
                    snapshot.getEntityId(),
                    fieldOrSnapshot(snapshot.getFactKey()),
                    "public snapshot payload is missing valueJson",
                    snapshot.getPublicationBatchId(),
                    null,
                    null
            ));
            return InvalidSnapshotValue.INSTANCE;
        } catch (JsonProcessingException exception) {
            issues.add(issue(
                    snapshot.getEntityType(),
                    snapshot.getEntityId(),
                    fieldOrSnapshot(snapshot.getFactKey()),
                    "public snapshot payload is invalid JSON",
                    snapshot.getPublicationBatchId(),
                    null,
                    null
            ));
            return InvalidSnapshotValue.INSTANCE;
        }
    }

    private void checkPlayers(
            Map<String, EntityProjection> players,
            List<ProjectionIntegrityIssueResponse> issues
    ) {
        for (EntityProjection player : players.values()) {
            if (!hasTextFact(player.fact("current_club"))) {
                issues.add(missingIssue(
                        player,
                        "current_club",
                        "player current club projection is missing"
                ));
            }
            if (!hasMarketValue(player.fact("market_value"))) {
                issues.add(missingIssue(
                        player,
                        "market_value",
                        "player market value projection is missing or invalid"
                ));
            }
        }
    }

    private void checkTeamSquads(
            Map<String, EntityProjection> teams,
            Map<String, EntityProjection> players,
            List<ProjectionIntegrityIssueResponse> issues
    ) {
        for (EntityProjection team : teams.values()) {
            if (!team.hasFact("squad")) {
                issues.add(missingIssue(team, "squad", "team squad projection is missing"));
                continue;
            }
            List<String> playerIds = extractSquadPlayerIds(team.fact("squad"), team, issues);
            for (String playerId : playerIds) {
                if (!players.containsKey(playerId)) {
                    issues.add(issue(
                            team.entityType(),
                            team.entityId(),
                            "squad.playerId",
                            "team squad references unpublished player " + playerId,
                            team.publicationBatchIdFor("squad"),
                            ENTITY_TYPE_PLAYER,
                            playerId
                    ));
                }
            }
        }
    }

    private void checkMatchSchedule(
            Map<String, EntityProjection> matches,
            Map<String, EntityProjection> competitions,
            Map<String, EntityProjection> teams,
            List<ProjectionIntegrityIssueResponse> issues
    ) {
        for (EntityProjection match : matches.values()) {
            Long competitionId = requiredLongFact(match, "competition_id", "match competition projection is missing or invalid", issues);
            Long homeTeamId = requiredLongFact(match, "home_team_id", "match home team projection is missing or invalid", issues);
            Long awayTeamId = requiredLongFact(match, "away_team_id", "match away team projection is missing or invalid", issues);
            if (!hasTextFact(match.fact("match_time"))) {
                issues.add(missingIssue(match, "match_time", "match time projection is missing"));
            }

            if (competitionId != null && !competitions.containsKey(String.valueOf(competitionId))) {
                issues.add(issue(
                        match.entityType(),
                        match.entityId(),
                        "competition_id",
                        "match schedule references unpublished competition " + competitionId,
                        match.publicationBatchIdFor("competition_id"),
                        ENTITY_TYPE_COMPETITION,
                        String.valueOf(competitionId)
                ));
            }
            if (homeTeamId != null && !teams.containsKey(String.valueOf(homeTeamId))) {
                issues.add(issue(
                        match.entityType(),
                        match.entityId(),
                        "home_team_id",
                        "match schedule references unpublished home team " + homeTeamId,
                        match.publicationBatchIdFor("home_team_id"),
                        ENTITY_TYPE_TEAM,
                        String.valueOf(homeTeamId)
                ));
            }
            if (awayTeamId != null && !teams.containsKey(String.valueOf(awayTeamId))) {
                issues.add(issue(
                        match.entityType(),
                        match.entityId(),
                        "away_team_id",
                        "match schedule references unpublished away team " + awayTeamId,
                        match.publicationBatchIdFor("away_team_id"),
                        ENTITY_TYPE_TEAM,
                        String.valueOf(awayTeamId)
                ));
            }
        }
    }

    private Long requiredLongFact(
            EntityProjection entity,
            String factKey,
            String message,
            List<ProjectionIntegrityIssueResponse> issues
    ) {
        if (!entity.hasFact(factKey)) {
            issues.add(missingIssue(entity, factKey, message));
            return null;
        }
        Object value = scalarValue(entity.fact(factKey));
        if (value instanceof Number number) {
            return number.longValue();
        }
        if (value instanceof String text && StringUtils.hasText(text)) {
            try {
                return Long.valueOf(text);
            } catch (NumberFormatException exception) {
                issues.add(missingIssue(entity, factKey, message));
                return null;
            }
        }
        issues.add(missingIssue(entity, factKey, message));
        return null;
    }

    private List<String> extractSquadPlayerIds(
            Object squadFact,
            EntityProjection team,
            List<ProjectionIntegrityIssueResponse> issues
    ) {
        List<String> playerIds = new ArrayList<>();
        Object squad = scalarValue(squadFact);
        if (squad instanceof String text && StringUtils.hasText(text)) {
            squad = parseEmbeddedJson(text, team, issues);
        }
        addSquadPlayerIds(squad, team, issues, playerIds);
        return playerIds;
    }

    private void addSquadPlayerIds(
            Object value,
            EntityProjection team,
            List<ProjectionIntegrityIssueResponse> issues,
            List<String> playerIds
    ) {
        if (value == null) {
            return;
        }
        if (value instanceof Collection<?> collection) {
            for (Object item : collection) {
                addSquadPlayerIds(item, team, issues, playerIds);
            }
            return;
        }
        if (value instanceof Map<?, ?> map) {
            Object playerId = firstPresent(map, "playerId", "player_id", "id");
            if (playerId != null) {
                String normalized = stringId(playerId);
                if (normalized == null) {
                    issues.add(issue(
                            team.entityType(),
                            team.entityId(),
                            "squad.playerId",
                            "team squad player id is invalid",
                            team.publicationBatchIdFor("squad"),
                            ENTITY_TYPE_PLAYER,
                            String.valueOf(playerId)
                    ));
                    return;
                }
                playerIds.add(normalized);
                return;
            }
            boolean traversedKnownCollection = false;
            for (String key : List.of("starters", "substitutes", "reserves", "players", "items", "values", "squad")) {
                if (map.containsKey(key)) {
                    traversedKnownCollection = true;
                    addSquadPlayerIds(map.get(key), team, issues, playerIds);
                }
            }
            if (!traversedKnownCollection && !map.isEmpty()) {
                issues.add(issue(
                        team.entityType(),
                        team.entityId(),
                        "squad.playerId",
                        "team squad item is missing player id",
                        team.publicationBatchIdFor("squad"),
                        ENTITY_TYPE_PLAYER,
                        null
                ));
            }
            return;
        }
        String normalized = stringId(value);
        if (normalized != null) {
            playerIds.add(normalized);
            return;
        }
        issues.add(issue(
                team.entityType(),
                team.entityId(),
                "squad",
                "team squad projection structure is invalid",
                team.publicationBatchIdFor("squad"),
                null,
                null
        ));
    }

    private Object parseEmbeddedJson(
            String text,
            EntityProjection team,
            List<ProjectionIntegrityIssueResponse> issues
    ) {
        try {
            return objectMapper.readValue(text, Object.class);
        } catch (JsonProcessingException exception) {
            issues.add(issue(
                    team.entityType(),
                    team.entityId(),
                    "squad",
                    "team squad projection JSON is invalid",
                    team.publicationBatchIdFor("squad"),
                    null,
                    null
            ));
            return null;
        }
    }

    private boolean hasTextFact(Object fact) {
        Object value = scalarValue(fact);
        if (value == null) {
            return false;
        }
        return StringUtils.hasText(String.valueOf(value));
    }

    private boolean hasMarketValue(Object fact) {
        Object value = scalarValue(fact);
        if (value instanceof Map<?, ?> map) {
            value = firstPresent(map, "amount", "value");
        }
        if (value instanceof Number) {
            return true;
        }
        if (value instanceof String text && StringUtils.hasText(text)) {
            try {
                new BigDecimal(text);
                return true;
            } catch (NumberFormatException exception) {
                return false;
            }
        }
        return false;
    }

    private Object scalarValue(Object valueJson) {
        if (valueJson instanceof Map<?, ?> map && map.containsKey("value")) {
            return map.get("value");
        }
        return valueJson;
    }

    private Object firstPresent(Map<?, ?> map, String... keys) {
        for (String key : keys) {
            if (map.containsKey(key)) {
                return map.get(key);
            }
        }
        return null;
    }

    private ProjectionIntegrityIssueResponse missingIssue(
            EntityProjection entity,
            String field,
            String message
    ) {
        return issue(
                entity.entityType(),
                entity.entityId(),
                field,
                message,
                entity.publicationBatchIdFor(field),
                null,
                null
        );
    }

    private ProjectionIntegrityIssueResponse issue(
            String entityType,
            String entityId,
            String field,
            String message,
            String publicationBatchId,
            String referencedEntityType,
            String referencedEntityId
    ) {
        return new ProjectionIntegrityIssueResponse(
                SEVERITY_ERROR,
                entityType,
                entityId,
                field,
                message,
                publicationBatchId,
                referencedEntityType,
                referencedEntityId
        );
    }

    private String stringId(Object value) {
        if (value == null) {
            return null;
        }
        String text = String.valueOf(value);
        if (!StringUtils.hasText(text)) {
            return null;
        }
        return text.trim();
    }

    private String fieldOrSnapshot(String factKey) {
        return StringUtils.hasText(factKey) ? factKey : "snapshot_json";
    }

    private int entityTypeOrder(String entityType) {
        return switch (entityType) {
            case ENTITY_TYPE_PLAYER -> 1;
            case ENTITY_TYPE_TEAM -> 2;
            case ENTITY_TYPE_MATCH -> 3;
            case ENTITY_TYPE_COMPETITION -> 4;
            default -> 99;
        };
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private enum InvalidSnapshotValue {
        INSTANCE
    }

    private static final class EntityProjection {

        private final String entityType;
        private final String entityId;
        private final Map<String, Object> facts = new LinkedHashMap<>();
        private final Map<String, PublicationSnapshot> snapshotsByFactKey = new LinkedHashMap<>();
        private PublicationSnapshot firstSnapshot;

        private EntityProjection(String entityType, String entityId) {
            this.entityType = entityType;
            this.entityId = entityId;
        }

        private String entityType() {
            return entityType;
        }

        private String entityId() {
            return entityId;
        }

        private Object fact(String factKey) {
            return facts.get(factKey);
        }

        private boolean hasFact(String factKey) {
            return facts.containsKey(factKey);
        }

        private void addFact(PublicationSnapshot snapshot, Object valueJson) {
            facts.putIfAbsent(snapshot.getFactKey(), valueJson);
            snapshotsByFactKey.putIfAbsent(snapshot.getFactKey(), snapshot);
        }

        private void rememberSnapshot(PublicationSnapshot snapshot) {
            if (firstSnapshot == null) {
                firstSnapshot = snapshot;
            }
        }

        private String publicationBatchIdFor(String factKey) {
            PublicationSnapshot snapshot = snapshotsByFactKey.get(factKey);
            if (snapshot == null) {
                snapshot = firstSnapshot;
            }
            return snapshot == null ? null : snapshot.getPublicationBatchId();
        }
    }
}
