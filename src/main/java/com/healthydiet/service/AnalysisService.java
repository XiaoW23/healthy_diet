package com.healthydiet.service;

import com.healthydiet.dto.AnalysisRequest;
import com.healthydiet.dto.AnalysisResponse;
import com.healthydiet.entity.AnalysisHistory;
import com.healthydiet.entity.Food;
import com.healthydiet.repository.AnalysisHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import javax.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;
import java.util.Comparator;

@Service
public class AnalysisService {
    
    @Autowired
    private FoodService foodService;
    
    @Autowired
    private AnalysisHistoryRepository analysisHistoryRepository;
    
    public AnalysisResponse analyze(AnalysisRequest request, HttpSession session) {
        AnalysisResponse response = new AnalysisResponse();
        
        // 获取当前登录用户ID
        Long userId = (Long) session.getAttribute("userId");

        // 1. 统计食物营养(如果有传 foodItems)
        double totalCalories = 0;
        double totalProtein = 0;
        double totalCarbohydrates = 0;
        double totalFat = 0;

        if (request.getFoodItems() != null) {
            for (AnalysisRequest.FoodItem item : request.getFoodItems()) {
                Food food = foodService.getFoodById(item.getFoodId());
                double amount = item.getAmount();

                totalCalories += food.getCalories() * amount;
                totalProtein += food.getProtein() * amount;
                totalCarbohydrates += food.getCarbohydrates() * amount;
                totalFat += food.getFat() * amount;
            }
        }

        response.setTotalCalories(totalCalories);
        response.setTotalProtein(totalProtein);
        response.setTotalCarbohydrates(totalCarbohydrates);
        response.setTotalFat(totalFat);

        // 2. 身体参数相关计算(BMI / BMR)
        double height = request.getHeight();     // cm
        double weight = request.getWeight();     // kg
        int age = request.getAge();
        String gender = request.getGender();     // "male" / "female"

        if (height > 0 && weight > 0) {
            double heightMeter = height / 100.0;
            double bmi = weight / (heightMeter * heightMeter);
            response.setBmi(Math.round(bmi * 10.0) / 10.0);
        }

        double bmr = 0;
        if (height > 0 && weight > 0 && age > 0) {
            if ("male".equalsIgnoreCase(gender) || "男".equals(gender)) {
                // Mifflin-St Jeor 男性公式
                bmr = 10 * weight + 6.25 * height - 5 * age + 5;
            } else {
                // 女性
                bmr = 10 * weight + 6.25 * height - 5 * age - 161;
            }
            response.setBmr((double) Math.round(bmr));
        }

        // 3. 根据 BMR 和活动系数给出每日推荐摄入
        if (bmr > 0) {
            // 根据活动等级确定活动系数 (Activity Factor)
            double activityFactor;
            Integer activityLevel = request.getActivityLevel();
            
            if (activityLevel == null || activityLevel == 0) {
                // 久坐/几乎不运动
                activityFactor = 1.2;
            } else if (activityLevel == 1) {
                // 轻度活动（每周1-2天）
                activityFactor = 1.375;
            } else if (activityLevel == 2) {
                // 中度活动（每周3-5天）
                activityFactor = 1.55;
            } else if (activityLevel == 3) {
                // 高度活动（每周6-7天）
                activityFactor = 1.725;
            } else {
                // 非常高度活动（每天多次高强度）
                activityFactor = 1.9;
            }
            
            double tdee = bmr * activityFactor;  // 计算每日总能量消耗(TDEE)
            response.setTdee((double) Math.round(tdee));
            
            // 根据目标体重和当前体重的关系，调整推荐摄入
            double targetWeight = request.getTargetWeight();
            double weightDiff = targetWeight - weight;
            double recommendedCalories;
            
            if (Math.abs(weightDiff) < 1) {
                // 目标接近当前体重 - 维持期
                recommendedCalories = tdee;
            } else if (weightDiff < 0) {
                // 目标体重小于当前体重 - 减脂期
                // 建议热量赤字：基于TDEE，每周减0.5-1kg，每日赤字500-800千卡
                double deficit = 500 + Math.min(300, Math.abs(weightDiff) * 50);
                recommendedCalories = tdee - deficit;
                // 确保不低于BMR的1.2倍（保证基础代谢和日常活动）
                recommendedCalories = Math.max(recommendedCalories, bmr * 1.2);
            } else {
                // 目标体重大于当前体重 - 增肌期
                // 建议热量盈余：每周增0.25-0.5kg，每日盈余300-500千卡
                double surplus = 300 + Math.min(200, weightDiff * 30);
                recommendedCalories = tdee + surplus;
            }
            
            // 根据目标调整营养素比例（基于营养学推荐）
            double recommendedProtein;
            double recommendedCarbs;
            double recommendedFat;
            
            if (weightDiff < -1) {
                // 减脂期：蛋白质25-30%，碳水45-50%，脂肪20-25%
                // 蛋白质：优先保证充足摄入，保护肌肉
                recommendedProtein = weight * 2.0;  // 2g/kg体重
                double proteinCalories = recommendedProtein * 4;
                
                // 脂肪：20-25%总热量，保证激素合成和脂溶性维生素吸收
                double fatCalories = recommendedCalories * 0.225;  // 22.5%
                recommendedFat = fatCalories / 9;
                
                // 碳水：剩余热量，约45-50%
                double carbCalories = recommendedCalories - proteinCalories - fatCalories;
                recommendedCarbs = carbCalories / 4;
            } else if (weightDiff > 1) {
                // 增肌期：蛋白质15-20%，碳水50-55%，脂肪15-20%
                // 蛋白质：1.8-2.0g/kg体重
                recommendedProtein = weight * 1.8;
                double proteinCalories = recommendedProtein * 4;
                
                // 脂肪：17.5%总热量
                double fatCalories = recommendedCalories * 0.175;
                recommendedFat = fatCalories / 9;
                
                // 碳水：剩余热量，约52-55%
                double carbCalories = recommendedCalories - proteinCalories - fatCalories;
                recommendedCarbs = carbCalories / 4;
            } else {
                // 维持期：均衡营养，蛋白质20-25%，碳水50-55%，脂肪20-25%
                recommendedProtein = weight * 1.5;  // 1.5g/kg体重
                double proteinCalories = recommendedProtein * 4;
                
                double fatCalories = recommendedCalories * 0.25;  // 25%
                recommendedFat = fatCalories / 9;
                
                double carbCalories = recommendedCalories - proteinCalories - fatCalories;
                recommendedCarbs = carbCalories / 4;
            }

            response.setRecommendedCalories((double) Math.round(recommendedCalories));
            response.setRecommendedProtein((double) Math.round(recommendedProtein));
            response.setRecommendedCarbohydrates((double) Math.round(recommendedCarbs));
            response.setRecommendedFat((double) Math.round(recommendedFat));
        }

        // 4. 生成文字建议(结合体重目标)
        String dietAdvice;
        double weightDiff = request.getTargetWeight() - request.getWeight();
        
        if (weightDiff < -1) {
            // 减脂期
            dietAdvice = "您当前处于减脂期。建议适当控制饮食摄入，增加运动量，每周减重0.5-1千克为宜。" +
                    "保持高蛋白摄入以保护肌肉，适度减少碳水和脂肪。注意营养均衡，避免过度节食。";
        } else if (weightDiff > 1) {
            // 增肌期
            dietAdvice = "您当前处于增肌期。建议适量增加优质蛋白质和碳水化合物的摄入，" +
                    "配合适度力量训练，每周增重0.25-0.5千克为宜。保持充足的碳水支持训练，摄入足够蛋白促进肌肉生长。";
        } else {
            // 维持期
            dietAdvice = "当前体重已接近目标，可以以维持体重为主，" +
                    "保持均衡饮食和规律作息。维持期建议保持热量平衡，注重营养质量。";
        }
        response.setDietAdvice(dietAdvice);

        // 5. 推荐食物方向描述(后续可用动态规划/回溯生成具体菜单)
        String recommendedFoods;
        if (weightDiff < -1) {
            // 减脂期
            recommendedFoods = "【减脂期推荐】低脂高蛋白：鸡胸肉、鱼肉、虾、豆制品、鸡蛋白；" +
                    "高纤维蔬菜：西兰花、菠菜、芹菜、黄瓜、番茄；" +
                    "低GI碳水：燕麦、糙米、全麦面包、红薯；适量坚果和橄榄油。";
        } else if (weightDiff > 1) {
            // 增肌期
            recommendedFoods = "【增肌期推荐】优质蛋白：鸡胸肉、牛肉、三文鱼、鸡蛋、牛奶、乳清蛋白；" +
                    "复合碳水：米饭、糙米、意大利面、燕麦、全麦面包、土豆；" +
                    "健康脂肪：牛油果、坚果、橄榄油、深海鱼。";
        } else {
            // 维持期
            recommendedFoods = "【维持期推荐】均衡饮食：适量优质蛋白（瘦肉、鱼、蛋、奶）、" +
                    "复合碳水（全谷物、杂粮）、大量蔬菜水果、适量健康脂肪。保持饮食多样化。";
        }
        response.setRecommendedFoods(recommendedFoods);

        // 6. 总热量的简单建议(保留原逻辑作为补充信息)
        if (totalCalories > 0) {
            if (totalCalories > 2500) {
                response.setRecommendation("本次食物总热量偏高，建议适当减少摄入。");
            } else if (totalCalories < 1500) {
                response.setRecommendation("本次食物总热量偏低，建议适当增加摄入。");
            } else {
                response.setRecommendation("本次食物总热量大致适中。");
            }
        }
        
        // 7. 生成单日最优营养计划（动态规划算法）
        if (response.getRecommendedCalories() != null) {
            generateDailyOptimalPlan(response, request);
        }
        
        // 8. 检查并保存分析历史记录（强制性：只有用户显式勾选且saveToHistory==true才保存）
        if (userId != null && height > 0 && weight > 0 && age > 0 && 
            Boolean.TRUE.equals(request.getSaveToHistory())) {  // 强制检查为true，null和false都不保存
            // 检查数据是否有较大变化
            AnalysisResponse.DataChangeWarning warning = checkDataChange(request, userId);
            response.setDataChangeWarning(warning);
            
            // 只有当没有数据变化警告时才直接保存
            // 如果有警告，由前端确认后再次调用API保存
            if (warning == null || !warning.isHasChange()) {
                saveAnalysisHistory(request, response, userId);
            }
        }

        return response;
    }
    
