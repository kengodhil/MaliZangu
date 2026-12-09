package com.malizangu.modules.tenant.web;

import com.malizangu.common.api.ApiResponse;
import com.malizangu.modules.tenant.dto.CreateTenantRequest;
import com.malizangu.modules.tenant.dto.TenantResponse;
import com.malizangu.modules.tenant.service.TenantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tenants")
@RequiredArgsConstructor
@Tag(name = "Tenants")
public class TenantController {

    private final TenantService tenantService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a tenant")
    public ApiResponse<TenantResponse> create(@Valid @RequestBody CreateTenantRequest request) {
        return ApiResponse.ok("Tenant registered", tenantService.create(request));
    }

    @GetMapping
    @Operation(summary = "List all tenants")
    public ApiResponse<List<TenantResponse>> list() {
        return ApiResponse.ok(tenantService.listAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get tenant by id")
    public ApiResponse<TenantResponse> get(@PathVariable UUID id) {
        return ApiResponse.ok(tenantService.get(id));
    }
}
