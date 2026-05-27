package org.example.dto;

import org.example.entity.User;

public class UserProfileResponse {
    
    private User user;
    private Integer postCount;
    private Integer likeCount;

    public UserProfileResponse(User user, Integer postCount, Integer likeCount) {
        this.user = user;
        this.postCount = postCount;
        this.likeCount = likeCount;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Integer getPostCount() {
        return postCount;
    }

    public void setPostCount(Integer postCount) {
        this.postCount = postCount;
    }

    public Integer getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(Integer likeCount) {
        this.likeCount = likeCount;
    }
}
