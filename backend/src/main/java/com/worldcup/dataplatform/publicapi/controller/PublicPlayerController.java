package com.worldcup.dataplatform.publicapi.controller;

import com.worldcup.dataplatform.common.api.ApiResponse;
import com.worldcup.dataplatform.publicapi.dto.PublicPlayerResponse;
import com.worldcup.dataplatform.publicapi.service.PublicPlayerService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PublicPlayerController {

    private final PublicPlayerService publicPlayerService;

    public PublicPlayerController(PublicPlayerService publicPlayerService) {
        this.publicPlayerService = publicPlayerService;
    }

    @GetMapping("/api/public/players/{playerId}")
    public ApiResponse<PublicPlayerResponse> findPlayer(@PathVariable Long playerId) {
        return ApiResponse.ok(publicPlayerService.findById(playerId));
    }
}
