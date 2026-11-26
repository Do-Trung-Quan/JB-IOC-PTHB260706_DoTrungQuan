package com.example.md3.models.constants;

import java.util.Map;

public final class FieldLabels {
    private FieldLabels() {
    }

    private static final Map<String, String> LABELS = Map.ofEntries(
            Map.entry("id", "Mã tòa nhà"),
            Map.entry("buildingName", "Tên tòa nhà"),
            Map.entry("buildingArea", "Diện tích xây dựng"),
            Map.entry("areaUnit", "Đơn vị diện tích"),
            Map.entry("startDate", "Ngày khởi công"),
            Map.entry("time", "Thời gian xây dựng"),
            Map.entry("timeUnit", "Đơn vị thời gian"),
            Map.entry("design", "Hình ảnh bản thiết kế"),
            Map.entry("content", "Nội dung xây dựng"),
            Map.entry("status", "Trạng thái"),
            Map.entry("name", "Tên tòa nhà"),
            Map.entry("page", "Số trang"),
            Map.entry("size", "Kích thước trang")
    );

    public static String of(String field) {
        return LABELS.getOrDefault(field, field);
    }
}
