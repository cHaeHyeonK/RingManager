package com.example.ringmanager.News;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class NewsArticle {
    public String title;

    @SerializedName("link")
    public String url;

    @SerializedName("thumbnail")
    public String urlToImage;

    @SerializedName("date")
    public String publishedAt;

    @SerializedName("snippet")
    public String description;

    public String author;
    public String content;
    public String tags;
    public String storyId;

    public boolean isStory;

    public Source source;

    // 중첩된 뉴스 목록
    public List<NewsArticle> stories;

    // 뉴스 출처
    public static class Source {

        public String name;
    }

    // 기본 생성자
    public NewsArticle() {
    }

    public String getTitle() {

        return title == null ? "" : title;
    }

    public String getSource() {

        if (source != null && source.name != null) {

            return source.name;
        }

        return "Google News";
    }

    public String getAuthor() {

        return author == null
                ? getSource()
                : author;
    }

    public String getDescription() {

        if (description == null
                || description.trim().isEmpty()) {

            return "자세한 내용은 원문에서 확인하세요.";
        }

        return description;
    }

    public String getTags() {

        return tags == null ? "NEWS" : tags;
    }

    public String getUrl() {

        return url == null ? "" : url;
    }

    public String getImageUrl() {

        return urlToImage == null ? "" : urlToImage;
    }

    public String getPublishedAt() {

        return publishedAt == null ? "" : publishedAt;
    }
}
