package org.example.dto;

import java.util.Date;

public class UserProfileRequest {
    private String nickname;
    private String phone;
    private String avatar;
    private String bio;
    private Integer gender;
    private String birthday;
    private String fitnessGoal;
    private Integer fitnessLevel;
    private Integer height;
    private Integer weight;
    private String location;

    @Override
    public String toString() {
        return "UserProfileRequest{" +
                "nickname='" + nickname + '\'' +
                ", phone='" + phone + '\'' +
                ", avatar='" + avatar + '\'' +
                ", bio='" + bio + '\'' +
                ", gender=" + gender +
                ", birthday='" + birthday + '\'' +
                ", fitnessGoal='" + fitnessGoal + '\'' +
                ", fitnessLevel=" + fitnessLevel +
                ", height=" + height +
                ", weight=" + weight +
                ", location='" + location + '\'' +
                '}';
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public Integer getGender() {
        return gender;
    }

    public void setGender(Integer gender) {
        this.gender = gender;
    }

    public String getBirthday() {
        return birthday;
    }

    public void setBirthday(String birthday) {
        this.birthday = birthday;
    }

    public String getFitnessGoal() {
        return fitnessGoal;
    }

    public void setFitnessGoal(String fitnessGoal) {
        this.fitnessGoal = fitnessGoal;
    }

    public Integer getFitnessLevel() {
        return fitnessLevel;
    }

    public void setFitnessLevel(Integer fitnessLevel) {
        this.fitnessLevel = fitnessLevel;
    }

    public Integer getHeight() {
        return height;
    }

    public void setHeight(Integer height) {
        this.height = height;
    }

    public Integer getWeight() {
        return weight;
    }

    public void setWeight(Integer weight) {
        this.weight = weight;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }
}
