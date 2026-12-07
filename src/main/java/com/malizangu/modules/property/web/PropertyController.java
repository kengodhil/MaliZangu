package com.malizangu.modules.property.web;

import com.malizangu.common.api.ApiResponse;
import com.malizangu.modules.property.dto.CreatePropertyRequest;
import com.malizangu.modules.property.dto.PropertyResponse;
import com.malizangu.modules.property.service.PropertyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/properties")
@RequiredArgsConstructor
@Tag(name = "Properties")
public class PropertyController {

    private final PropertyService propertyService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a new property")
    public ApiResponse<PropertyResponse> create(@Valid @RequestBody CreatePropertyRequest request) {
        return ApiResponse.ok("Property registered", propertyService.create(request));
    }

    @GetMapping
    @Operation(summary = "List properties (optional region filter)")
    public ApiResponse<List<PropertyResponse>> list(@RequestParam(required = false) String region) {
        if (region != null && !region.isBlank()) {
            return ApiResponse.ok(propertyService.listByRegion(region.trim()));
        }
        return ApiResponse.ok(propertyService.listAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get property by ID")
    public ApiResponse<PropertyResponse> get(@PathVariable UUID id) {
        return ApiResponse.ok(propertyService.getById(id));
    }

    @GetMapping(value = "/geojson", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "GeoJSON FeatureCollection of properties with coordinates (for Leaflet)")
    public String geoJson() {
        return propertyService.toGeoJsonFeatureCollection();
    }
}
