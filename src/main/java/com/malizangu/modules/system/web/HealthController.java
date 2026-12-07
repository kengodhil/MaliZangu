package com.malizangu.modules.system.web;

import com.malizangu.common.api.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/system")
public class HealthController {

    @GetMapping("/info")
    public ApiResponse<Map<String, String>> info() {
        return ApiResponse.ok(Map.of(
                "application", "Mali Zangu",
                "description", "GIS-enabled Property & Real Estate Asset Management SaaS",
                "market", "Tanzania",
                "version", "0.1.0-SNAPSHOT"
        ));
    }
}
