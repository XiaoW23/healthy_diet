package com.healthydiet.dto;

import lombok.Data;
import com.healthydiet.validation.ValidBodyMetrics;
import javax.validation.constraints.*;
import java.util.List;

@Data
@ValidBodyMetrics
public class AnalysisRequest {
    @NotNull(message = "身高不能为空")
    @Min(value = 100, message = "身高不能小于100cm")
    @Max(value = 250, message = "身高不能大于250cm")
    private double height;
    
    @NotNull(message = "体重不能为空")
    @Min(value = 20, message = "体重不能小于20kg")
    @Max(value = 300, message = "体重不能大于300kg")
    private double weight;
    
    @NotNull(message = "目标体重不能为空")
    @Min(value = 20, message = "目标体重不能小于20kg")
    @Max(value = 300, message = "目标体重不能大于300kg")
    private double targetWeight;
    
    @NotNull(message = "年龄不能为空")
    @Min(value = 10, message = "年龄不能小于10岁，本系统适用于青少年及成人")
    @Max(value = 100, message = "请输入合理的年龄（100岁以下）")
    private int age;
    
    @NotBlank(message = "性别不能为空")
    @Pattern(regexp = "^(male|female)$", message = "性别只能为male或female")
    private String gender;
    
    @Min(value = 0, message = "运动等级不合法")
    @Max(value = 4, message = "运动等级不合法")
    private Integer activityLevel; // 活动等级：0-几乎不运动, 1-每周1-2天, 2-每周3-5天, 3-每周6-7天, 4-每天多次高强度
    
    // 是否保存到历史记录，默认为null，由前端显式指定
    // null表示未勾选（不保存），true表示勾选（保存）
    private Boolean saveToHistory;
    
    // 记录日期，用户可以指定数据的实际记录日期（支持补录历史数据）
    private String recordDate;  // 格式："yyyy-MM-dd"
    
    private List<FoodItem> foodItems;
    
    @Data
    public static class FoodItem {
        private Long foodId;
        private Double amount;
    }
} 