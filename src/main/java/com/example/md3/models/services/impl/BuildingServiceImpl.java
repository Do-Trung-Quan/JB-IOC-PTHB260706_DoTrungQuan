package com.example.md3.models.services.impl;

import com.example.md3.exceptions.BadRequestException;
import com.example.md3.exceptions.DuplicateException;
import com.example.md3.exceptions.NotFoundException;
import com.example.md3.models.constants.BuildingStatus;
import com.example.md3.models.dto.req.BuildingRequest;
import com.example.md3.models.dto.req.BuildingUpdateRequest;
import com.example.md3.models.dto.res.BuildingResponse;
import com.example.md3.models.dto.res.PageResponse;
import com.example.md3.models.entities.Building;
import com.example.md3.models.repositories.BuildingRepository;
import com.example.md3.models.services.BuildingService;
import com.example.md3.models.services.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BuildingServiceImpl implements BuildingService {

    private final BuildingRepository buildingRepository;
    private final FileStorageService fileStorageService;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<BuildingResponse> findAll(int page, int size) {
        Pageable pageable = buildPageable(page, size);
        Page<BuildingResponse> result = buildingRepository.findAll(pageable).map(BuildingResponse::from);
        return PageResponse.of(result);
    }

    @Override
    @Transactional(readOnly = true)
    public BuildingResponse findById(Long id) {
        return BuildingResponse.from(getBuilding(id));
    }

    @Override
    @Transactional
    public BuildingResponse create(BuildingRequest request) {
        String name = request.getBuildingName().trim();
        if (buildingRepository.existsByBuildingName(name)) {
            throw new DuplicateException("buildingName", "Tên tòa nhà đã tồn tại");
        }

        String designUrl = fileStorageService.store(request.getDesign());

        Building building = Building.builder()
                .buildingName(name)
                .buildingArea(request.getBuildingArea())
                .areaUnit(request.getAreaUnit().trim())
                .startDate(request.getStartDate())
                .time(request.getTime())
                .timeUnit(request.getTimeUnit().trim())
                .design(designUrl)
                .content(request.getContent().trim())
                .status(BuildingStatus.IN_PROGRESS)
                .build();

        return BuildingResponse.from(buildingRepository.save(building));
    }

    @Override
    @Transactional
    public BuildingResponse update(Long id, BuildingUpdateRequest request) {
        Building building = getBuilding(id);

        String name = request.getBuildingName().trim();
        if (buildingRepository.existsByBuildingNameAndIdNot(name, id)) {
            throw new DuplicateException("buildingName", "Tên tòa nhà đã tồn tại");
        }

        if (request.getDesign() != null && !request.getDesign().isEmpty()) {
            building.setDesign(fileStorageService.store(request.getDesign()));
        }

        building.setBuildingName(name);
        building.setBuildingArea(request.getBuildingArea());
        building.setAreaUnit(request.getAreaUnit().trim());
        building.setStartDate(request.getStartDate());
        building.setTime(request.getTime());
        building.setTimeUnit(request.getTimeUnit().trim());
        building.setContent(request.getContent().trim());

        return BuildingResponse.from(buildingRepository.save(building));
    }

    @Override
    @Transactional
    public BuildingResponse changeStatus(Long id, Short status) {
        if (!BuildingStatus.isValid(status)) {
            throw new BadRequestException("status", "Trạng thái chỉ nhận giá trị 0, 1 hoặc 2");
        }
        Building building = getBuilding(id);
        if (building.getStatus() != null && building.getStatus() == BuildingStatus.COMPLETED) {
            throw new BadRequestException("status", "Tòa nhà đã hoàn thành, không được phép thay đổi trạng thái");
        }
        building.setStatus(status);
        return BuildingResponse.from(buildingRepository.save(building));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<BuildingResponse> search(String name, Short status, int page, int size) {
        if (status != null && !BuildingStatus.isValid(status)) {
            throw new BadRequestException("status", "Trạng thái chỉ nhận giá trị 0, 1 hoặc 2");
        }
        Pageable pageable = buildPageable(page, size);
        String keyword = (name == null || name.isBlank()) ? null : name.trim();

        Page<Building> result;
        if (keyword != null && status != null) {
            result = buildingRepository.findByBuildingNameContainingIgnoreCaseAndStatus(keyword, status, pageable);
        } else if (keyword != null) {
            result = buildingRepository.findByBuildingNameContainingIgnoreCase(keyword, pageable);
        } else if (status != null) {
            result = buildingRepository.findByStatus(status, pageable);
        } else {
            result = buildingRepository.findAll(pageable);
        }
        return PageResponse.of(result.map(BuildingResponse::from));
    }

    private Building getBuilding(Long id) {
        return buildingRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy tòa nhà có mã " + id));
    }

    private Pageable buildPageable(int page, int size) {
        if (page < 0) {
            throw new BadRequestException("page", "Số trang không được nhỏ hơn 0");
        }
        if (size < 1) {
            throw new BadRequestException("size", "Kích thước trang phải lớn hơn 0");
        }
        return PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
    }
}
