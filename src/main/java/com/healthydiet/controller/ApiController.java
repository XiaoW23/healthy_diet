package com.healthydiet.controller;

import com.healthydiet.dto.AnalysisRequest;
import com.healthydiet.dto.AnalysisResponse;
import com.healthydiet.entity.AnalysisHistory;
import com.healthydiet.entity.Food;
import com.healthydiet.repository.AnalysisHistoryRepository;
import com.healthydiet.service.AnalysisService;
import com.healthydiet.service.FoodService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpSession;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class ApiController {

    @Autowired
    private FoodService foodService;

    @Autowired
    private AnalysisService analysisService;
    
    @Autowired
    private AnalysisHistoryRepository analysisHistoryRepository;

    @GetMapping("/foods")
    public List<Food> getAllFoods() {
        List<Food> foods = foodService.getAllFoods();
        System.out.println("Retrieved " + foods.size() + " foods from database");
        return foods;
    }

    @GetMapping("/foods/{id}")
    public Food getFoodById(@PathVariable Long id) {
        return foodService.getFoodById(id);
    }

    @PostMapping("/analysis")
    public AnalysisResponse analyze(@RequestBody AnalysisRequest request, HttpSession session) {
        return analysisService.analyze(request, session);
    }
    
    /**
     * 获取当前用户的体重历史记录
     */
    @GetMapping("/weight-history")
    public Map<String, Object> getWeightHistory(HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            result.put("success", false);
            result.put("message", "请先登录");
            return result;
        }
        
        try {
            // 计算最近一个月的时间范围
            java.time.LocalDateTime endDate = java.time.LocalDateTime.now();
            java.time.LocalDateTime startDate = endDate.minusMonths(1);
            
            System.out.println("查询用户ID: " + userId + " 的历史记录，时间范围: " + startDate + " 到 " + endDate);
            
            // 获取最近1个月的记录（按时间升序）
            List<AnalysisHistory> histories = analysisHistoryRepository.findByUserIdAndCreatedAtBetweenOrderByCreatedAtAsc(
                userId, startDate, endDate);
            
            System.out.println("找到 " + histories.size() + " 条历史记录");
            
            // 转换为前端需要的格式
            List<Map<String, Object>> data = histories.stream()
                .map(h -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("id", h.getId());  // 添加id用于后续的编辑/删除
                    item.put("date", h.getCreatedAt().toString());
                    item.put("weight", h.getWeight());
                    item.put("targetWeight", h.getTargetWeight());
                    item.put("bmi", h.getBmi());
                    return item;
                })
                .collect(Collectors.toList());
            
            result.put("success", true);
            result.put("data", data);
        } catch (Exception e) {
            e.printStackTrace();  // 打印完整的异常堆栈
            result.put("success", false);
            result.put("message", "获取历史记录失败: " + e.getMessage());
        }
        
        return result;
    }
    
    /**
     * 强制保存分析历史记录（用户确认后）
     */
    @PostMapping("/save-analysis-history")
    public Map<String, Object> saveAnalysisHistory(@RequestBody Map<String, Object> data, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            result.put("success", false);
            result.put("message", "请先登录");
            return result;
        }
        
        try {
            // 从请求中获取分析数据
            AnalysisHistory history = new AnalysisHistory();
            history.setUserId(userId);
            history.setHeight(((Number) data.get("height")).doubleValue());
            history.setWeight(((Number) data.get("weight")).doubleValue());
            history.setTargetWeight(((Number) data.get("targetWeight")).doubleValue());
            history.setAge(((Number) data.get("age")).intValue());
            history.setGender((String) data.get("gender"));
            
            if (data.get("activityLevel") != null) {
                history.setActivityLevel(((Number) data.get("activityLevel")).intValue());
            }
            if (data.get("bmi") != null) {
                history.setBmi(((Number) data.get("bmi")).doubleValue());
            }
            if (data.get("bmr") != null) {
                history.setBmr(((Number) data.get("bmr")).doubleValue());
            }
            if (data.get("tdee") != null) {
                history.setTdee(((Number) data.get("tdee")).doubleValue());
            }
            if (data.get("recommendedCalories") != null) {
                history.setRecommendedCalories(((Number) data.get("recommendedCalories")).doubleValue());
            }
            if (data.get("recommendedProtein") != null) {
                history.setRecommendedProtein(((Number) data.get("recommendedProtein")).doubleValue());
            }
            if (data.get("recommendedCarbs") != null) {
                history.setRecommendedCarbs(((Number) data.get("recommendedCarbs")).doubleValue());
            }
            if (data.get("recommendedFat") != null) {
                history.setRecommendedFat(((Number) data.get("recommendedFat")).doubleValue());
            }
            
            // 处理自定义记录日期
            if (data.get("recordDate") != null) {
                try {
                    String recordDateStr = (String) data.get("recordDate");
                    java.time.LocalDate date = java.time.LocalDate.parse(recordDateStr);
                    java.time.LocalDateTime dateTime = date.atTime(12, 0);
                    history.setCreatedAt(dateTime);
                } catch (Exception e) {
                    System.err.println("日期解析失败: " + e.getMessage());
                }
            }
            
            analysisHistoryRepository.save(history);
            
            result.put("success", true);
            result.put("message", "历史记录保存成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "保存失败: " + e.getMessage());
        }
        
        return result;
    }
    
    /**
     * 删除指定的历史记录
     */
    @DeleteMapping("/history/{id}")
    public Map<String, Object> deleteHistory(@PathVariable Long id, HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            result.put("success", false);
            result.put("message", "请先登录");
            return result;
        }
        
        try {
            // 验证记录是否属于当前用户
            AnalysisHistory history = analysisHistoryRepository.findById(id).orElse(null);
            if (history == null) {
                result.put("success", false);
                result.put("message", "记录不存在");
                return result;
            }
            
            if (!history.getUserId().equals(userId)) {
                result.put("success", false);
                result.put("message", "无权删除此记录");
                return result;
            }
            
            analysisHistoryRepository.deleteById(id);
            result.put("success", true);
            result.put("message", "删除成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "删除失败: " + e.getMessage());
        }
        
        return result;
    }
    
    /**
     * 更新历史记录的日期
     */
    @PutMapping("/history/{id}/date")
    public Map<String, Object> updateHistoryDate(@PathVariable Long id, 
                                                  @RequestBody Map<String, String> data,
                                                  HttpSession session) {
        Map<String, Object> result = new HashMap<>();
        
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            result.put("success", false);
            result.put("message", "请先登录");
            return result;
        }
        
        try {
            // 验证记录是否属于当前用户
            AnalysisHistory history = analysisHistoryRepository.findById(id).orElse(null);
            if (history == null) {
                result.put("success", false);
                result.put("message", "记录不存在");
                return result;
            }
            
            if (!history.getUserId().equals(userId)) {
                result.put("success", false);
                result.put("message", "无权修改此记录");
                return result;
            }
            
            // 解析新日期（支持ISO 8601格式，如 "2025-12-22T01:39:58.000Z"）
            String newDateStr = data.get("date");
            java.time.Instant instant = java.time.Instant.parse(newDateStr);
            java.time.LocalDateTime newDateTime = java.time.LocalDateTime.ofInstant(instant, java.time.ZoneId.systemDefault());
            
            history.setCreatedAt(newDateTime);
            analysisHistoryRepository.save(history);
            
            result.put("success", true);
            result.put("message", "日期更新成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "更新失败: " + e.getMessage());
        }
        
        return result;
    }
} 