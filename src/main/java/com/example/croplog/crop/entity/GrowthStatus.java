package com.example.croplog.crop.entity;

/** 작물의 현재 생육 상태 */
public enum GrowthStatus {

    GROWING("생육 중"),
    HARVESTED("수확 완료"),
    DISCARDED("폐기");

    private final String label;

    GrowthStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
