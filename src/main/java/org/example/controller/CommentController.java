package org.example.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.example.common.Result;
import org.example.dto.CommentRequest;
import org.example.dto.CommentResponse;
import org.example.entity.Comment;
import org.example.entity.Post;
import org.example.entity.User;
import org.example.service.CommentService;
import org.example.service.PostService;
import org.example.service.UserService;
import org.example.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/comment")
public class CommentController {

    @Autowired
    private CommentService commentService;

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

    @PostMapping
    public Result<Comment> addComment(@RequestHeader(value = "Authorization", required = false) String authorization,
                                       @RequestBody CommentRequest request) {
        Long userId = extractUserIdFromToken(authorization);
        if (userId == null) {
            return Result.error(401, "未登录或token无效");
        }

        if (request.getPostId() == null) {
            return Result.error("帖子ID不能为空");
        }

        if (request.getContent() == null || request.getContent().trim().isEmpty()) {
            return Result.error("评论内容不能为空");
        }

        if (request.getContent().length() > 500) {
            return Result.error("评论内容不能超过500字");
        }

        Comment comment = new Comment();
        comment.setPostId(request.getPostId());
        comment.setUserId(userId);
        comment.setParentId(request.getParentId() != null ? request.getParentId() : 0L);
        comment.setReplyToUserId(request.getReplyToUserId());
        comment.setContent(request.getContent().trim());
        comment.setLikeCount(0);
        comment.setStatus(1);

        commentService.save(comment);

        // 更新帖子的评论数
        Post post = postService.getById(request.getPostId());
        if (post != null) {
            post.setCommentCount(post.getCommentCount() + 1);
            postService.updateById(post);
        }

        return Result.success(comment);
    }

    @GetMapping("/{postId}")
    public Result<List<CommentResponse>> getCommentsByPostId(@PathVariable Long postId) {
        QueryWrapper<Comment> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("post_id", postId)
                    .eq("status", 1)
                    .orderByDesc("created_at");

        List<Comment> comments = commentService.list(queryWrapper);

        if (comments.isEmpty()) {
            return Result.success(new ArrayList<>());
        }

        List<Long> userIds = comments.stream()
                                     .map(Comment::getUserId)
                                     .distinct()
                                     .collect(Collectors.toList());

        List<Long> replyToUserIds = comments.stream()
                                           .map(Comment::getReplyToUserId)
                                           .filter(id -> id != null)
                                           .distinct()
                                           .collect(Collectors.toList());

        Map<Long, User> userMap = userService.listByIds(userIds).stream()
                                             .collect(Collectors.toMap(User::getId, user -> user));

        Map<Long, User> replyToUserMap = replyToUserIds.isEmpty() ? Map.of() :
                                         userService.listByIds(replyToUserIds).stream()
                                                    .collect(Collectors.toMap(User::getId, user -> user));

        List<CommentResponse> responses = comments.stream().map(comment -> {
            User user = userMap.get(comment.getUserId());
            User replyToUser = comment.getReplyToUserId() != null ? replyToUserMap.get(comment.getReplyToUserId()) : null;
            return new CommentResponse(comment, user, replyToUser);
        }).collect(Collectors.toList());

        return Result.success(responses);
    }

    @DeleteMapping("/{commentId}")
    public Result<Void> deleteComment(@RequestHeader(value = "Authorization", required = false) String authorization,
                                       @PathVariable Long commentId) {
        Long userId = extractUserIdFromToken(authorization);
        if (userId == null) {
            return Result.error(401, "未登录或token无效");
        }

        Comment comment = commentService.getById(commentId);
        if (comment == null) {
            return Result.error("评论不存在");
        }

        if (!comment.getUserId().equals(userId)) {
            return Result.error(403, "只能删除自己的评论");
        }

        comment.setStatus(0);
        commentService.updateById(comment);

        // 更新帖子的评论数
        Post post = postService.getById(comment.getPostId());
        if (post != null) {
            post.setCommentCount(Math.max(0, post.getCommentCount() - 1));
            postService.updateById(post);
        }

        return Result.success(null);
    }
}
