package com.healthydiet.validation;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.*;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = BodyMetricsValidator.class)
@Documented
public @interface ValidBodyMetrics {
    String message() default "身体数据不合理";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
