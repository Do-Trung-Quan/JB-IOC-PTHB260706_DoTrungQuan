package com.example.md3.controllers;

import com.example.md3.models.dto.req.BuildingRequest;
import com.example.md3.models.dto.req.BuildingUpdateRequest;
import com.example.md3.models.dto.res.ApiResponse;
import com.example.md3.models.dto.res.BuildingResponse;
import com.example.md3.models.dto.res.PageResponse;
import com.example.md3.models.services.BuildingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/buildings")
@RequiredArgsConstructor
public class BuildingController {

    private static final int PAGE_SIZE = 5;

    private final BuildingService buildingService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<BuildingResponse>>> findAll(
            @RequestParam(defaultValue = "0") int page) {
        PageResponse<BuildingResponse> data = buildingService.findAll(page, PAGE_SIZE);
        return ResponseEntity.ok(ApiResponse.success(data, "Lấy danh sách tòa nhà thành công", HttpStatus.OK));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResponse<BuildingResponse>>> search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Short status,
            @RequestParam(defaultValue = "0") int page) {
        PageResponse<BuildingResponse> data = buildingService.search(name, status, page, PAGE_SIZE);
        return ResponseEntity.ok(ApiResponse.success(data, "Tìm kiếm tòa nhà thành công", HttpStatus.OK));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BuildingResponse>> findById(@PathVariable Long id) {
        BuildingResponse data = buildingService.findById(id);
        return ResponseEntity.ok(ApiResponse.success(data, "Lấy thông tin tòa nhà thành công", HttpStatus.OK));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<BuildingResponse>> create(@Valid @ModelAttribute BuildingRequest request) {
        BuildingResponse data = buildingService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(data, "Thêm mới tòa nhà thành công", HttpStatus.CREATED));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<BuildingResponse>> update(@PathVariable Long id,
                                                                @Valid @ModelAttribute BuildingUpdateRequest request) {
        BuildingResponse data = buildingService.update(id, request);
        return ResponseEntity.ok(ApiResponse.success(data, "Cập nhật tòa nhà thành công", HttpStatus.OK));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<BuildingResponse>> changeStatus(@PathVariable Long id,
                                                                      @RequestParam Short status) {
        BuildingResponse data = buildingService.changeStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success(data, "Thay đổi trạng thái tòa nhà thành công", HttpStatus.OK));
    }
}
