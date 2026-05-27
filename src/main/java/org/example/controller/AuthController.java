package org.example.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.example.common.Result;
import org.example.entity.User;
import org.example.service.UserService;
import org.example.service.EmailVerificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import org.example.utils.JwtUtil;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmailVerificationService emailVerificationService;

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]{3,20}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    @PostMapping("/send-code")
    public Result<Void> sendVerificationCode(@RequestBody Map<String, String> params) {
        String email = params.get("email");

        if (!StringUtils.hasText(email)) {
            return Result.error("邮箱不能为空");
        }

        if (!EMAIL_PATTERN.matcher(email).matches()) {
            return Result.error("邮箱格式不正确");
        }

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getEmail, email);
        User existUser = userService.getOne(wrapper);
        if (existUser != null) {
            return Result.error("该邮箱已被注册");
        }

        boolean success = emailVerificationService.sendVerificationCode(email);
        if (success) {
            return Result.success(null, "验证码已发送，请注意查收（有效期5分钟）");
        } else {
            return Result.error("发送失败，请稍后重试");
        }
    }

    @PostMapping("/register")
    public Result<Map<String, Object>> register(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String email = params.get("email");
        String password = params.get("password");
        String code = params.get("code");

        // 1. 非空验证
        if (!StringUtils.hasText(username)) {
            return Result.error("用户名不能为空");
        }
        if (!StringUtils.hasText(email)) {
            return Result.error("邮箱不能为空");
        }
        if (!StringUtils.hasText(password)) {
            return Result.error("密码不能为空");
        }
        if (!StringUtils.hasText(code)) {
            return Result.error("验证码不能为空");
        }

        // 2. 格式验证
        if (!USERNAME_PATTERN.matcher(username).matches()) {
            return Result.error("用户名格式不正确，需3-20字符，只能包含字母、数字、下划线");
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            return Result.error("邮箱格式不正确");
        }
        if (password.length() < 6 || password.length() > 20) {
            return Result.error("密码长度需6-20字符");
        }

        // 3. 验证码验证
        boolean validCode = emailVerificationService.verifyAndUseCode(email, code);
        if (!validCode) {
            return Result.error("验证码无效或已过期");
        }

        // 4. 唯一性验证
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        User existUser = userService.getOne(wrapper);
        if (existUser != null) {
            return Result.error("用户名已存在");
        }

        wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getEmail, email);
        existUser = userService.getOne(wrapper);
        if (existUser != null) {
            return Result.error("邮箱已被注册");
        }

        // 5. 创建新用户
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setNickname(username);
        user.setStatus(1);
        user.setRole(1);
        user.setPostCount(0);
        user.setFollowerCount(0);
        user.setFollowingCount(0);
        user.setLikeCount(0);

        boolean success = userService.save(user);
        if (!success) {
            return Result.error("注册失败");
        }

        // 返回响应
        Map<String, Object> response = new HashMap<>();
        response.put("token", JwtUtil.generateToken(user.getId()));

        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("email", user.getEmail());
        userInfo.put("nickname", user.getNickname());

        response.put("user", userInfo);

        return Result.success(response);
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> params) {
        String email = params.get("email");
        String password = params.get("password");

        // 1. 非空验证
        if (!StringUtils.hasText(email)) {
            return Result.error("邮箱不能为空");
        }
        if (!StringUtils.hasText(password)) {
            return Result.error("密码不能为空");
        }

        // 2. 格式验证
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            return Result.error("邮箱格式不正确");
        }

        // 3. 查询用户
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getEmail, email);
        User user = userService.getOne(wrapper);

        if (user == null) {
            return Result.error("邮箱或密码错误");
        }

        // 4. 验证密码（使用 BCrypt 匹配）
        if (!passwordEncoder.matches(password, user.getPassword())) {
            return Result.error("邮箱或密码错误");
        }

        // 5. 检查用户状态
        if (user.getStatus() != 1) {
            return Result.error("账号已被禁用");
        }

        // 返回响应
        Map<String, Object> response = new HashMap<>();
        response.put("token", JwtUtil.generateToken(user.getId()));

        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("email", user.getEmail());
        userInfo.put("nickname", user.getNickname());

        response.put("user", userInfo);

        return Result.success(response);
    }
}
