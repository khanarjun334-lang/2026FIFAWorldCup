package com.worldcup.dataplatform.publicapi.controller;

import com.worldcup.dataplatform.common.api.ApiResponse;
import com.worldcup.dataplatform.common.pagination.PageResult;
import com.worldcup.dataplatform.publicapi.dto.PublicMatchQuery;
import com.worldcup.dataplatform.publicapi.dto.PublicMatchResponse;
import com.worldcup.dataplatform.publicapi.service.PublicMatchService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PublicMatchController {

    private final PublicMatchService publicMatchService;

    public PublicMatchController(PublicMatchService publicMatchService) {
        this.publicMatchService = publicMatchService;
    }

    @GetMapping("/api/public/matches")
    public ApiResponse<PageResult<PublicMatchResponse>> findMatches(
            @RequestParam(required = false) Long competitionId,
            @RequestParam(required = false) Long teamId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize
    ) {
        return ApiResponse.ok(publicMatchService.findPage(new PublicMatchQuery(
                competitionId,
                teamId,
                status,
                page,
                pageSize
        )));
    }

    @GetMapping("/api/public/matches/{matchId}")
    public ApiResponse<PublicMatchResponse> findMatch(@PathVariable Long matchId) {
        return ApiResponse.ok(publicMatchService.findById(matchId));
    }
}
