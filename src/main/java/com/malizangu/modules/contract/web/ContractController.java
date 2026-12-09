package com.malizangu.modules.contract.web;

import com.malizangu.common.api.ApiResponse;
import com.malizangu.modules.contract.dto.ContractResponse;
import com.malizangu.modules.contract.dto.CreateContractRequest;
import com.malizangu.modules.contract.service.ContractService;
import com.malizangu.modules.media.dto.MediaUploadResponse;
import com.malizangu.modules.media.service.CloudinaryMediaService;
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
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/contracts")
@RequiredArgsConstructor
@Tag(name = "Tenancy Contracts")
public class ContractController {

    private final ContractService contractService;
    private final CloudinaryMediaService mediaService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create tenancy contract")
    public ApiResponse<ContractResponse> create(@Valid @RequestBody CreateContractRequest request) {
        return ApiResponse.ok("Contract created", contractService.create(request));
    }

    @GetMapping
    @Operation(summary = "List contracts")
    public ApiResponse<List<ContractResponse>> list() {
        return ApiResponse.ok(contractService.listAll());
    }

    @GetMapping("/{id}")
    public ApiResponse<ContractResponse> get(@PathVariable UUID id) {
        return ApiResponse.ok(contractService.get(id));
    }

    @PostMapping(value = "/{id}/document", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload contract document (PDF/image) to Cloudinary and link it")
    public ApiResponse<ContractResponse> uploadDocument(
            @PathVariable UUID id,
            @RequestParam("file") MultipartFile file
    ) {
        MediaUploadResponse uploaded = mediaService.uploadAuto(file);
        return ApiResponse.ok("Document attached",
                contractService.attachDocument(id, uploaded.publicId(), uploaded.secureUrl()));
    }
}