    /**
     * 保存分析历史记录到数据库
     */
    private void saveAnalysisHistory(AnalysisRequest request, AnalysisResponse response, Long userId) {
        try {
            AnalysisHistory history = new AnalysisHistory();
            history.setUserId(userId);
            history.setHeight(request.getHeight());
            history.setWeight(request.getWeight());
            history.setTargetWeight(request.getTargetWeight());
            history.setAge(request.getAge());
            history.setGender(request.getGender());
            history.setActivityLevel(request.getActivityLevel());
            history.setBmi(response.getBmi());
            history.setBmr(response.getBmr());
            history.setTdee(response.getTdee());
            history.setRecommendedCalories(response.getRecommendedCalories());
            history.setRecommendedProtein(response.getRecommendedProtein());
            history.setRecommendedCarbs(response.getRecommendedCarbohydrates());
            history.setRecommendedFat(response.getRecommendedFat());
            
            // 处理自定义记录日期
            if (request.getRecordDate() != null && !request.getRecordDate().trim().isEmpty()) {
                try {
                    // 解析用户指定的日期（格式：yyyy-MM-dd）
                    java.time.LocalDate date = java.time.LocalDate.parse(request.getRecordDate());
                    // 转换为LocalDateTime（设置时间为当天中午12:00）
                    java.time.LocalDateTime dateTime = date.atTime(12, 0);
                    history.setCreatedAt(dateTime);
                } catch (Exception e) {
                    // 日期解析失败，使用当前时间
                    System.err.println("日期解析失败，使用当前时间: " + e.getMessage());
                }
            }
            // 如果没有指定日期，@PrePersist会自动设置为当前时间
            
            analysisHistoryRepository.save(history);
        } catch (Exception e) {
            // 静默失败，不影响主流程
            System.err.println("保存分析历史记录失败: " + e.getMessage());
        }
    }
    
