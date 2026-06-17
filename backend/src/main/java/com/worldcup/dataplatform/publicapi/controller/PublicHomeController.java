package com.worldcup.dataplatform.publicapi.controller;

import com.worldcup.dataplatform.common.api.ApiResponse;
import com.worldcup.dataplatform.publicapi.dto.PublicHomeOverviewResponse;
import com.worldcup.dataplatform.publicapi.service.PublicHomeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PublicHomeController {

    private final PublicHomeService publicHomeService;

    public PublicHomeController(PublicHomeService publicHomeService) {
        this.publicHomeService = publicHomeService;
    }

    @GetMapping("/api/public/home/overview")
    public ApiResponse<PublicHomeOverviewResponse> overview() {
        return ApiResponse.ok(publicHomeService.overview());
    }
}
