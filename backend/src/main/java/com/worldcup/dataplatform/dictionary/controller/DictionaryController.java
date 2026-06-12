package com.worldcup.dataplatform.dictionary.controller;

import com.worldcup.dataplatform.common.api.ApiResponse;
import com.worldcup.dataplatform.dictionary.dto.DictionaryItemResponse;
import com.worldcup.dataplatform.dictionary.service.DictionaryService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DictionaryController {

    private final DictionaryService dictionaryService;

    public DictionaryController(DictionaryService dictionaryService) {
        this.dictionaryService = dictionaryService;
    }

    @GetMapping({"/api/public/dictionaries", "/api/admin/dictionaries"})
    public ApiResponse<List<DictionaryItemResponse>> findByType(@RequestParam String dictType) {
        return ApiResponse.ok(dictionaryService.findEnabledByType(dictType));
    }

    @GetMapping("/api/admin/dictionaries/grouped")
    public ApiResponse<Map<String, List<DictionaryItemResponse>>> findGrouped() {
        return ApiResponse.ok(dictionaryService.findAllEnabledGrouped());
    }
}
