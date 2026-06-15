package com.worldcup.dataplatform.publicapi.controller;

import com.worldcup.dataplatform.common.api.ApiResponse;
import com.worldcup.dataplatform.common.pagination.PageResult;
import com.worldcup.dataplatform.publicapi.dto.PublicCompetitionMatchResponse;
import com.worldcup.dataplatform.publicapi.dto.PublicCompetitionQuery;
import com.worldcup.dataplatform.publicapi.dto.PublicCompetitionResponse;
import com.worldcup.dataplatform.publicapi.service.PublicCompetitionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PublicCompetitionController {

    private final PublicCompetitionService publicCompetitionService;

    public PublicCompetitionController(PublicCompetitionService publicCompetitionService) {
        this.publicCompetitionService = publicCompetitionService;
    }

    @GetMapping("/api/public/competitions")
    public ApiResponse<PageResult<PublicCompetitionResponse>> findCompetitions(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String season,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize
    ) {
        return ApiResponse.ok(publicCompetitionService.findPage(new PublicCompetitionQuery(
                type,
                status,
                season,
                page,
                pageSize
        )));
    }

    @GetMapping("/api/public/competitions/{competitionId}")
    public ApiResponse<PublicCompetitionResponse> findCompetition(@PathVariable Long competitionId) {
        return ApiResponse.ok(publicCompetitionService.findById(competitionId));
    }

    @GetMapping("/api/public/competitions/{competitionId}/matches")
    public ApiResponse<PageResult<PublicCompetitionMatchResponse>> findCompetitionMatches(
            @PathVariable Long competitionId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize
    ) {
        return ApiResponse.ok(publicCompetitionService.findMatches(
                competitionId,
                status,
                page,
                pageSize
        ));
    }
}
