package com.worldcup.dataplatform.publicapi.controller;

import com.worldcup.dataplatform.common.api.ApiResponse;
import com.worldcup.dataplatform.publicapi.dto.PublicSearchResponse;
import com.worldcup.dataplatform.publicapi.service.PublicSearchService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PublicSearchController {

    private final PublicSearchService publicSearchService;

    public PublicSearchController(PublicSearchService publicSearchService) {
        this.publicSearchService = publicSearchService;
    }

    @GetMapping("/api/public/search")
    public ApiResponse<PublicSearchResponse> search(
            @RequestParam(name = "q", required = false) String keyword,
            @RequestParam(required = false) String types
    ) {
        return ApiResponse.ok(publicSearchService.search(keyword, types));
    }
}
