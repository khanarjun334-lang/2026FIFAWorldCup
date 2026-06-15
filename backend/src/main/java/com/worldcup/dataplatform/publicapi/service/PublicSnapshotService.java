package com.worldcup.dataplatform.publicapi.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.common.pagination.PageResult;
import com.worldcup.dataplatform.publicapi.dto.PublicEntitySnapshotResponse;
import com.worldcup.dataplatform.publicapi.dto.PublicSnapshotQuery;
import com.worldcup.dataplatform.publicapi.dto.PublicSnapshotResponse;
import com.worldcup.dataplatform.publication.mapper.PublicationSnapshotMapper;
import com.worldcup.dataplatform.publication.model.PublicationSnapshot;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class PublicSnapshotService {

    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;

    private final PublicationSnapshotMapper publicationSnapshotMapper;
    private final ObjectMapper objectMapper;

    public PublicSnapshotService(PublicationSnapshotMapper publicationSnapshotMapper, ObjectMapper objectMapper) {
        this.publicationSnapshotMapper = publicationSnapshotMapper;
        this.objectMapper = objectMapper;
    }

    public PublicEntitySnapshotResponse findCurrent(String entityType, String entityId) {
        List<PublicSnapshotResponse> snapshots = findCurrentByEntity(entityType, entityId);
        Map<String, Object> facts = new LinkedHashMap<>();
        LocalDateTime updatedAt = null;
        for (PublicSnapshotResponse snapshot : snapshots) {
            if (!StringUtils.hasText(snapshot.factKey())) {
                throw new BusinessException(ErrorCode.INTERNAL_ERROR, "public snapshot is missing factKey");
            }
            facts.put(snapshot.factKey(), snapshot.snapshotJson());
            if (updatedAt == null || snapshot.updatedAt().isAfter(updatedAt)) {
                updatedAt = snapshot.updatedAt();
            }
        }
        return new PublicEntitySnapshotResponse(
                snapshots.getFirst().entityType(),
                snapshots.getFirst().entityId(),
                facts,
                snapshots,
                updatedAt
        );
    }

    public List<PublicSnapshotResponse> findCurrentByEntity(String entityType, String entityId) {
        String normalizedEntityType = requireText(entityType, "entityType is required");
        String normalizedEntityId = requireText(entityId, "entityId is required");
        List<PublicSnapshotResponse> snapshots = publicationSnapshotMapper.selectCurrentListByEntity(
                normalizedEntityType,
                normalizedEntityId
        ).stream()
                .map(this::toResponse)
                .toList();
        if (snapshots.isEmpty()) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "current publication snapshots not found");
        }
        return snapshots;
    }

    public PageResult<PublicSnapshotResponse> findCurrentPage(PublicSnapshotQuery query) {
        int page = normalizePage(query.page());
        int pageSize = normalizePageSize(query.pageSize());
        PublicSnapshotQuery normalizedQuery = new PublicSnapshotQuery(
                trimToNull(query.entityType()),
                trimToNull(query.keyword()),
                page,
                pageSize
        );
        int offset = (page - 1) * pageSize;
        long total = publicationSnapshotMapper.countCurrentByQuery(normalizedQuery);
        return PageResult.of(
                page,
                pageSize,
                total,
                publicationSnapshotMapper.selectCurrentPage(normalizedQuery, pageSize, offset)
                        .stream()
                        .map(this::toResponse)
                        .toList()
        );
    }

    private PublicSnapshotResponse toResponse(PublicationSnapshot snapshot) {
        return PublicSnapshotResponse.from(snapshot, publicSnapshotPayload(fromJson(snapshot.getSnapshotJson())));
    }

    private Object publicSnapshotPayload(Object snapshotJson) {
        if (!(snapshotJson instanceof Map<?, ?> snapshotMap)) {
            return snapshotJson;
        }
        Map<String, Object> publicPayload = new LinkedHashMap<>();
        snapshotMap.forEach((key, value) -> {
            if (key instanceof String text && !"sourceFactId".equals(text)) {
                publicPayload.put(text, value);
            }
        });
        return publicPayload;
    }

    private Object fromJson(String json) {
        try {
            return objectMapper.readValue(json, Object.class);
        } catch (JsonProcessingException exception) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "failed to deserialize public snapshot");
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
}
