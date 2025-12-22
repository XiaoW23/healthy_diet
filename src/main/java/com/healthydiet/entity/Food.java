package com.healthydiet.entity;

import javax.persistence.*;
import lombok.Data;

@Entity
@Table(name = "foods")
@Data
public class Food {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String name;
    
    private Double calories;
    
    private Double protein;
    
    private Double carbohydrates;
    
    private Double fat;
    
    @Column(name = "vitamin_c")
    private Double vitaminC;
    
    @Column(name = "dietary_fiber")
    private Double dietaryFiber;
    
    private String unit;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "image_url")
    private String imageUrl;
    
    private String category;

    public String getHealthTips() {
        StringBuilder tips = new StringBuilder();
        
        // 添加基本描述
        if (description != null && !description.isEmpty()) {
            tips.append(description).append("\n\n");
        }
        
        // 根据食物分类添加每次建议食用量
        tips.append("每次建议食用量：");
        
        if (category != null) {
            switch (category) {
                case "蔬菜":
                    tips.append("50-100g（可根据当天总蔬菜摄入调整）");
                    break;
                case "水果":
                    tips.append("100-150g（建议分次食用）");
                    break;
                case "主食":
                    if (calories > 200) {
                        tips.append("50-80g（干重，可根据活动量调整）");
                    } else {
                        tips.append("100-150g（熟重，可根据活动量调整）");
                    }
                    break;
                case "禽肉":
                    tips.append("40-75g（约一掌心大小）");
                    break;
                case "水产":
                    tips.append("60-100g（约一掌心大小）");
                    break;
                case "乳制品":
                    if ("100ml".equals(unit)) {
                        tips.append("200-300ml（建议每日1-2次）");
                    } else {
                        tips.append("100-150g（建议每日1-2次）");
                    }
                    break;
                case "豆制品":
                    if ("100ml".equals(unit)) {
                        tips.append("200-300ml（建议早餐饮用）");
                    } else {
                        tips.append("50-100g（可替代部分肉类）");
                    }
                    break;
                case "坚果":
                    tips.append("10-20g（约一小把，每天适量）");
                    break;
                case "调味品":
                    tips.append("适量使用（根据烹饪需要）");
                    break;
                default:
                    // 默认按热量密度给建议
                    if (calories > 300) {
                        tips.append("20-40g（高能量食物，适量食用）");
                    } else if (calories > 100) {
                        tips.append("50-100g（适量食用）");
                    } else {
                        tips.append("80-150g（可适当增加）");
                    }
                    break;
            }
        } else {
            // 如果没有分类信息，使用默认逻辑
            if ("100ml".equals(unit)) {
                tips.append("200-300ml");
            } else {
                if (calories > 300) {
                    tips.append("20-40g");
                } else if (calories > 100) {
                    tips.append("50-100g");
                } else {
                    tips.append("80-150g");
                }
            }
        }
        tips.append("\n");
        
        // 添加特殊营养建议
        if (fat > 20) {
            tips.append("- 富含脂肪，建议适量食用\n");
        }
        if (protein > 20) {
            tips.append("- 富含蛋白质，适合运动后补充\n");
        }
        if (carbohydrates > 50) {
            tips.append("- 富含碳水化合物，适合运动前食用\n");
        }
        if (vitaminC != null && vitaminC > 50) {
            tips.append("- 富含维生素C，有助于增强免疫力\n");
        }
        if (dietaryFiber != null && dietaryFiber > 3) {
            tips.append("- 富含膳食纤维，有助于促进消化\n");
        }
        if (calories > 400) {
            tips.append("- 高热量食物，建议控制食用量\n");
        }
        
        return tips.toString();
    }
} 