package com.worldcup.dataplatform.adminentity.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.worldcup.dataplatform.adminentity.dto.AdminEntityFactResponse;
import com.worldcup.dataplatform.adminentity.dto.AdminEntityQuery;
import com.worldcup.dataplatform.adminentity.dto.AdminEntityResponse;
import com.worldcup.dataplatform.adminentity.dto.AdminEntityUpsertRequest;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.common.pagination.PageResult;
import com.worldcup.dataplatform.fact.dto.FactCreateRequest;
import com.worldcup.dataplatform.fact.dto.FactMutationContext;
import com.worldcup.dataplatform.fact.mapper.FactMapper;
import com.worldcup.dataplatform.fact.model.Fact;
import com.worldcup.dataplatform.fact.service.FactService;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class AdminEntityService {

    private static final String VALUE_TYPE_OBJECT = "OBJECT";
    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;
    private static final Pattern CAMEL_CASE_BOUNDARY = Pattern.compile("([a-z0-9])([A-Z])");

    private static final Map<String, EntityDefinition> ENTITY_DEFINITIONS = Map.of(
            "competition", new EntityDefinition("COMPETITION", Set.of(
                    "name",
                    "type",
                    "season",
                    "host_region",
                    "status",
                    "stage_config",
                    "description"
            )),
            "team", new EntityDefinition("TEAM", Set.of(
                    "name",
                    "country",
                    "group",
                    "coach",
                    "formation",
                    "squad"
            )),
            "player", new EntityDefinition("PLAYER", Set.of(
                    "name",
                    "country",
                    "position",
                    "current_club",
                    "market_value",
                    "injury_status",
                    "profile",
                    "role_tags",
                    "capability_metrics",
                    "evidence_summary"
            )),
            "match", new EntityDefinition("MATCH", Set.of(
                    "competition_id",
                    "home_team_id",
                    "away_team_id",
                    "match_time",
                    "venue",
                    "stage_name",
                    "status",
                    "score",
                    "key_events"
            ))
    );

    private final FactMapper factMapper;
    private final FactService factService;
    private final ObjectMapper objectMapper;

    public AdminEntityService(FactMapper factMapper, FactService factService, ObjectMapper objectMapper) {
        this.factMapper = factMapper;
        this.factService = factService;
        this.objectMapper = objectMapper;
    }

    public PageResult<AdminEntityResponse> findPage(AdminEntityQuery query) {
        EntityDefinition definition = definitionFor(query.entityType());
        int page = normalizePage(query.page());
        int pageSize = normalizePageSize(query.pageSize());
        String keyword = trimToNull(query.keyword());
        int offset = (page - 1) * pageSize;

        long total = factMapper.countEntitiesByType(definition.factEntityType(), keyword);
        List<AdminEntityResponse> entities = groupedEntityResponses(
                definition,
                factMapper.selectEntityPage(definition.factEntityType(), keyword, pageSize, offset)
        );
        return PageResult.of(page, pageSize, total, entities);
    }

    public AdminEntityResponse findById(String entityType, String entityId) {
        EntityDefinition definition = definitionFor(entityType);
        String normalizedEntityId = requireText(entityId, "entityId is required");
        List<Fact> facts = factMapper.selectByEntity(definition.factEntityType(), normalizedEntityId);
        if (facts.isEmpty()) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "admin entity not found");
        }
        return entityResponse(definition, normalizedEntityId, facts);
    }

    @Transactional
    public AdminEntityResponse create(
            String entityType,
            AdminEntityUpsertRequest request,
            FactMutationContext context
    ) {
        EntityDefinition definition = definitionFor(entityType);
        validateRequest(request, true);
        String entityId = requireText(request.entityId(), "entityId is required");
        createDraftFacts(definition, entityId, request, context);
        return findById(definition.factEntityType(), entityId);
    }

    @Transactional
    public AdminEntityResponse update(
            String entityType,
            String entityId,
            AdminEntityUpsertRequest request,
            FactMutationContext context
    ) {
        EntityDefinition definition = definitionFor(entityType);
        String normalizedEntityId = requireText(entityId, "entityId is required");
        validateRequest(request, false);
        createDraftFacts(definition, normalizedEntityId, request, context);
        return findById(definition.factEntityType(), normalizedEntityId);
    }

    private void createDraftFacts(
            EntityDefinition definition,
            String entityId,
            AdminEntityUpsertRequest request,
            FactMutationContext context
    ) {
        for (Map.Entry<String, Object> entry : normalizedFields(definition, request.fields()).entrySet()) {
            Object value = entry.getValue();
            if (value == null) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "field value is required");
            }
            factService.create(new FactCreateRequest(
                    definition.factEntityType(),
                    entityId,
                    entry.getKey(),
                    VALUE_TYPE_OBJECT,
                    factValue(value),
                    null,
                    trimToNull(request.sourceHash()),
                    request.confidence(),
                    summaryOrDefault(definition, entry.getKey(), request.summary())
            ), context);
        }
    }

    private List<AdminEntityResponse> groupedEntityResponses(EntityDefinition definition, List<Fact> facts) {
        Map<String, List<Fact>> groupedFacts = new LinkedHashMap<>();
        for (Fact fact : facts) {
            groupedFacts.computeIfAbsent(fact.getEntityId(), ignored -> new ArrayList<>()).add(fact);
        }
        return groupedFacts.entrySet().stream()
                .map(entry -> entityResponse(definition, entry.getKey(), entry.getValue()))
                .toList();
    }

    private AdminEntityResponse entityResponse(EntityDefinition definition, String entityId, List<Fact> facts) {
        Map<String, Object> fields = new LinkedHashMap<>();
        List<AdminEntityFactResponse> factResponses = new ArrayList<>();
        LocalDateTime updatedAt = null;
        String reviewState = null;
        String publishState = null;

        for (Fact fact : facts) {
            Object valueJson = fromJson(fact.getValueJson());
            fields.putIfAbsent(fact.getFactKey(), fieldValue(valueJson));
            factResponses.add(new AdminEntityFactResponse(
                    fact.getId(),
                    fact.getFactKey(),
                    fact.getValueType(),
                    valueJson,
                    fact.getConfidence(),
                    fact.getReviewState(),
                    fact.getPublishState(),
                    fact.getCurrentVersion(),
                    fact.getSummary(),
                    fact.getUpdatedAt()
            ));
            if (updatedAt == null || fact.getUpdatedAt().isAfter(updatedAt)) {
                updatedAt = fact.getUpdatedAt();
                reviewState = fact.getReviewState();
                publishState = fact.getPublishState();
            }
        }

        return new AdminEntityResponse(
                definition.factEntityType(),
                entityId,
                displayName(entityId, fields),
                reviewState,
                publishState,
                fields,
                factResponses,
                updatedAt
        );
    }

    private EntityDefinition definitionFor(String entityType) {
        String normalized = normalizeEntityType(entityType);
        EntityDefinition definition = ENTITY_DEFINITIONS.get(normalized);
        if (definition == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "entityType is invalid");
        }
        return definition;
    }

    private void validateRequest(AdminEntityUpsertRequest request, boolean entityIdRequired) {
        if (request == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "entity request is required");
        }
        if (entityIdRequired) {
            requireText(request.entityId(), "entityId is required");
        }
        if (request.fields() == null || request.fields().isEmpty()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "fields are required");
        }
    }

    private Map<String, Object> normalizedFields(EntityDefinition definition, Map<String, Object> fields) {
        Map<String, Object> normalizedFields = new LinkedHashMap<>();
        fields.forEach((field, value) -> {
            String factKey = normalizeFactKey(field);
            if (!definition.allowedFactKeys().contains(factKey)) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "field is not supported for entityType");
            }
            normalizedFields.put(factKey, value);
        });
        return normalizedFields;
    }

    private Object factValue(Object value) {
        if (value instanceof Map<?, ?> || value instanceof Collection<?>) {
            return value;
        }
        return Map.of("value", value);
    }

    private Object fieldValue(Object valueJson) {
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

    private String displayName(String entityId, Map<String, Object> fields) {
        Object name = fields.get("name");
        if (name != null && StringUtils.hasText(String.valueOf(name))) {
            return String.valueOf(name);
        }
        Object title = fields.get("title");
        if (title != null && StringUtils.hasText(String.valueOf(title))) {
            return String.valueOf(title);
        }
        return entityId;
    }

    private String normalizeEntityType(String entityType) {
        String normalized = requireText(entityType, "entityType is required")
                .toLowerCase(Locale.ROOT)
                .replace("-", "_");
        return switch (normalized) {
            case "competition", "competitions", "COMPETITION" -> "competition";
            case "team", "teams", "TEAM" -> "team";
            case "player", "players", "PLAYER" -> "player";
            case "match", "matches", "MATCH" -> "match";
            default -> normalized;
        };
    }

    private String normalizeFactKey(String field) {
        String normalized = requireText(field, "field is required")
                .replace("-", "_");
        normalized = CAMEL_CASE_BOUNDARY.matcher(normalized).replaceAll("$1_$2");
        return normalized.toLowerCase(Locale.ROOT);
    }

    private String summaryOrDefault(EntityDefinition definition, String factKey, String summary) {
        if (StringUtils.hasText(summary)) {
            return summary.trim();
        }
        return "Admin " + definition.factEntityType().toLowerCase(Locale.ROOT) + " " + factKey + " draft";
    }

    private Object fromJson(String json) {
        try {
            return objectMapper.readValue(json, Object.class);
        } catch (JsonProcessingException exception) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "failed to deserialize entity fact value");
        }
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, message);
        }
        return value.trim();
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

    private record EntityDefinition(String factEntityType, Set<String> allowedFactKeys) {
    }
}
