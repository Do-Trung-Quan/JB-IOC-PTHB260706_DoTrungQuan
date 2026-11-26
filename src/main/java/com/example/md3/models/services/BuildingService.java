package com.example.md3.models.services;

import com.example.md3.models.dto.req.BuildingRequest;
import com.example.md3.models.dto.req.BuildingUpdateRequest;
import com.example.md3.models.dto.res.BuildingResponse;
import com.example.md3.models.dto.res.PageResponse;

public interface BuildingService {

    PageResponse<BuildingResponse> findAll(int page, int size);

    BuildingResponse findById(Long id);

    BuildingResponse create(BuildingRequest request);

    BuildingResponse update(Long id, BuildingUpdateRequest request);

    BuildingResponse changeStatus(Long id, Short status);

    PageResponse<BuildingResponse> search(String name, Short status, int page, int size);
}
