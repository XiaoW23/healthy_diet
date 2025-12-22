package com.healthydiet.validation;

import com.healthydiet.dto.AnalysisRequest;
import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

public class BodyMetricsValidator implements ConstraintValidator<ValidBodyMetrics, AnalysisRequest> {

    @Override
    public boolean isValid(AnalysisRequest request, ConstraintValidatorContext context) {
        if (request == null) {
            return true;
        }

        context.disableDefaultConstraintViolation();
        boolean isValid = true;

        // 验证身高与年龄的合理性
        if (!validateHeightForAge(request, context)) {
            isValid = false;
        }

        // 验证体重与身高的合理性(BMI范围)
        if (!validateWeightForHeight(request, context)) {
            isValid = false;
        }

        // 验证目标体重的合理性
        if (!validateTargetWeight(request, context)) {
            isValid = false;
        }

        return isValid;
    }

    private boolean validateHeightForAge(AnalysisRequest request, ConstraintValidatorContext context) {
        int age = request.getAge();
        double height = request.getHeight();
        
        double minHeight, maxHeight;
        
        if (age >= 10 && age < 14) {
            minHeight = 120;
            maxHeight = 180;
        } else if (age >= 14 && age < 18) {
            minHeight = 140;
            maxHeight = 200;
        } else {
            minHeight = 140;
            maxHeight = 230;
        }
        
        if (height < minHeight || height > maxHeight) {
            context.buildConstraintViolationWithTemplate(
                String.format("%d岁的合理身高范围为 %.0f-%.0fcm，当前身高%.1fcm不在合理范围内", 
                    age, minHeight, maxHeight, height)
            ).addPropertyNode("height").addConstraintViolation();
            return false;
        }
        
        return true;
    }

    private boolean validateWeightForHeight(AnalysisRequest request, ConstraintValidatorContext context) {
        double height = request.getHeight();
        double weight = request.getWeight();
        
        if (height <= 0) {
            return true; // 其他验证会处理
        }
        
        double bmi = weight / Math.pow(height / 100, 2);
        double minWeight = 16 * Math.pow(height / 100, 2);  // BMI 16 (极低)
        double maxWeight = 35 * Math.pow(height / 100, 2);  // BMI 35 (极高)
        
        if (weight < minWeight || weight > maxWeight) {
            context.buildConstraintViolationWithTemplate(
                String.format("%.1fcm身高的合理体重范围为 %.1f-%.1fkg (BMI 16-35)，当前体重%.1fkg不在合理范围内", 
                    height, minWeight, maxWeight, weight)
            ).addPropertyNode("weight").addConstraintViolation();
            return false;
        }
        
        if (bmi < 14 || bmi > 40) {
            context.buildConstraintViolationWithTemplate(
                String.format("当前BMI为 %.1f，过于%s，请确认数据是否正确", 
                    bmi, bmi < 14 ? "低" : "高")
            ).addPropertyNode("weight").addConstraintViolation();
            return false;
        }
        
        return true;
    }

    private boolean validateTargetWeight(AnalysisRequest request, ConstraintValidatorContext context) {
        double height = request.getHeight();
        double weight = request.getWeight();
        double targetWeight = request.getTargetWeight();
        
        if (height <= 0) {
            return true; // 其他验证会处理
        }
        
        // 验证目标体重的BMI范围
        double targetBmi = targetWeight / Math.pow(height / 100, 2);
        double minTargetWeight = 17 * Math.pow(height / 100, 2);  // BMI 17
        double maxTargetWeight = 30 * Math.pow(height / 100, 2);  // BMI 30
        
        if (targetWeight < minTargetWeight || targetWeight > maxTargetWeight) {
            context.buildConstraintViolationWithTemplate(
                String.format("%.1fcm身高的健康目标体重范围为 %.1f-%.1fkg (BMI 17-30)", 
                    height, minTargetWeight, maxTargetWeight)
            ).addPropertyNode("targetWeight").addConstraintViolation();
            return false;
        }
        
        if (targetBmi < 16 || targetBmi > 32) {
            context.buildConstraintViolationWithTemplate(
                String.format("目标BMI为 %.1f，建议设定更健康的目标 (BMI 18.5-24为最佳)", targetBmi)
            ).addPropertyNode("targetWeight").addConstraintViolation();
            return false;
        }
        
        // 验证体重变化的合理性
        double weightDiff = Math.abs(weight - targetWeight);
        if (weightDiff > weight * 0.3) {
            context.buildConstraintViolationWithTemplate(
                "目标体重与当前体重相差过大(超过30%)，建议分阶段设定目标"
            ).addPropertyNode("targetWeight").addConstraintViolation();
            return false;
        }
        
        return true;
    }
}
