package com.worldcup.dataplatform.publicapi.controller;

import com.worldcup.dataplatform.common.api.ApiResponse;
import com.worldcup.dataplatform.common.pagination.PageResult;
import com.worldcup.dataplatform.publicapi.dto.PublicTeamResponse;
import com.worldcup.dataplatform.publicapi.dto.PublicTeamScheduleMatchResponse;
import com.worldcup.dataplatform.publicapi.dto.PublicTeamSquadResponse;
import com.worldcup.dataplatform.publicapi.service.PublicTeamService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PublicTeamController {

    private final PublicTeamService publicTeamService;

    public PublicTeamController(PublicTeamService publicTeamService) {
        this.publicTeamService = publicTeamService;
    }

    @GetMapping("/api/public/teams/{teamId}")
    public ApiResponse<PublicTeamResponse> findTeam(@PathVariable Long teamId) {
        return ApiResponse.ok(publicTeamService.findById(teamId));
    }

    @GetMapping("/api/public/teams/{teamId}/squad")
    public ApiResponse<PublicTeamSquadResponse> findTeamSquad(@PathVariable Long teamId) {
        return ApiResponse.ok(publicTeamService.findSquad(teamId));
    }

    @GetMapping("/api/public/teams/{teamId}/schedule")
    public ApiResponse<PageResult<PublicTeamScheduleMatchResponse>> findTeamSchedule(
            @PathVariable Long teamId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize
    ) {
        return ApiResponse.ok(publicTeamService.findSchedule(teamId, page, pageSize));
    }
}
