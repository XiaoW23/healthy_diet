package com.healthydiet.dto;

import lombok.Data;
import java.util.List;

@Data
public class AnalysisResponse {
    private Double totalCalories;
    private Double totalProtein;
    private Double totalCarbohydrates;
    private Double totalFat;
    private String recommendation;
    
    private Double bmi;
    private Double bmr;
    private Double tdee;
    
    private Double recommendedCalories;
    private Double recommendedProtein;
    private Double recommendedCarbohydrates;
    private Double recommendedFat;
    
    private String dietAdvice;
    private String recommendedFoods;
    
    // 数据变化警告（当身高、年龄、性别有较大变化时）
    private DataChangeWarning dataChangeWarning;
    
    // 短期计划（单日优化）
    private List<DailyPlanItem> dailyPlan;
    private PlanSummary planSummary;
    
    @Data
    public static class DailyPlanItem {
        private Long foodId;     // 食物ID，用于跳转详情页
        private String foodName;
        private String portion;  // 例如: "1份(100g)"
        private Double calories;
        private Double protein;
        private Double carbs;
        private Double fat;
    }
    
    @Data
    public static class PlanSummary {
        private Double totalCalories;
        private Double totalProtein;
        private Double totalCarbs;
        private Double totalFat;
    }
    
    @Data
    public static class DataChangeWarning {
        private boolean hasChange;           // 是否有变化
        private String message;              // 警告消息
        private Double heightChange;         // 身高变化量
        private Integer ageChange;           // 年龄变化量
        private boolean genderChange;        // 性别是否变化
    }
}
