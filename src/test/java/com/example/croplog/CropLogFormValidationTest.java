package com.example.croplog;

import com.example.croplog.crop.dto.CropLogForm;
import com.example.croplog.crop.entity.CropType;
import com.example.croplog.crop.entity.GrowthStatus;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/** DTO 검증 규칙만 따로 확인하는 단위 테스트 (스프링 없이 빠르게 실행) */
class CropLogFormValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    private CropLogForm validForm() {
        CropLogForm form = new CropLogForm();
        form.setCropType(CropType.LETTUCE);
        form.setBedCode("A-1");
        form.setPlantedDate(LocalDate.now().minusDays(10));
        form.setExpectedHarvestDate(LocalDate.now().plusDays(20));
        form.setTemperature(21.0);
        form.setHumidity(70);
        form.setStatus(GrowthStatus.GROWING);
        return form;
    }

    private Set<String> errorFields(CropLogForm form) {
        return validator.validate(form).stream()
                .map(v -> v.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }

    @Test
    void 정상_입력은_오류가_없다() {
        assertThat(validator.validate(validForm())).isEmpty();
    }

    @Test
    void 필수값이_비면_오류() {
        assertThat(errorFields(new CropLogForm()))
                .contains("cropType", "bedCode", "plantedDate", "expectedHarvestDate",
                        "temperature", "humidity", "status");
    }

    @Test
    void 온도_습도_범위를_벗어나면_오류() {
        CropLogForm form = validForm();
        form.setTemperature(80.0);
        form.setHumidity(150);
        assertThat(errorFields(form)).containsExactlyInAnyOrder("temperature", "humidity");
    }

    @Test
    void 구역_형식이_틀리면_오류() {
        CropLogForm form = validForm();
        form.setBedCode("1번 구역");
        assertThat(errorFields(form)).containsExactly("bedCode");
    }

    @Test
    void 소문자_구역은_대문자로_바뀌어_통과() {
        CropLogForm form = validForm();
        form.setBedCode(" b-12 ");
        assertThat(form.getBedCode()).isEqualTo("B-12");
        assertThat(validator.validate(form)).isEmpty();
    }

    @Test
    void 심은_날이_미래면_오류() {
        CropLogForm form = validForm();
        form.setPlantedDate(LocalDate.now().plusDays(1));
        form.setExpectedHarvestDate(LocalDate.now().plusDays(30));
        assertThat(errorFields(form)).containsExactly("plantedDate");
    }

    @Test
    void 커스텀검증_수확일이_심은날보다_앞서면_수확일_칸에_오류() {
        CropLogForm form = validForm();
        form.setExpectedHarvestDate(form.getPlantedDate().minusDays(1));

        Set<ConstraintViolation<CropLogForm>> violations = validator.validate(form);

        assertThat(violations).hasSize(1);
        ConstraintViolation<CropLogForm> v = violations.iterator().next();
        assertThat(v.getPropertyPath().toString()).isEqualTo("expectedHarvestDate");
        assertThat(v.getMessage()).isEqualTo("수확 예정일은 심은 날보다 뒤여야 합니다.");
    }

    @Test
    void 메모가_200자를_넘으면_오류() {
        CropLogForm form = validForm();
        form.setMemo("가".repeat(201));
        assertThat(errorFields(form)).containsExactly("memo");
    }
}
