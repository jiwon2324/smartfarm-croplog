package com.example.croplog.crop.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 커스텀 검증 애너테이션.
 * 두 필드(심은 날, 수확 예정일)를 비교해야 하므로 필드가 아닌 클래스에 붙인다.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = HarvestAfterPlantingValidator.class)
public @interface HarvestAfterPlanting {

    String message() default "수확 예정일은 심은 날보다 뒤여야 합니다.";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
