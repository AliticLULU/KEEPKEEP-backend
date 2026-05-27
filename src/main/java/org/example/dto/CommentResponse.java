package org.example.dto;

import org.example.entity.Comment;
import org.example.entity.User;

public class CommentResponse {
    private Comment comment;
    private User user;
    private User replyToUser;

    public CommentResponse(Comment comment, User user, User replyToUser) {
        this.comment = comment;
        this.user = user;
        this.replyToUser = replyToUser;
    }

    public Comment getComment() {
        return comment;
    }

    public void setComment(Comment comment) {
        this.comment = comment;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public User getReplyToUser() {
        return replyToUser;
    }

    public void setReplyToUser(User replyToUser) {
        this.replyToUser = replyToUser;
    }
}
