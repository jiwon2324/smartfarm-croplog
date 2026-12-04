package com.example.croplog.crop.validation;

import com.example.croplog.crop.dto.CropLogForm;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * @HarvestAfterPlanting 의 실제 검사 로직.
 * 오류는 화면에서 '수확 예정일' 입력칸 아래에 보이도록 expectedHarvestDate 필드에 붙인다.
 */
public class HarvestAfterPlantingValidator implements ConstraintValidator<HarvestAfterPlanting, CropLogForm> {

    @Override
    public boolean isValid(CropLogForm form, ConstraintValidatorContext context) {
        if (form == null || form.getPlantedDate() == null || form.getExpectedHarvestDate() == null) {
            return true; // 비어 있는 경우는 @NotNull 이 따로 알려 준다
        }
        if (form.getExpectedHarvestDate().isAfter(form.getPlantedDate())) {
            return true;
        }
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                .addPropertyNode("expectedHarvestDate")
                .addConstraintViolation();
        return false;
    }
}
