package com.example.md3.models.dto.res;

import com.example.md3.models.entities.Building;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BuildingResponse {
    private Long id;
    private String buildingName;
    private Double buildingArea;
    private String areaUnit;
    private LocalDate startDate;
    private Integer time;
    private String timeUnit;
    private String design;
    private String content;
    private Short status;

    public static BuildingResponse from(Building b) {
        return BuildingResponse.builder()
                .id(b.getId())
                .buildingName(b.getBuildingName())
                .buildingArea(b.getBuildingArea())
                .areaUnit(b.getAreaUnit())
                .startDate(b.getStartDate())
                .time(b.getTime())
                .timeUnit(b.getTimeUnit())
                .design(b.getDesign())
                .content(b.getContent())
                .status(b.getStatus())
                .build();
    }
}
