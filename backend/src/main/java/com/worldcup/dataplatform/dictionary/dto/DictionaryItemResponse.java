package com.worldcup.dataplatform.dictionary.dto;

public record DictionaryItemResponse(
        Long id,
        String dictType,
        String dictKey,
        String dictValue,
        Integer sortOrder
) {
}
