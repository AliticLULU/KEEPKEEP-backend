package org.example.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.example.common.Result;
import org.example.dto.UserProfileRequest;
import org.example.dto.UserProfileResponse;
import org.example.entity.User;
import org.example.entity.Post;
import org.example.service.UserService;
import org.example.service.PostService;
import org.example.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private PostService postService;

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

    @GetMapping("/profile")
    public Result<UserProfileResponse> getProfile(@RequestHeader(value = "Authorization", required = false) String authorization) {
        Long userId = extractUserIdFromToken(authorization);
        if (userId == null) {
            return Result.error(401, "未登录或token无效");
        }
        User user = userService.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        // 计算动态数量
        Integer postCount = (int) postService.count(
            new QueryWrapper<Post>()
                .eq("user_id", userId)
                .eq("status", 1)
        );

        // 计算获赞总数
        Integer likeCount = postService.list(
            new QueryWrapper<Post>()
                .eq("user_id", userId)
                .eq("status", 1)
        ).stream()
         .mapToInt(Post::getLikeCount)
         .sum();

        UserProfileResponse response = new UserProfileResponse(user, postCount, likeCount);
        return Result.success(response);
    }

    @PutMapping("/profile")
    public Result<User> updateProfile(@RequestHeader(value = "Authorization", required = false) String authorization,
                                      @RequestBody UserProfileRequest request) {
        Long userId = extractUserIdFromToken(authorization);
        System.out.println(request);
        if (userId == null) {
            return Result.error(401, "未登录或token无效");
        }
        User user = userService.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }

        if (request.getNickname() != null) {
            user.setNickname(request.getNickname());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        if (request.getAvatar() != null) {
            user.setAvatar(request.getAvatar());
        }
        if (request.getBio() != null) {
            user.setBio(request.getBio());
        }
        if (request.getGender() != null) {
            user.setGender(request.getGender());
        }
        if (request.getBirthday() != null) {
            try {
                LocalDate birthday = LocalDate.parse(request.getBirthday());
                user.setBirthday(birthday);
            } catch (Exception e) {
                return Result.error("生日格式错误，应为 yyyy-MM-dd");
            }
        }
        if (request.getFitnessGoal() != null) {
            user.setFitnessGoal(request.getFitnessGoal());
        }
        if (request.getFitnessLevel() != null) {
            user.setFitnessLevel(request.getFitnessLevel());
        }
        if (request.getHeight() != null) {
            user.setHeight(request.getHeight());
        }
        if (request.getWeight() != null) {
            user.setWeight(request.getWeight());
        }
        if (request.getLocation() != null) {
            user.setLocation(request.getLocation());
        }

        userService.updateById(user);
        return Result.success(user);
    }

    @GetMapping("/avatar/{userId}")
    public Result<String> getUserAvatar(@PathVariable Long userId) {
        User user = userService.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        String avatar = user.getAvatar();
        if (avatar == null || avatar.isEmpty()) {
            return Result.success("");
        }
        return Result.success(avatar);
    }
}
