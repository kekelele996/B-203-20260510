package com.example.tourism.controller;

import com.example.tourism.entity.User;
import com.example.tourism.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @GetMapping
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<?> createUser(@RequestBody User user) {
        if (user.getUsername() != null) {
            user.setUsername(user.getUsername().trim());
        }
        if (user.getUsername() == null || user.getUsername().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("请填写用户名");
        }
        if (user.getEmail() != null) {
            user.setEmail(user.getEmail().trim().toLowerCase());
        }
        if (user.getPassword() != null) {
            user.setPassword(user.getPassword().trim());
        }
        if (user.getEmail() != null && user.getEmail().isEmpty()) {
            user.setEmail(null);
        }
        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            user.setPassword("123456");
        }
        if (user.getUsername() != null && !userRepository.findByUsername(user.getUsername()).isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("用户名已存在");
        }
        if (user.getEmail() != null && !userRepository.findByEmail(user.getEmail()).isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("邮箱已存在");
        }
        
        if (user.getCreateTime() == null) {
            user.setCreateTime(java.time.LocalDateTime.now());
        }
        if (user.getRole() == null || user.getRole().isEmpty()) {
            user.setRole("USER");
        }
        return ResponseEntity.ok(userRepository.save(user));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody User userDetails) {
        User user = userRepository.findById(id).orElse(null);
        if (user != null) {
            // Check if username is changing and if new username exists
            if (userDetails.getUsername() != null && !userDetails.getUsername().equals(user.getUsername())) {
                if (!userRepository.findByUsername(userDetails.getUsername()).isEmpty()) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("用户名已存在");
                }
                user.setUsername(userDetails.getUsername());
            }
            
            // Check if email is changing and if new email exists
            if (userDetails.getEmail() != null && !userDetails.getEmail().equals(user.getEmail())) {
                String newEmail = userDetails.getEmail().trim().toLowerCase();
                if (newEmail.isEmpty()) {
                    newEmail = null;
                }
                if (newEmail != null && !userRepository.findByEmail(newEmail).isEmpty()) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("邮箱已存在");
                }
                user.setEmail(newEmail);
            }

            user.setPhone(userDetails.getPhone());
            if (userDetails.getPassword() != null && !userDetails.getPassword().isEmpty()) {
                user.setPassword(userDetails.getPassword());
            }
            return ResponseEntity.ok(userRepository.save(user));
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable Long id) {
        userRepository.deleteById(id);
    }
}
