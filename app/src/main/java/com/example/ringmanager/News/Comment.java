package com.example.ringmanager.News;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.ServerTimestamp;

public class Comment {
    // 댓글 문서 ID
    private String id;

    // 사용자 고유 ID
    private String userId;

    // 댓글 작성자
    private String author;

    // 댓글 내용
    private String content;

    // 댓글 작성 시간
    @ServerTimestamp
    private Timestamp createdAt;

    // Firebase Firestore 기본 생성자
    public Comment() {
    }

    // 댓글 등록용 생성자
    public Comment(String userId,
                   String author,
                   String content) {

        this.userId = userId;
        this.author = author;
        this.content = content;
    }

    // ========================================
    // 댓글 ID
    // ========================================

    @Exclude
    public String getId() {
        return id;
    }

    @Exclude
    public void setId(String id) {
        this.id = id;
    }

    // ========================================
    // 사용자 ID
    // ========================================

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    // ========================================
    // 댓글 작성자
    // ========================================

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    // ========================================
    // 댓글 내용
    // ========================================

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    // ========================================
    // 댓글 작성 시간
    // ========================================

    @ServerTimestamp
    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
