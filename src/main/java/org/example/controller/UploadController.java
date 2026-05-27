package org.example.controller;

import org.example.common.Result;
import org.example.entity.User;
import org.example.service.CosUploadService;
import org.example.service.UserService;
import org.example.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class UploadController {

    @Autowired
    private CosUploadService cosUploadService;

    @Autowired
    private UserService userService;

    private Long extractUserIdFromToken(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return null;
        }
        String token = authorization.replace("Bearer ", "");
        if (!JwtUtil.validateToken(token)) {
            return null;
        }
        return JwtUtil.extractUserId(token);
    }

    @PostMapping("/avatar")
    public Result<Map<String, Object>> uploadAvatar(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam("file") MultipartFile file) {
        
        Long userId = extractUserIdFromToken(authorization);
        if (userId == null) {
            return Result.error(401, "未登录或token无效");
        }

        try {
            String avatarUrl = cosUploadService.uploadAvatar(file);
            
            User user = userService.getById(userId);
            if (user != null) {
                // 删除旧头像（如果存在）
                if (user.getAvatar() != null && !user.getAvatar().isEmpty()) {
                    cosUploadService.deleteFile(user.getAvatar());
                }
                
                user.setAvatar(avatarUrl);
                userService.updateById(user);
            }

            Map<String, Object> result = new HashMap<>();
            result.put("url", avatarUrl);
            return Result.success(result);
            
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 上传帖子图片（仅返回URL，不更新用户头像）
     * POST /api/user/post-image
     */
    @PostMapping("/post-image")
    public Result<Map<String, Object>> uploadPostImage(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestParam("file") MultipartFile file) {
        
        System.out.println("收到帖子图片上传请求: " + (file != null ? file.getOriginalFilename() : "null"));
        Long userId = extractUserIdFromToken(authorization);
        if (userId == null) {
            return Result.error(401, "未登录或token无效");
        }

        try {
            // 上传图片，返回URL
            String imageUrl = cosUploadService.uploadAvatar(file);
            System.out.println("上传成功，返回URL: " + imageUrl);

            Map<String, Object> result = new HashMap<>();
            result.put("url", imageUrl);
            return Result.success(result);
            
        } catch (Exception e) {
            System.out.println("上传失败: " + e.getMessage());
            e.printStackTrace();
            return Result.error(e.getMessage());
        }
    }
}
