package com.malizangu.modules.system.web;

import com.malizangu.common.api.ApiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/system")
public class HealthController {

    @Value("${malizangu.mapbox.access-token:}")
    private String mapboxAccessToken;

    @Value("${malizangu.mapbox.style:mapbox://styles/mapbox/streets-v12}")
    private String mapboxStyle;

    @GetMapping("/info")
    public ApiResponse<Map<String, String>> info() {
        return ApiResponse.ok(Map.of(
                "application", "Mali Zangu",
                "description", "GIS-enabled Property & Real Estate Asset Management SaaS",
                "market", "Tanzania",
                "version", "0.1.0-SNAPSHOT"
        ));
    }

    /** Public map settings for the dashboard (pk.* tokens are designed for client use). */
    @GetMapping("/map-config")
    public ApiResponse<Map<String, Object>> mapConfig() {
        Map<String, Object> cfg = new LinkedHashMap<>();
        cfg.put("provider", "mapbox");
        cfg.put("accessToken", mapboxAccessToken == null ? "" : mapboxAccessToken.trim());
        cfg.put("style", mapboxStyle);
        cfg.put("center", Map.of("lat", -6.7924, "lng", 39.2083));
        cfg.put("zoom", 12);
        cfg.put("enabled", mapboxAccessToken != null && !mapboxAccessToken.isBlank());
        return ApiResponse.ok(cfg);
    }
}
