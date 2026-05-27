package org.example.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.common.Result;
import org.example.entity.Post;
import org.example.entity.User;
import org.example.service.PostService;
import org.example.service.UserService;
import org.example.service.LikeRecordService;
import org.example.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.example.dto.PostRequest;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Map;
import java.util.HashMap;
import org.example.entity.LikeRecord;

@RestController
@RequestMapping("/api/post")
public class PostController {

    @Autowired
    private PostService postService;

    @Autowired
    private UserService userService;

    /**
     * 发布帖子
     * POST /api/post
     * 请求体: { content, images, location }
     */
    @PostMapping
    public Result<Post> createPost(@RequestBody PostRequest request,
                                   @RequestHeader("Authorization") String token) {
        System.out.println(request.toString());
        // 验证token并获取用户ID
        if (token == null || !token.startsWith("Bearer ")) {
            return Result.error(401, "未登录或token无效");
        }
        token = token.replace("Bearer ", "");
        if (!JwtUtil.validateToken(token)) {
            return Result.error(401, "token已过期");
        }
        Long userId = JwtUtil.extractUserId(token);

        // 验证必填字段
        if (request.getContent() == null || request.getContent().trim().isEmpty()) {
            return Result.error("帖子内容不能为空");
        }
        if (request.getContent().length() > 2000) {
            return Result.error("帖子内容不能超过2000字符");
        }

        // 验证图片数量
        if (request.getImages() != null && !request.getImages().isEmpty()) {
            String[] imageUrls = request.getImages().split(",");
            if (imageUrls.length > 9) {
                return Result.error("图片最多9张");
            }
        }

        // 创建帖子
        Post post = new Post();
        post.setUserId(userId);
        post.setContent(request.getContent());
        post.setImages(request.getImages());
        post.setLocation(request.getLocation());
        post.setStatus(1);

        postService.save(post);

        // 返回完整的帖子信息（包含作者信息）
        post.setUser(userService.getById(userId));
        return Result.success(post);
    }

    /**
     * 获取帖子列表（分页）
     * GET /api/post?page=1&size=10
     */
    @GetMapping
    public Result<IPage<Post>> getPostList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<Post> pageParam = new Page<>(page, size);
        IPage<Post> postPage = postService.page(pageParam,
            new QueryWrapper<Post>().eq("status", 1).orderByDesc("created_at"));

        // 填充作者信息
        List<Post> records = postPage.getRecords();
        if (records != null && !records.isEmpty()) {
            List<Long> userIds = records.stream()
                .map(Post::getUserId)
                .collect(Collectors.toList());
            List<User> users = userService.listByIds(userIds);

            for (Post post : records) {
                User author = users.stream()
                    .filter(u -> u.getId().equals(post.getUserId()))
                    .findFirst().orElse(null);
                post.setUser(author);
            }
        }

        return Result.success(postPage);
    }

    /**
     * 获取单条帖子
     * GET /api/post/{id}
     */
    @GetMapping("/{id}")
    public Result<Post> getPost(@PathVariable Long id) {
        Post post = postService.getById(id);
        if (post == null) {
            return Result.error("帖子不存在");
        }
        if (post.getStatus() == 0) {
            return Result.error("帖子已被删除");
        }

        // 填充作者信息
        User author = userService.getById(post.getUserId());
        post.setUser(author);

        return Result.success(post);
    }

    /**
     * 删除帖子（逻辑删除）
     * DELETE /api/post/{id}
     */
    @DeleteMapping("/{id}")
    public Result<String> deletePost(@PathVariable Long id,
                                     @RequestHeader("Authorization") String token) {
        // 验证token并获取用户ID
        if (token == null || !token.startsWith("Bearer ")) {
            return Result.error(401, "未登录或token无效");
        }
        token = token.replace("Bearer ", "");
        if (!JwtUtil.validateToken(token)) {
            return Result.error(401, "token已过期");
        }
        Long userId = JwtUtil.extractUserId(token);

        Post post = postService.getById(id);
        if (post == null) {
            return Result.error("帖子不存在");
        }

        // 只能删除自己的帖子
        if (!post.getUserId().equals(userId)) {
            return Result.error("无权删除他人的帖子");
        }

        // 逻辑删除
        post.setStatus(0);
        postService.updateById(post);

        return Result.success("删除成功");
    }

    @Autowired
    private LikeRecordService likeRecordService;

    /**
     * 点赞/取消点赞帖子
     * POST /api/post/{id}/like
     */
    @PostMapping("/{id}/like")
    public Result<Map<String, Object>> likePost(
            @PathVariable Long id,
            @RequestHeader("Authorization") String token) {
        // 验证token并获取用户ID
        if (token == null || !token.startsWith("Bearer ")) {
            return Result.error(401, "未登录或token无效");
        }
        token = token.replace("Bearer ", "");
        if (!JwtUtil.validateToken(token)) {
            return Result.error(401, "token已过期");
        }
        Long userId = JwtUtil.extractUserId(token);

        Post post = postService.getById(id);
        if (post == null) {
            return Result.error("帖子不存在");
        }
        if (post.getStatus() == 0) {
            return Result.error("帖子已被删除");
        }

        // 检查是否已点赞
        boolean liked = likeRecordService.existsByUserIdAndTargetTypeAndTargetId(userId, 1, id);

        Map<String, Object> result = new HashMap<>();
        
        if (liked) {
            // 已点赞，取消点赞
            likeRecordService.removeByUserIdAndTargetTypeAndTargetId(userId, 1, id);
            post.setLikeCount(post.getLikeCount() - 1);
            postService.updateById(post);
            result.put("liked", false);
            result.put("message", "取消点赞成功");
        } else {
            // 未点赞，进行点赞
            LikeRecord likeRecord = new LikeRecord();
            likeRecord.setUserId(userId);
            likeRecord.setTargetType(1);  // 1=帖子
            likeRecord.setTargetId(id);
            likeRecordService.save(likeRecord);
            post.setLikeCount(post.getLikeCount() + 1);
            postService.updateById(post);
            result.put("liked", true);
            result.put("message", "点赞成功");
        }

        result.put("likeCount", post.getLikeCount());
        return Result.success(result);
    }

    /**
     * 获取我的帖子列表（分页）
     * GET /api/post/my?page=1&size=10
     */
    @GetMapping("/my")
    public Result<IPage<Post>> getMyPosts(
            @RequestHeader("Authorization") String token,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        // 验证token并获取用户ID
        if (token == null || !token.startsWith("Bearer ")) {
            return Result.error(401, "未登录或token无效");
        }
        token = token.replace("Bearer ", "");
        if (!JwtUtil.validateToken(token)) {
            return Result.error(401, "token已过期");
        }
        Long userId = JwtUtil.extractUserId(token);

        Page<Post> pageParam = new Page<>(page, size);
        IPage<Post> postPage = postService.page(pageParam,
            new QueryWrapper<Post>()
                .eq("user_id", userId)
                .eq("status", 1)
                .orderByDesc("created_at")
        );

        return Result.success(postPage);
    }
}
