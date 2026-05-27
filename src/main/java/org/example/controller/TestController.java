package org.example.controller;

import org.example.common.Result;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class TestController {

    @GetMapping("/hello")
    public Result<String> hello() {
        return Result.success("Hello, Spring Boot!");
    }

    @GetMapping("/user")
    public Result<Map<String, Object>> getUser() {
        Map<String, Object> user = new HashMap<>();
        user.put("id", 1);
        user.put("name", "张三");
        user.put("email", "zhangsan@example.com");
        return Result.success(user);
    }

    @PostMapping("/user")
    public Result<String> createUser(@RequestBody Map<String, String> params) {
        String name = params.get("name");
        if (name == null || name.isEmpty()) {
            return Result.error("用户名不能为空");
        }
        return Result.success("用户创建成功: " + name);
    }

    @GetMapping("/error")
    public Result<String> errorTest() {
        return Result.error("这是一个错误响应");
    }
}
