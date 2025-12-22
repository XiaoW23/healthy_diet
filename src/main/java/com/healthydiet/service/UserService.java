package com.healthydiet.service;

import com.healthydiet.entity.User;
import com.healthydiet.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

@Service
public class UserService {
    
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    
    @Autowired
    private UserRepository userRepository;
    
    /**
     * 用户注册
     */
    public boolean register(String username, String password, String email) {
        // 检查用户名是否已存在
        if (userRepository.existsByUsername(username)) {
            logger.warn("注册失败：用户名 {} 已存在", username);
            return false;
        }
        
        // 检查邮箱是否已存在
        if (userRepository.existsByEmail(email)) {
            logger.warn("注册失败：邮箱 {} 已存在", email);
            return false;
        }
        
        // 创建新用户
        User user = new User();
        user.setUsername(username);
        user.setPassword(password); // 实际项目中应该加密存储
        user.setEmail(email);
        
        userRepository.save(user);
        logger.info("用户 {} 注册成功", username);
        return true;
    }
    
    /**
     * 用户登录 - 返回用户对象或null
     */
    public User login(String username, String password) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            // 验证密码
            if (user.getPassword().equals(password)) {
                logger.info("用户 {} 登录成功", username);
                return user;
            }
        }
        
        logger.warn("用户 {} 登录失败：用户名或密码错误", username);
        return null;
    }
    
    /**
     * 用户登录 - 返回登录结果状态
     * @return 0-登录成功, 1-用户名不存在, 2-密码错误
     */
    public int loginWithStatus(String username, String password) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        
        if (!userOpt.isPresent()) {
            logger.warn("登录失败：用户名 {} 不存在", username);
            return 1; // 用户名不存在
        }
        
        User user = userOpt.get();
        if (!user.getPassword().equals(password)) {
            logger.warn("登录失败：用户 {} 密码错误", username);
            return 2; // 密码错误
        }
        
        logger.info("用户 {} 登录成功", username);
        return 0; // 登录成功
    }
    
    /**
     * 根据用户名查找用户
     */
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }
}
