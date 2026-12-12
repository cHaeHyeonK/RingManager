package com.example.ringmanager.News;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class NewsArticle {
    public String title;
    public String link;
    public String snippet;
    public String date;
    public String thumbnail;

    @SerializedName("thumbnail_small")
    public String thumbnailSmall;

    public String tags;

    public Source source;

    public List<NewsArticle> stories;

    public static class Source {

        public String name;
        public List<String> authors;
    }

    public String getTitle() {
        return safe(title);
    }

    public String getUrl() {
        return safe(link);
    }

    public String getDescription() {
        return safe(snippet);
    }

    public String getPublishedAt() {
        return safe(date);
    }

    public String getImageUrl() {

        if (!safe(thumbnail).isEmpty()) {
            return thumbnail;
        }

        return safe(thumbnailSmall);
    }

    public String getSource() {

        if (source == null) {
            return "Google News";
        }

        return safe(source.name);
    }

    public String getAuthor() {

        if (source != null
                && source.authors != null
                && !source.authors.isEmpty()) {

            return android.text.TextUtils.join(
                    ", ", source.authors
            );
        }

        return "작성자 정보 없음";
    }

    public String getTags() {
        return safe(tags);
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
