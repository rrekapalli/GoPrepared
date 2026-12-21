package com.goprepared.api.web;

import com.goprepared.api.service.PartnerPreparationService;
import com.goprepared.api.web.dto.ApiDtos.PublicPreparationRequest;
import jakarta.validation.Valid;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/public")
@RequiredArgsConstructor
public class PublicPreparationController {

    private final PartnerPreparationService partnerPreparationService;

    @PostMapping("/preparations")
    public Map<String, Object> prepare(
            @RequestHeader(value = "X-Api-Key", required = false) String apiKey,
            @Valid @RequestBody PublicPreparationRequest request) {
        return partnerPreparationService.prepare(apiKey, request.query());
    }
}