    /**
     * 检查用户输入的数据是否与历史记录有较大差异
     * 如果有较大差异，返回警告信息
     */
    private AnalysisResponse.DataChangeWarning checkDataChange(AnalysisRequest request, Long userId) {
        try {
            // 获取用户最近的一条历史记录
            List<AnalysisHistory> histories = analysisHistoryRepository.findTop30ByUserIdOrderByCreatedAtDesc(userId);
            if (histories == null || histories.isEmpty()) {
                // 没有历史记录，不需要检查
                return null;
            }
            
            AnalysisHistory lastHistory = histories.get(0);
            AnalysisResponse.DataChangeWarning warning = new AnalysisResponse.DataChangeWarning();
            warning.setHasChange(false);
            
            StringBuilder messageBuilder = new StringBuilder();
            
            // 检查身高变化（超过5cm视为异常）
            double heightDiff = Math.abs(request.getHeight() - lastHistory.getHeight());
            if (heightDiff > 5) {
                warning.setHasChange(true);
                warning.setHeightChange(request.getHeight() - lastHistory.getHeight());
                messageBuilder.append("检测到身高变化较大：")
                    .append(String.format("从 %.1f cm 变为 %.1f cm（变化 %.1f cm）", 
                        lastHistory.getHeight(), request.getHeight(), warning.getHeightChange()))
                    .append("; ");
            }
            
            // 检查年龄变化（超过2岁视为异常，考虑到跳过年份的情况）
            int ageDiff = Math.abs(request.getAge() - lastHistory.getAge());
            if (ageDiff > 2) {
                warning.setHasChange(true);
                warning.setAgeChange(request.getAge() - lastHistory.getAge());
                messageBuilder.append("检测到年龄变化较大：")
                    .append(String.format("从 %d 岁变为 %d 岁（变化 %d 岁）", 
                        lastHistory.getAge(), request.getAge(), warning.getAgeChange()))
                    .append("; ");
            }
            
            // 检查性别变化
            if (!request.getGender().equals(lastHistory.getGender())) {
                warning.setHasChange(true);
                warning.setGenderChange(true);
                String lastGender = "male".equals(lastHistory.getGender()) ? "男" : "女";
                String currentGender = "male".equals(request.getGender()) ? "男" : "女";
                messageBuilder.append("检测到性别变化：")
                    .append(String.format("从 %s 变为 %s", lastGender, currentGender))
                    .append("; ");
            }
            
            if (warning.isHasChange()) {
                messageBuilder.append("\n\n请确认这是否是您的信息？");
                messageBuilder.append("如果您是在帮助朋友查询，建议关闭“记录数据”选项。");
                warning.setMessage(messageBuilder.toString());
                return warning;
            }
            
            return null;
        } catch (Exception e) {
            System.err.println("检查数据变化失败: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * 基于分层约束的多阶段优化算法生成单日最优营养计划
     * 
     * 约束分层处理策略：
     * 1. 第一优先级：硬性生理约束（蛋白质≥1.2g/kg，脂肪≥0.8g/kg）
     * 2. 第二优先级：营养比例范围（蛋白质15-30%，脂肪20-30%）
     * 3. 第三优先级：精确目标值匹配
     * 
     * 多阶段优化算法：
     * - 阶段1：确保满足硬性约束
     * - 阶段2：优化营养比例
     * - 阶段3：微调平衡
     */
    private void generateDailyOptimalPlan(AnalysisResponse response, AnalysisRequest request) {
        // 获取所有食物
        List<Food> allFoods = foodService.getAllFoods();
        if (allFoods == null || allFoods.isEmpty()) {
            return;
        }
        
        // 原始目标热量和营养素
        double targetCalories = response.getRecommendedCalories();
        double targetProtein = response.getRecommendedProtein();
        double targetCarbs = response.getRecommendedCarbohydrates();
        double targetFat = response.getRecommendedFat();
        
        // 判断用户目标（减脂/增肌/维持）
        double weightDiff = request.getTargetWeight() - request.getWeight();
        final String goal;
        if (weightDiff < -1) {
            goal = "cut";  // 减脂
        } else if (weightDiff > 1) {
            goal = "bulk";  // 增肌
        } else {
            goal = "maintain";  // 维持
        }
        
        // ===== 核心改进：硬性约束计算与冲突检测 =====
        double weight = request.getWeight();
        
        // 硬性生理约束（第一优先级）
        double minProtein = weight * 1.2;  // 最低1.2g/kg
        double minFat = weight * 0.8;      // 最低0.8g/kg
        
        // 营养比例范围约束（第二优先级）
        double minProteinRatio = 0.15;  // 15%
        double maxProteinRatio = 0.30;  // 30%
        double minFatRatio = 0.20;      // 20%
        double maxFatRatio = 0.30;      // 30%
        double minCarbRatio = 0.45;     // 45%
        double maxCarbRatio = 0.60;     // 60%
        
        // 检测约束冲突并自动调整目标热量
        ConflictResolution resolution = resolveNutritionConflicts(
            targetCalories, targetProtein, targetCarbs, targetFat,
            minProtein, minFat, 
            minProteinRatio, maxProteinRatio, minFatRatio, maxFatRatio
        );
        
        // 使用调整后的目标值
        targetCalories = resolution.adjustedCalories;
        targetProtein = resolution.adjustedProtein;
        targetCarbs = resolution.adjustedCarbs;
        targetFat = resolution.adjustedFat;
        
        // 如果有约束冲突警告，添加到响应中
        if (resolution.hasConflict) {
            response.setDietAdvice(response.getDietAdvice() + "\n\n" + resolution.warningMessage);
        }
        
        // 筛选合适的食物（排除过高热量的单个食物）
        List<Food> candidateFoods = new ArrayList<>();
        for (Food food : allFoods) {
            if (food.getCalories() != null && food.getCalories() > 0 && 
                food.getProtein() != null && food.getCarbohydrates() != null && food.getFat() != null &&
                food.getCalories() <= targetCalories * 0.4) {  // 单个食物不超过40%总热量
                candidateFoods.add(food);
            }
        }
        
        if (candidateFoods.isEmpty()) {
            return;
        }
        
        // ===== 多阶段优化算法 =====
        List<FoodSelection> selectedFoods = multiStageOptimization(
            candidateFoods,
            targetCalories, 
            targetProtein, 
            targetCarbs, 
            targetFat,
            minProtein,
            minFat,
            goal
        );
        
        // 转换为响应格式
        if (selectedFoods != null && !selectedFoods.isEmpty()) {
            List<AnalysisResponse.DailyPlanItem> planItems = new ArrayList<>();
            double totalCal = 0, totalPro = 0, totalCarb = 0, totalFt = 0;
            
            for (FoodSelection selection : selectedFoods) {
                Food food = selection.food;
                double servings = selection.servings;
                
                AnalysisResponse.DailyPlanItem item = new AnalysisResponse.DailyPlanItem();
                item.setFoodId(food.getId());  // 设置食物ID
                item.setFoodName(food.getName());
                item.setPortion(String.format("%.1f份(%s)", servings, food.getUnit()));
                item.setCalories(Math.round(food.getCalories() * servings * 10.0) / 10.0);
                item.setProtein(Math.round(food.getProtein() * servings * 10.0) / 10.0);
                item.setCarbs(Math.round(food.getCarbohydrates() * servings * 10.0) / 10.0);
                item.setFat(Math.round(food.getFat() * servings * 10.0) / 10.0);
                
                planItems.add(item);
                
                totalCal += item.getCalories();
                totalPro += item.getProtein();
                totalCarb += item.getCarbs();
                totalFt += item.getFat();
            }
            
            response.setDailyPlan(planItems);
            
            // 设置总计
            AnalysisResponse.PlanSummary summary = new AnalysisResponse.PlanSummary();
            
            // 根据三大营养素计算热量（4-4-9公式），确保数据一致性
            double calculatedCalories = totalPro * 4 + totalCarb * 4 + totalFt * 9;
            
            summary.setTotalCalories(Math.round(calculatedCalories * 10.0) / 10.0);
            summary.setTotalProtein(Math.round(totalPro * 10.0) / 10.0);
            summary.setTotalCarbs(Math.round(totalCarb * 10.0) / 10.0);
            summary.setTotalFat(Math.round(totalFt * 10.0) / 10.0);
            response.setPlanSummary(summary);
        }
    }
    
    /**
     * 计算食物的营养分数（用于排序和优化）
     * 根据用户目标调整评分策略
     */
    private double calculateNutritionScore(Food food, double targetProtein, 
                                          double targetCarbs, double targetFat, 
                                          double targetCalories, String goal) {
        double score = 0;
        
        double proteinCal = food.getProtein() * 4;
        double carbCal = food.getCarbohydrates() * 4;
        double fatCal = food.getFat() * 9;
        double totalCal = proteinCal + carbCal + fatCal;
        
        if (totalCal <= 0) {
            return 0;
        }
        
        double actualProteinRatio = proteinCal / totalCal;
        double actualCarbRatio = carbCal / totalCal;
        double actualFatRatio = fatCal / totalCal;
        
        // 计算目标比例
        double targetProteinRatio = (targetProtein * 4) / targetCalories;
        double targetCarbRatio = (targetCarbs * 4) / targetCalories;
        double targetFatRatio = (targetFat * 9) / targetCalories;
        
        if (goal.equals("cut")) {
            // 减脂期：优先选择高蛋白、高碳水、适量脂肪的食物
            // 蛋白质分数：40%
            score += actualProteinRatio * 40;
            
            // 碳水分数：30%
            score += actualCarbRatio * 30;
            
            // 脂肪分数：20%（接近目标比例得分高）
            double fatDeviation = Math.abs(actualFatRatio - targetFatRatio);
            score += (1 - Math.min(fatDeviation * 2, 1.0)) * 20;
            
            // 整体均衡性：10%
            double totalDeviation = Math.abs(actualProteinRatio - targetProteinRatio) +
                                  Math.abs(actualCarbRatio - targetCarbRatio) +
                                  Math.abs(actualFatRatio - targetFatRatio);
            score += (1 - Math.min(totalDeviation, 1.0)) * 10;
            
        } else if (goal.equals("bulk")) {
            // 增肌期：优先选择高碳水、高蛋白的食物
            // 碳水分数：40%
            score += actualCarbRatio * 40;
            
            // 蛋白质分数：35%
            score += actualProteinRatio * 35;
            
            // 均衡性：25%
            double totalDeviation = Math.abs(actualProteinRatio - targetProteinRatio) +
                                  Math.abs(actualCarbRatio - targetCarbRatio) +
                                  Math.abs(actualFatRatio - targetFatRatio);
            score += (1 - Math.min(totalDeviation, 1.0)) * 25;
            
        } else {
            // 维持期：均衡选择
            double totalDeviation = Math.abs(actualProteinRatio - targetProteinRatio) +
                                  Math.abs(actualCarbRatio - targetCarbRatio) +
                                  Math.abs(actualFatRatio - targetFatRatio);
            score = (1 - Math.min(totalDeviation, 1.0)) * 100;
        }
        
        return score;
    }
    
    /**
     * 营养约束冲突检测与解决
     * 当硬性约束与比例约束冲突时，自动调整目标热量
     */
    private ConflictResolution resolveNutritionConflicts(
            double targetCalories, double targetProtein, double targetCarbs, double targetFat,
            double minProtein, double minFat,
            double minProteinRatio, double maxProteinRatio,
            double minFatRatio, double maxFatRatio) {
        
        ConflictResolution resolution = new ConflictResolution();
        resolution.adjustedCalories = targetCalories;
        resolution.adjustedProtein = Math.max(targetProtein, minProtein);  // 确保满足硬性约束
        resolution.adjustedFat = Math.max(targetFat, minFat);
        resolution.adjustedCarbs = targetCarbs;
        resolution.hasConflict = false;
        resolution.warningMessage = "";
        
        // 计算满足硬性约束所需的最小热量
        double minCaloriesByProtein = minProtein * 4 / maxProteinRatio;  // 蛋白质不超过30%所需的最小热量
        double minCaloriesByFat = minFat * 9 / maxFatRatio;              // 脂肪不超过30%所需的最小热量
        double minRequiredCalories = Math.max(minCaloriesByProtein, minCaloriesByFat);
        
        // 检测是否存在约束冲突
        if (minRequiredCalories > targetCalories) {
            // 存在冲突：硬性约束需要更多热量才能满足比例约束
            resolution.hasConflict = true;
            
            // 智能松弛策略：提高目标热量到可行范围
            double adjustedCalories = Math.ceil(minRequiredCalories / 100) * 100;  // 向上取整到百位
            
            // 限制调整幅度（最多增加20%）
            if (adjustedCalories > targetCalories * 1.2) {
                adjustedCalories = targetCalories * 1.2;
                // 如果调整后仍无法满足，松弛硬性约束10%
                if (adjustedCalories < minRequiredCalories) {
                    resolution.adjustedProtein = minProtein * 0.9;
                    resolution.adjustedFat = minFat * 0.9;
                    resolution.warningMessage = "⚠️ 注意：由于您的体重与目标热量存在冲突，已适当调整营养需求。" +
                        "建议咨询营养师制定更个性化的方案。";
                } else {
                    resolution.warningMessage = String.format(
                        "⚠️ 注意：为满足基本营养需求（蛋白质≥%.0fg，脂肪≥%.0fg），" +
                        "已将目标热量从%.0f千卡调整为%.0f千卡。这样可以确保营养比例在健康范围内。",
                        minProtein, minFat, targetCalories, adjustedCalories
                    );
                }
            } else {
                resolution.warningMessage = String.format(
                    "⚠️ 注意：为满足基本营养需求（蛋白质≥%.0fg，脂肪≥%.0fg），" +
                    "已将目标热量从%.0f千卡调整为%.0f千卡。这样可以确保营养比例在健康范围内。",
                    minProtein, minFat, targetCalories, adjustedCalories
                );
            }
            
            resolution.adjustedCalories = adjustedCalories;
            
            // 重新计算营养素分配
            double proteinCalories = resolution.adjustedProtein * 4;
            double fatCalories = resolution.adjustedFat * 9;
            double remainingCalories = adjustedCalories - proteinCalories - fatCalories;
            resolution.adjustedCarbs = Math.max(remainingCalories / 4, 0);
        }
        
        return resolution;
    }
    
    /**
     * 多阶段优化算法 + 局部搜索
     * 阶段1：确保满足硬性约束（蛋白质、脂肪最低需求）
     * 阶段2：优化营养比例（调整向目标比例）
     * 阶段3：微调平衡（精细调整份数）
     * 阶段4：局部搜索优化（调整份数、替换同类食物）
     */
    private List<FoodSelection> multiStageOptimization(
            List<Food> foods,
            double targetCalories,
            double targetProtein,
            double targetCarbs,
            double targetFat,
            double minProtein,
            double minFat,
            String goal) {
        
        List<FoodSelection> result = new ArrayList<>();
        
        // 累计已选择的营养素
        double accumulatedCalories = 0;
        double accumulatedProtein = 0;
        double accumulatedCarbs = 0;
        double accumulatedFat = 0;
        
        // ===== 阶段1：满足硬性约束 =====
        // 按蛋白质密度排序，优先选择高蛋白食物
        List<Food> proteinFoods = new ArrayList<>(foods);
        proteinFoods.sort((f1, f2) -> {
            double ratio1 = f1.getProtein() / f1.getCalories();
            double ratio2 = f2.getProtein() / f2.getCalories();
            return Double.compare(ratio2, ratio1);
        });
        
        // 满足蛋白质硬性约束
        for (Food food : proteinFoods) {
            if (accumulatedProtein >= minProtein) break;
            if (accumulatedCalories >= targetCalories * 0.6) break;  // 不超过60%热量
            
            // 计算需要多少份才能满足蛋白质需求
            double neededProtein = minProtein - accumulatedProtein;
            double servings = Math.min(neededProtein / food.getProtein(), 2.0);
            servings = Math.max(servings, 0.5);  // 至少0.5份
            servings = Math.round(servings * 2) / 2.0;  // 四舍五入到0.5
            
            // 检查热量是否超标
            if (accumulatedCalories + food.getCalories() * servings > targetCalories * 0.8) {
                servings = (targetCalories * 0.8 - accumulatedCalories) / food.getCalories();
                servings = Math.round(servings * 2) / 2.0;
            }
            
            if (servings >= 0.5) {
                FoodSelection selection = new FoodSelection();
                selection.food = food;
                selection.servings = servings;
                result.add(selection);
                
                accumulatedCalories += food.getCalories() * servings;
                accumulatedProtein += food.getProtein() * servings;
                accumulatedCarbs += food.getCarbohydrates() * servings;
                accumulatedFat += food.getFat() * servings;
            }
        }
        
        // 满足脂肪硬性约束
        if (accumulatedFat < minFat && accumulatedCalories < targetCalories * 0.7) {
            List<Food> fatFoods = new ArrayList<>(foods);
            fatFoods.sort((f1, f2) -> {
                double ratio1 = f1.getFat() / f1.getCalories();
                double ratio2 = f2.getFat() / f2.getCalories();
                return Double.compare(ratio2, ratio1);
            });
            
            for (Food food : fatFoods) {
                if (accumulatedFat >= minFat) break;
                if (accumulatedCalories >= targetCalories * 0.7) break;
                
                // 避免重复添加
                boolean alreadyAdded = false;
                for (FoodSelection sel : result) {
                    if (sel.food.getId().equals(food.getId())) {
                        alreadyAdded = true;
                        break;
                    }
                }
                if (alreadyAdded) continue;
                
                double neededFat = minFat - accumulatedFat;
                double servings = Math.min(neededFat / food.getFat(), 1.5);
                servings = Math.max(servings, 0.5);
                servings = Math.round(servings * 2) / 2.0;
                
                if (servings >= 0.5) {
                    FoodSelection selection = new FoodSelection();
                    selection.food = food;
                    selection.servings = servings;
                    result.add(selection);
                    
                    accumulatedCalories += food.getCalories() * servings;
                    accumulatedProtein += food.getProtein() * servings;
                    accumulatedCarbs += food.getCarbohydrates() * servings;
                    accumulatedFat += food.getFat() * servings;
                }
            }
        }
        
        // ===== 阶段2：优化营养比例 =====
        // 按营养均衡性评分排序
        List<Food> balancedFoods = new ArrayList<>(foods);
        balancedFoods.sort((f1, f2) -> {
            double score1 = calculateNutritionScore(f1, targetProtein, targetCarbs, targetFat, targetCalories, goal);
            double score2 = calculateNutritionScore(f2, targetProtein, targetCarbs, targetFat, targetCalories, goal);
            return Double.compare(score2, score1);
        });
        
        // 用"改善度检查"确保每一步都向目标靠近
        for (Food food : balancedFoods) {
            if (accumulatedCalories >= targetCalories * 0.85) break;
            if (result.size() >= 8) break;
            
            // 避免重复添加
            boolean alreadyAdded = false;
            for (FoodSelection sel : result) {
                if (sel.food.getId().equals(food.getId())) {
                    alreadyAdded = true;
                    break;
                }
            }
            if (alreadyAdded) continue;
            
            // 计算当前比例偏差
            double currentProteinRatio = (accumulatedProtein * 4) / Math.max(accumulatedCalories, 1);
            double currentCarbRatio = (accumulatedCarbs * 4) / Math.max(accumulatedCalories, 1);
            double currentFatRatio = (accumulatedFat * 9) / Math.max(accumulatedCalories, 1);
            
            double targetProteinRatio = (targetProtein * 4) / targetCalories;
            double targetCarbRatio = (targetCarbs * 4) / targetCalories;
            double targetFatRatio = (targetFat * 9) / targetCalories;
            
            double currentDeviation = Math.abs(currentProteinRatio - targetProteinRatio) +
                                     Math.abs(currentCarbRatio - targetCarbRatio) +
                                     Math.abs(currentFatRatio - targetFatRatio);
            
            // 计算添加该食物后的比例偏差
            double testServings = 1.0;
            double testCalories = accumulatedCalories + food.getCalories() * testServings;
            double testProtein = accumulatedProtein + food.getProtein() * testServings;
            double testCarbs = accumulatedCarbs + food.getCarbohydrates() * testServings;
            double testFat = accumulatedFat + food.getFat() * testServings;
            
            double testProteinRatio = (testProtein * 4) / testCalories;
            double testCarbRatio = (testCarbs * 4) / testCalories;
            double testFatRatio = (testFat * 9) / testCalories;
            
            double testDeviation = Math.abs(testProteinRatio - targetProteinRatio) +
                                  Math.abs(testCarbRatio - targetCarbRatio) +
                                  Math.abs(testFatRatio - targetFatRatio);
            
            // 只有当添加该食物能改善比例时才添加
            if (testDeviation < currentDeviation || accumulatedCalories < targetCalories * 0.5) {
                double servings = Math.min((targetCalories - accumulatedCalories) / food.getCalories(), 2.0);
                servings = Math.max(servings, 0.5);
                servings = Math.round(servings * 2) / 2.0;
                
                if (servings >= 0.5) {
                    FoodSelection selection = new FoodSelection();
                    selection.food = food;
                    selection.servings = servings;
                    result.add(selection);
                    
                    accumulatedCalories += food.getCalories() * servings;
                    accumulatedProtein += food.getProtein() * servings;
                    accumulatedCarbs += food.getCarbohydrates() * servings;
                    accumulatedFat += food.getFat() * servings;
                }
            }
        }
        
        // ===== 阶段3：微调平衡 =====
        // 如果热量不足，补充碳水化合物食物
        if (accumulatedCalories < targetCalories * 0.75) {
            List<Food> carbFoods = new ArrayList<>(foods);
            carbFoods.sort((f1, f2) -> {
                double ratio1 = f1.getCarbohydrates() / f1.getCalories();
                double ratio2 = f2.getCarbohydrates() / f2.getCalories();
                return Double.compare(ratio2, ratio1);
            });
            
            for (Food food : carbFoods) {
                if (accumulatedCalories >= targetCalories * 0.9) break;
                if (result.size() >= 10) break;
                
                boolean alreadyAdded = false;
                for (FoodSelection sel : result) {
                    if (sel.food.getId().equals(food.getId())) {
                        alreadyAdded = true;
                        break;
                    }
                }
                if (alreadyAdded) continue;
                
                double neededCalories = targetCalories * 0.9 - accumulatedCalories;
                double servings = Math.min(neededCalories / food.getCalories(), 2.0);
                servings = Math.max(servings, 0.5);
                servings = Math.round(servings * 2) / 2.0;
                
                if (servings >= 0.5) {
                    FoodSelection selection = new FoodSelection();
                    selection.food = food;
                    selection.servings = servings;
                    result.add(selection);
                    
                    accumulatedCalories += food.getCalories() * servings;
                    accumulatedProtein += food.getProtein() * servings;
                    accumulatedCarbs += food.getCarbohydrates() * servings;
                    accumulatedFat += food.getFat() * servings;
                }
            }
        }
        
        // ===== 阶段4：局部搜索优化 =====
        result = localSearchOptimization(
            result, 
            foods,
            targetCalories, 
            targetProtein, 
            targetCarbs, 
            targetFat,
            minProtein,
            minFat,
            goal
        );
        
        return result;
    }
    
    /**
     * 食物选择结果
     */
    private static class FoodSelection {
        Food food;
        double servings;  // 份数
    }
    
    /**
     * 局部搜索优化
     * 通过微调份数和替换同类食物来优化方案
     */
    private List<FoodSelection> localSearchOptimization(
            List<FoodSelection> currentSolution,
            List<Food> allFoods,
            double targetCalories,
            double targetProtein,
            double targetCarbs,
            double targetFat,
            double minProtein,
            double minFat,
            String goal) {
        
        if (currentSolution == null || currentSolution.isEmpty()) {
            return currentSolution;
        }
        
        List<FoodSelection> bestSolution = new ArrayList<>();
        for (FoodSelection sel : currentSolution) {
            FoodSelection copy = new FoodSelection();
            copy.food = sel.food;
            copy.servings = sel.servings;
            bestSolution.add(copy);
        }
        
        double bestScore = calculateSolutionScore(
            bestSolution, targetCalories, targetProtein, targetCarbs, targetFat, goal
        );
        
        // 最多进行3轮局部搜索
        int maxIterations = 3;
        boolean improved = true;
        
        for (int iter = 0; iter < maxIterations && improved; iter++) {
            improved = false;
            
            // 策略1：微调份数（±0.5份）
            for (int i = 0; i < bestSolution.size(); i++) {
                FoodSelection original = bestSolution.get(i);
                double originalServings = original.servings;
                
                // 尝试增加0.5份
                if (originalServings < 3.0) {
                    original.servings += 0.5;
                    double newScore = calculateSolutionScore(
                        bestSolution, targetCalories, targetProtein, targetCarbs, targetFat, goal
                    );
                    
                    if (newScore > bestScore && 
                        !violatesHardConstraints(bestSolution, targetCalories, minProtein, minFat)) {
                        bestScore = newScore;
                        improved = true;
                    } else {
                        original.servings = originalServings;
                    }
                }
                
                // 尝试减少0.5份
                if (!improved && originalServings > 0.5) {
                    original.servings -= 0.5;
                    double newScore = calculateSolutionScore(
                        bestSolution, targetCalories, targetProtein, targetCarbs, targetFat, goal
                    );
                    
                    if (newScore > bestScore && 
                        !violatesHardConstraints(bestSolution, targetCalories, minProtein, minFat)) {
                        bestScore = newScore;
                        improved = true;
                    } else {
                        original.servings = originalServings;
                    }
                }
            }
            
            // 策略2：尝试替换同类食物
            if (!improved) {
                for (int i = 0; i < bestSolution.size(); i++) {
                    FoodSelection current = bestSolution.get(i);
                    String currentCategory = current.food.getCategory();
                    
                    if (currentCategory == null) continue;
                    
                    // 找到同类但未被选择的食物
                    for (Food candidate : allFoods) {
                        if (currentCategory.equals(candidate.getCategory()) && 
                            !candidate.getId().equals(current.food.getId())) {
                            
                            // 检查是否已在方案中
                            boolean alreadyInSolution = false;
                            for (FoodSelection sel : bestSolution) {
                                if (sel.food.getId().equals(candidate.getId())) {
                                    alreadyInSolution = true;
                                    break;
                                }
                            }
                            
                            if (alreadyInSolution) continue;
                            
                            // 尝试替换
                            Food originalFood = current.food;
                            current.food = candidate;
                            
                            double newScore = calculateSolutionScore(
                                bestSolution, targetCalories, targetProtein, targetCarbs, targetFat, goal
                            );
                            
                            if (newScore > bestScore && 
                                !violatesHardConstraints(bestSolution, targetCalories, minProtein, minFat)) {
                                bestScore = newScore;
                                improved = true;
                                break;
                            } else {
                                current.food = originalFood;
                            }
                        }
                    }
                    
                    if (improved) break;
                }
            }
        }
        
        return bestSolution;
    }
    
    /**
     * 计算方案的综合评分
     * 考虑营养比例、常识性饮食结构、食物多样性等因素
     */
    private double calculateSolutionScore(
            List<FoodSelection> solution,
            double targetCalories,
            double targetProtein,
            double targetCarbs,
            double targetFat,
            String goal) {
        
        if (solution == null || solution.isEmpty()) {
            return 0;
        }
        
        // 计算总营养
        double totalPro = 0, totalCarb = 0, totalFat = 0;
        for (FoodSelection sel : solution) {
            totalPro += sel.food.getProtein() * sel.servings;
            totalCarb += sel.food.getCarbohydrates() * sel.servings;
            totalFat += sel.food.getFat() * sel.servings;
        }
        
        // 根据三大营养素计算热量（4-4-9公式）
        double totalCal = totalPro * 4 + totalCarb * 4 + totalFat * 9;
        
        if (totalCal <= 0) return 0;
        
        double score = 100.0;
        
        // 1. 热量接近度评分（权重30%）
        double calorieDeviation = Math.abs(totalCal - targetCalories) / targetCalories;
        double calorieScore = Math.max(0, 1 - calorieDeviation) * 30;
        
        // 2. 营养比例评分（权重25%）
        double proCal = totalPro * 4;
        double carbCal = totalCarb * 4;
        double fatCal = totalFat * 9;
        
        double actualProRatio = proCal / totalCal;
        double actualCarbRatio = carbCal / totalCal;
        double actualFatRatio = fatCal / totalCal;
        
        double targetProRatio = (targetProtein * 4) / targetCalories;
        double targetCarbRatio = (targetCarbs * 4) / targetCalories;
        double targetFatRatio = (targetFat * 9) / targetCalories;
        
        double ratioDeviation = Math.abs(actualProRatio - targetProRatio) +
                               Math.abs(actualCarbRatio - targetCarbRatio) +
                               Math.abs(actualFatRatio - targetFatRatio);
        double ratioScore = Math.max(0, 1 - ratioDeviation) * 25;
        
        // 3. 常识性饮食结构评分（权重30%）- 重点优化项
        double structureScore = 0;
        
        // 统计各类食物
        int poultryCount = 0;  // 禽肉
        int seafoodCount = 0;  // 水产
        int vegCount = 0;      // 蔬菜
        int mainFoodCount = 0; // 主食
        int fruitCount = 0;    // 水果
        
        double poultryProtein = 0;
        double seafoodProtein = 0;
        double totalProteinFromMeat = 0;
        
        for (FoodSelection sel : solution) {
            String category = sel.food.getCategory();
            if (category == null) continue;
            
            double protein = sel.food.getProtein() * sel.servings;
            
            switch (category) {
                case "禽肉":
                    poultryCount++;
                    poultryProtein += protein;
                    totalProteinFromMeat += protein;
                    break;
                case "水产":
                    seafoodCount++;
                    seafoodProtein += protein;
                    totalProteinFromMeat += protein;
                    break;
                case "蔬菜":
                    vegCount++;
                    break;
                case "主食":
                    mainFoodCount++;
                    break;
                case "水果":
                    fruitCount++;
                    break;
            }
        }
        
        // 3.1 优质蛋白占比（禽肉+鱼类应占总蛋白的40%以上）
        if (totalPro > 0) {
            double qualityProteinRatio = totalProteinFromMeat / totalPro;
            if (qualityProteinRatio >= 0.4) {
                structureScore += 10;
            } else if (qualityProteinRatio >= 0.3) {
                structureScore += 6;
            } else {
                structureScore += 2;  // 优质蛋白不足，扣分
            }
        }
        
        // 3.2 禽肉和水产的平衡性（两者都应该有）
        if (poultryCount > 0 && seafoodCount > 0) {
            structureScore += 8;  // 同时包含禽肉和鱼类，加分
        } else if (poultryCount > 0 || seafoodCount > 0) {
            structureScore += 4;  // 只有一种
        }
        
        // 3.3 蔬菜必须有（1-3种为宜）
        if (vegCount >= 1 && vegCount <= 3) {
            structureScore += 6;
        } else if (vegCount > 3) {
            structureScore += 3;  // 蔬菜种类过多
        }
        
        // 3.4 主食必须有（1-2种为宜）
        if (mainFoodCount >= 1 && mainFoodCount <= 2) {
            structureScore += 4;
        } else if (mainFoodCount > 2) {
            structureScore += 2;
        }
        
        // 3.5 水果适量（0-2种）
        if (fruitCount >= 1 && fruitCount <= 2) {
            structureScore += 2;
        }
        
        // 4. 食物多样性评分（权重15%）
        int foodCount = solution.size();
        double diversityScore = 0;
        if (foodCount >= 6 && foodCount <= 10) {
            diversityScore = 15;  // 理想范围
        } else if (foodCount >= 4 && foodCount < 6) {
            diversityScore = 10;  // 稍少
        } else if (foodCount > 10) {
            diversityScore = 8;   // 稍多
        } else {
            diversityScore = 5;   // 太少
        }
        
        score = calorieScore + ratioScore + structureScore + diversityScore;
        
        return score;
    }
    
    /**
     * 检查是否违反硬性约束
     */
    private boolean violatesHardConstraints(
            List<FoodSelection> solution,
            double targetCalories,
            double minProtein,
            double minFat) {
        
        double totalPro = 0, totalCarb = 0, totalFat = 0;
        for (FoodSelection sel : solution) {
            totalPro += sel.food.getProtein() * sel.servings;
            totalCarb += sel.food.getCarbohydrates() * sel.servings;
            totalFat += sel.food.getFat() * sel.servings;
        }
        
        // 根据三大营养素计算热量（4-4-9公式）
        double totalCal = totalPro * 4 + totalCarb * 4 + totalFat * 9;
        
        // 热量不能超标太多（不超过120%）
        if (totalCal > targetCalories * 1.2) return true;
        
        // 热量不能太低（不低于70%）
        if (totalCal < targetCalories * 0.7) return true;
        
        // 蛋白质和脂肪必须满足最低需求
        if (totalPro < minProtein * 0.95) return true;
        if (totalFat < minFat * 0.95) return true;
        
        return false;
    }
    
    /**
     * 约束冲突解决方案
     */
    private static class ConflictResolution {
        double adjustedCalories;      // 调整后的目标热量
        double adjustedProtein;       // 调整后的目标蛋白质
        double adjustedCarbs;         // 调整后的目标碳水
        double adjustedFat;           // 调整后的目标脂肪
        boolean hasConflict;          // 是否存在约束冲突
        String warningMessage;        // 警告信息
    }
}