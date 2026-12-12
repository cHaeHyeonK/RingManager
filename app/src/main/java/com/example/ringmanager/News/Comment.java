package com.example.ringmanager.News;

public class Comment {

    public String uid;
    public String nickname;
    public String content;
    public long createdAt;

    public Comment() {
    }

    public Comment(
            String uid,
            String nickname,
            String content,
            long createdAt) {

        this.uid = uid;
        this.nickname = nickname;
        this.content = content;
        this.createdAt = createdAt;
    }

    public String getUid() {
        return uid;
    }

    public String getNickname() {
        return nickname;
    }

    public String getContent() {
        return content;
    }

    public long getCreatedAt() {
        return createdAt;
    }
}