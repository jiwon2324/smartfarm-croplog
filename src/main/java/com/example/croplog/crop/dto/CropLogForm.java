package com.example.croplog.crop.dto;

import com.example.croplog.crop.entity.CropLog;
import com.example.croplog.crop.entity.CropType;
import com.example.croplog.crop.entity.GrowthStatus;
import com.example.croplog.crop.validation.HarvestAfterPlanting;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * 등록·수정 화면에서 받는 입력 DTO.
 * 모든 입력 규칙(Validation)을 이곳에 모아 둔다.
 *
 * record가 아닌 class로 만든 이유:
 * Thymeleaf의 th:field는 getXxx()/setXxx() 모양으로 값을 읽고 쓰기 때문이다.
 */
@HarvestAfterPlanting   // 커스텀 검증: 수확 예정일은 심은 날보다 뒤여야 한다
public class CropLogForm {

    @NotNull(message = "작물을 선택해 주세요.")
    private CropType cropType;

    @NotBlank(message = "재배 구역은 비어 있을 수 없습니다.")
    @Pattern(regexp = "^[A-Z]-\\d{1,2}$", message = "재배 구역은 A-1, B-12 같은 형식이어야 합니다.")
    private String bedCode;

    @NotNull(message = "심은 날을 입력해 주세요.")
    @PastOrPresent(message = "심은 날은 오늘이나 과거여야 합니다.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate plantedDate;

    @NotNull(message = "수확 예정일을 입력해 주세요.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate expectedHarvestDate;

    @NotNull(message = "온도를 입력해 주세요.")
    @DecimalMin(value = "-10.0", message = "온도는 -10℃ 이상이어야 합니다.")
    @DecimalMax(value = "50.0", message = "온도는 50℃ 이하여야 합니다.")
    private Double temperature;

    @NotNull(message = "습도를 입력해 주세요.")
    @Min(value = 0, message = "습도는 0% 이상이어야 합니다.")
    @Max(value = 100, message = "습도는 100% 이하여야 합니다.")
    private Integer humidity;

    @NotNull(message = "생육 상태를 선택해 주세요.")
    private GrowthStatus status;

    @Size(max = 200, message = "메모는 200자 이하로 작성해 주세요.")
    private String memo;

    public CropLogForm() {
    }

    /** 수정 화면에 기존 값을 채우기 위한 변환 */
    public static CropLogForm from(CropLog log) {
        CropLogForm form = new CropLogForm();
        form.cropType = log.getCropType();
        form.bedCode = log.getBedCode();
        form.plantedDate = log.getPlantedDate();
        form.expectedHarvestDate = log.getExpectedHarvestDate();
        form.temperature = log.getTemperature();
        form.humidity = log.getHumidity();
        form.status = log.getStatus();
        form.memo = log.getMemo();
        return form;
    }

    public CropType getCropType() {
        return cropType;
    }

    public void setCropType(CropType cropType) {
        this.cropType = cropType;
    }

    public String getBedCode() {
        return bedCode;
    }

    public void setBedCode(String bedCode) {
        // 소문자로 입력해도 대문자로 맞춘다 (a-1 → A-1)
        this.bedCode = bedCode == null ? null : bedCode.trim().toUpperCase();
    }

    public LocalDate getPlantedDate() {
        return plantedDate;
    }

    public void setPlantedDate(LocalDate plantedDate) {
        this.plantedDate = plantedDate;
    }

    public LocalDate getExpectedHarvestDate() {
        return expectedHarvestDate;
    }

    public void setExpectedHarvestDate(LocalDate expectedHarvestDate) {
        this.expectedHarvestDate = expectedHarvestDate;
    }

    public Double getTemperature() {
        return temperature;
    }

    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }

    public Integer getHumidity() {
        return humidity;
    }

    public void setHumidity(Integer humidity) {
        this.humidity = humidity;
    }

    public GrowthStatus getStatus() {
        return status;
    }

    public void setStatus(GrowthStatus status) {
        this.status = status;
    }

    public String getMemo() {
        return memo;
    }

    public void setMemo(String memo) {
        this.memo = memo;
    }
}
