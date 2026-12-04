package com.example.croplog.crop.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Model - 재배 일지 한 건.
 * 검증을 통과한 값만 이 Entity로 만들어져 DB에 저장된다.
 */
@Entity
@Table(name = "crop_logs")
public class CropLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CropType cropType;

    @Column(nullable = false, length = 10)
    private String bedCode;

    @Column(nullable = false)
    private LocalDate plantedDate;

    @Column(nullable = false)
    private LocalDate expectedHarvestDate;

    private double temperature;

    private int humidity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GrowthStatus status;

    @Column(length = 200)
    private String memo;

    protected CropLog() {
    }

    public CropLog(CropType cropType, String bedCode, LocalDate plantedDate, LocalDate expectedHarvestDate,
                   double temperature, int humidity, GrowthStatus status, String memo) {
        update(cropType, bedCode, plantedDate, expectedHarvestDate, temperature, humidity, status, memo);
    }

    public void update(CropType cropType, String bedCode, LocalDate plantedDate, LocalDate expectedHarvestDate,
                       double temperature, int humidity, GrowthStatus status, String memo) {
        this.cropType = cropType;
        this.bedCode = bedCode;
        this.plantedDate = plantedDate;
        this.expectedHarvestDate = expectedHarvestDate;
        this.temperature = temperature;
        this.humidity = humidity;
        this.status = status;
        this.memo = memo;
    }

    /** 수확 예정일까지 남은 날짜 (지났으면 음수) */
    public long daysUntilHarvest(LocalDate today) {
        return ChronoUnit.DAYS.between(today, expectedHarvestDate);
    }

    /** 온도·습도가 모두 작물의 적정 범위 안인가? */
    public boolean isEnvironmentOk() {
        return cropType.isTempOk(temperature) && cropType.isHumidityOk(humidity);
    }

    public Long getId() {
        return id;
    }

    public CropType getCropType() {
        return cropType;
    }

    public String getBedCode() {
        return bedCode;
    }

    public LocalDate getPlantedDate() {
        return plantedDate;
    }

    public LocalDate getExpectedHarvestDate() {
        return expectedHarvestDate;
    }

    public double getTemperature() {
        return temperature;
    }

    public int getHumidity() {
        return humidity;
    }

    public GrowthStatus getStatus() {
        return status;
    }

    public String getMemo() {
        return memo;
    }
}
