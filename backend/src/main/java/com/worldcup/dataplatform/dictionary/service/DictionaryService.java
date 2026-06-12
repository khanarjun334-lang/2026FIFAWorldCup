package com.worldcup.dataplatform.dictionary.service;

import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.dictionary.dto.DictionaryItemResponse;
import com.worldcup.dataplatform.dictionary.mapper.DictionaryMapper;
import com.worldcup.dataplatform.dictionary.model.DictionaryItem;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class DictionaryService {

    private final DictionaryMapper dictionaryMapper;

    public DictionaryService(DictionaryMapper dictionaryMapper) {
        this.dictionaryMapper = dictionaryMapper;
    }

    public List<DictionaryItemResponse> findEnabledByType(String dictType) {
        if (!StringUtils.hasText(dictType)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "dictType is required");
        }
        return dictionaryMapper.selectEnabledByType(dictType.trim())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public Map<String, List<DictionaryItemResponse>> findAllEnabledGrouped() {
        return dictionaryMapper.selectAllEnabled()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.groupingBy(
                        DictionaryItemResponse::dictType,
                        LinkedHashMap::new,
                        Collectors.toList()
                ));
    }

    public boolean existsEnabled(String dictType, String dictKey) {
        if (!StringUtils.hasText(dictType) || !StringUtils.hasText(dictKey)) {
            return false;
        }
        return dictionaryMapper.countEnabledByTypeAndKey(dictType.trim(), dictKey.trim()) > 0;
    }

    private DictionaryItemResponse toResponse(DictionaryItem item) {
        return new DictionaryItemResponse(
                item.getId(),
                item.getDictType(),
                item.getDictKey(),
                item.getDictValue(),
                item.getSortOrder()
        );
    }
}
