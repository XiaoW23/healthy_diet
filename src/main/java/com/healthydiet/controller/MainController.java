package com.healthydiet.controller;

import com.healthydiet.service.FoodService;
import com.healthydiet.entity.Food;
import com.healthydiet.dto.AnalysisRequest;
import com.healthydiet.dto.AnalysisResponse;
import com.healthydiet.service.AnalysisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class MainController {
    
    private static final Logger logger = LoggerFactory.getLogger(MainController.class);
    
    @Autowired
    private FoodService foodService;

    @Autowired
    private AnalysisService analysisService;
    
    @GetMapping("/")
    public String index() {
        return "index";
    }
    
    @GetMapping("/foods")
    public String foods(Model model) {
        List<Food> foods = foodService.getAllFoods();
        logger.info("Retrieved {} foods from database", foods.size());
        foods.forEach(food -> logger.debug("Food: {}", food));
        model.addAttribute("foods", foods);
        return "foods";
    }
    
    @GetMapping("/foods/{id}")
    public String foodDetail(@PathVariable Long id, Model model) {
        Food food = foodService.getFoodById(id);
        logger.info("Retrieved food details for ID: {}", id);
        model.addAttribute("food", food);
        return "food-detail";
    }
    
    @GetMapping(value = "/analysis", produces = "text/html; charset=UTF-8")
    public String analysis() {
        return "analysis";
    }

    @PostMapping(value = "/analysis", produces = "text/html; charset=UTF-8")
    public String doAnalysis(@Valid @ModelAttribute AnalysisRequest request, BindingResult bindingResult, Model model, HttpSession session) {
        logger.info("Start analysis for user: height={}, weight={}, targetWeight={}, age={}, gender={}",
                request.getHeight(), request.getWeight(), request.getTargetWeight(), request.getAge(), request.getGender());
        
        // 如果有验证错误，返回到分析页面并显示错误信息
        if (bindingResult.hasErrors()) {
            String errorMessages = bindingResult.getAllErrors().stream()
                .map(error -> {
                    if (error instanceof FieldError) {
                        FieldError fieldError = (FieldError) error;
                        return fieldError.getField() + ": " + error.getDefaultMessage();
                    }
                    return error.getDefaultMessage();
                })
                .collect(Collectors.joining("; "));
            
            logger.warn("数据验证失败: {}", errorMessages);
            model.addAttribute("errorMessage", "输入数据不合理：" + errorMessages);
            return "analysis";
        }
        
        AnalysisResponse result = analysisService.analyze(request, session);
        model.addAttribute("request", request);
        model.addAttribute("result", result);
        return "analysis-result";
    }
}