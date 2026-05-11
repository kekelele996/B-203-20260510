package com.example.tourism.controller;

import com.example.tourism.entity.Admin;
import com.example.tourism.entity.User;
import com.example.tourism.repository.AdminRepository;
import com.example.tourism.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AdminRepository adminRepository;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> loginData) {
        try {
            String identifier = loginData.get("username");
            String password = loginData.get("password");
            String type = loginData.get("type"); // "user" or "admin"
            
            if (identifier != null) identifier = identifier.trim();
            if (password != null) password = password.trim();
            System.out.println("Login attempt: " + identifier + ", type: " + type);

            if (identifier == null || identifier.isEmpty() || password == null || password.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("请填写完整信息");
            }
            if ("admin".equals(type)) {
                Admin admin = adminRepository.findByUsername(identifier);
                boolean match = admin != null && admin.getPassword() != null && admin.getPassword().equals(password);
                if (match) {
                    admin.setPassword(null);
                    return ResponseEntity.ok(admin);
                }
                // 如果账号存在但密码错误，或者账号不存在，统一返回用户名或密码错误
                // 这样更符合安全规范，也解决了用户提到的“没有权限”报错不准确的问题
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("用户名或密码错误");
            } else {
                User user = null;
                // Try by username first
                if (identifier != null && !identifier.contains("@")) {
                    List<User> users = userRepository.findByUsername(identifier);
                    if (users != null && !users.isEmpty()) {
                        user = users.get(0);
                    }
                }
                // If not found or identifier looks like email, try by email
                if (user == null && identifier != null && !identifier.isEmpty()) {
                    List<User> users = userRepository.findByEmail(identifier.toLowerCase());
                    if (users != null && !users.isEmpty()) {
                        user = users.get(0);
                    }
                }
                boolean match = user != null && user.getPassword() != null && user.getPassword().equals(password);
                if (match) {
                    user.setPassword(null);
                    return ResponseEntity.ok(user);
                }
                System.out.println("User found: " + (user != null) + ", pass match: " + match);
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("用户名或密码错误");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("服务器错误");
        }
    }
    
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        if (user.getUsername() != null) {
            user.setUsername(user.getUsername().trim());
        }
        if (user.getEmail() != null) {
            user.setEmail(user.getEmail().trim().toLowerCase());
        }
        if (user.getPassword() != null) {
            user.setPassword(user.getPassword().trim());
        }
        // Basic validation
        if (user.getUsername() == null || user.getUsername().isEmpty()
                || user.getPassword() == null || user.getPassword().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("请填写完整信息");
        }
        // Normalize empty email to null
        if (user.getEmail() != null && user.getEmail().isEmpty()) {
            user.setEmail(null);
        }
        // Duplicate checks
        if (user.getUsername() != null && !userRepository.findByUsername(user.getUsername()).isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("用户名已存在");
        }
        if (user.getEmail() != null && !userRepository.findByEmail(user.getEmail()).isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("邮箱已存在");
        }
        if (user.getRole() == null || user.getRole().isEmpty()) {
            user.setRole("USER");
        }
        User saved = userRepository.save(user);
        saved.setPassword(null);
        return ResponseEntity.ok(saved);
    }
}
