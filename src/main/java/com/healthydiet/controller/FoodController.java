package com.healthydiet.controller;

import com.healthydiet.entity.Food;
import com.healthydiet.repository.FoodRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.stream.Collectors;
import java.util.LinkedHashSet;
import java.util.Set;

@Controller
@RequestMapping("/food-management")
public class FoodController {

    @Autowired
    private FoodRepository foodRepository;

    @GetMapping
    public String listFoods(Model model) {
        List<Food> foods = foodRepository.findAll();
        
        model.addAttribute("foods", foods);
        return "foods/list";
    }
} 