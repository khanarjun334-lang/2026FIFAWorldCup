package com.worldcup.dataplatform.publication.controller;

import com.worldcup.dataplatform.auth.dto.CurrentAdminUserResponse;
import com.worldcup.dataplatform.auth.security.AdminUserContext;
import com.worldcup.dataplatform.common.api.ApiResponse;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.common.pagination.PageResult;
import com.worldcup.dataplatform.common.web.TraceIdHolder;
import com.worldcup.dataplatform.publication.dto.PublicationMutationContext;
import com.worldcup.dataplatform.publication.dto.PublicationPublishRequest;
import com.worldcup.dataplatform.publication.dto.PublicationPublishResponse;
import com.worldcup.dataplatform.publication.dto.PublicationQuery;
import com.worldcup.dataplatform.publication.dto.PublicationRecordResponse;
import com.worldcup.dataplatform.publication.dto.PublicationRollbackRequest;
import com.worldcup.dataplatform.publication.dto.PublicationRollbackResponse;
import com.worldcup.dataplatform.publication.service.PublicationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PublicationController {

    private final PublicationService publicationService;

    public PublicationController(PublicationService publicationService) {
        this.publicationService = publicationService;
    }

    @GetMapping("/api/admin/publications")
    public ApiResponse<PageResult<PublicationRecordResponse>> findPublications(
            @RequestParam(required = false) Long factId,
            @RequestParam(required = false) String publishStatus,
            @RequestParam(required = false) String publicationBatchId,
            @RequestParam(required = false) String publishedBy,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize
    ) {
        return ApiResponse.ok(publicationService.findPage(new PublicationQuery(
                factId,
                publishStatus,
                publicationBatchId,
                publishedBy,
                page,
                pageSize
        )));
    }

    @PostMapping("/api/admin/publications/{factId}/publish")
    public ApiResponse<PublicationPublishResponse> publish(
            @PathVariable Long factId,
            @Valid @RequestBody PublicationPublishRequest request,
            HttpServletRequest servletRequest
    ) {
        return ApiResponse.ok(publicationService.publish(
                factId,
                request,
                mutationContext(servletRequest)
        ));
    }

    @PostMapping("/api/admin/publications/{publicationBatchId}/rollback")
    public ApiResponse<PublicationRollbackResponse> rollback(
            @PathVariable String publicationBatchId,
            @Valid @RequestBody PublicationRollbackRequest request,
            HttpServletRequest servletRequest
    ) {
        return ApiResponse.ok(publicationService.rollback(
                publicationBatchId,
                request,
                mutationContext(servletRequest)
        ));
    }

    private PublicationMutationContext mutationContext(HttpServletRequest request) {
        CurrentAdminUserResponse currentUser = AdminUserContext.current();
        if (currentUser == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "missing access token");
        }
        return new PublicationMutationContext(
                currentUser.username(),
                TraceIdHolder.current(),
                TraceIdHolder.current(),
                request.getRemoteAddr(),
                request.getHeader("User-Agent")
        );
    }
}
