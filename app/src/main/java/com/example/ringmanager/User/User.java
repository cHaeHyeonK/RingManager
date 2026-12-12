package com.example.ringmanager.User;

public class User {
    public String nickname;
    public String email;
    public long createdAt;
    public String role;

    // Firebase 기본 생성자
    public User(){
    }
    public  User(String nickname, String email, long createdAt, String role){
        this.nickname=nickname;
        this.email=email;
        this.createdAt=createdAt;
        this.role=role;
    }
    public String getNickname() {
        return nickname;
    }

    public String getEmail() {
        return email;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public String getRole() {
        return role;
    }
}
