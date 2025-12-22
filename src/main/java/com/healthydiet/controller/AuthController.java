package com.healthydiet.controller;

import com.healthydiet.entity.User;
import com.healthydiet.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.http.HttpSession;

@Controller
public class AuthController {
    
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);
    
    @Autowired
    private UserService userService;
    
    /**
     * 显示登录页面
     */
    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }
    
    /**
     * 显示注册页面
     */
    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }
    
    /**
     * 处理登录请求
     */
    @PostMapping("/login")
    public String login(@RequestParam String username, 
                       @RequestParam String password,
                       HttpSession session,
                       Model model) {
        
        int loginStatus = userService.loginWithStatus(username, password);
        
        if (loginStatus == 0) {
            // 登录成功，获取用户信息并存储到session
            User user = userService.findByUsername(username).get();
            session.setAttribute("currentUser", user);
            session.setAttribute("userId", user.getId());  // 同时存储userId方便其他地方使用
            logger.info("用户 {} (ID: {}) 登录成功，跳转到主页", username, user.getId());
            return "redirect:/";
        } else if (loginStatus == 1) {
            // 用户名不存在
            model.addAttribute("error", "该账号尚未注册，请先注册");
            model.addAttribute("username", username); // 保留用户输入的用户名
            return "login";
        } else {
            // 密码错误
            model.addAttribute("error", "密码错误，请重新输入");
            model.addAttribute("username", username); // 保留用户输入的用户名
            return "login";
        }
    }
    
    /**
     * 处理注册请求
     */
    @PostMapping("/register")
    public String register(@RequestParam String username,
                          @RequestParam String password,
                          @RequestParam String email,
                          Model model) {
        
        boolean success = userService.register(username, password, email);
        
        if (success) {
            // 注册成功，跳转到登录页
            model.addAttribute("success", "注册成功，请登录");
            return "login";
        } else {
            // 注册失败
            model.addAttribute("error", "用户名或邮箱已存在");
            return "register";
        }
    }
    
    /**
     * 退出登录
     */
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        logger.info("用户退出登录");
        return "redirect:/login";
    }
}
