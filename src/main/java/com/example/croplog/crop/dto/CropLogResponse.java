package com.example.croplog.crop.dto;

import com.example.croplog.crop.entity.CropLog;

import java.time.LocalDate;

/** REST API 응답 DTO - Entity를 그대로 내보내지 않는다 */
public record CropLogResponse(
        Long id,
        String crop,
        String bedCode,
        LocalDate plantedDate,
        LocalDate expectedHarvestDate,
        long daysUntilHarvest,
        double temperature,
        int humidity,
        boolean environmentOk,
        String status,
        String memo) {

    public static CropLogResponse from(CropLog log) {
        return new CropLogResponse(
                log.getId(),
                log.getCropType().getLabel(),
                log.getBedCode(),
                log.getPlantedDate(),
                log.getExpectedHarvestDate(),
                log.daysUntilHarvest(LocalDate.now()),
                log.getTemperature(),
                log.getHumidity(),
                log.isEnvironmentOk(),
                log.getStatus().getLabel(),
                log.getMemo());
    }
}
