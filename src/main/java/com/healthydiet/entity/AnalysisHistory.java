package com.healthydiet.entity;

import lombok.Data;
import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "analysis_history")
public class AnalysisHistory {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id", nullable = false)
    private Long userId;
    
    @Column(nullable = false)
    private Double height;  // cm
    
    @Column(nullable = false)
    private Double weight;  // kg
    
    @Column(name = "target_weight")
    private Double targetWeight;  // kg
    
    @Column(nullable = false)
    private Integer age;
    
    @Column(nullable = false, length = 10)
    private String gender;  // male/female
    
    @Column(name = "activity_level")
    private Integer activityLevel;
    
    private Double bmi;
    
    private Double bmr;
    
    private Double tdee;
    
    @Column(name = "recommended_calories")
    private Double recommendedCalories;
    
    @Column(name = "recommended_protein")
    private Double recommendedProtein;
    
    @Column(name = "recommended_carbs")
    private Double recommendedCarbs;
    
    @Column(name = "recommended_fat")
    private Double recommendedFat;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        // 只有当createdAt为null时才设置为当前时间（允许手动指定）
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}
