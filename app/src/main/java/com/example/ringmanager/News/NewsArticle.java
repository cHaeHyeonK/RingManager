package com.example.ringmanager.News;

public class NewsArticle {
    public Source source;

    public String author;
    public String title;
    public String description;
    public String url;
    public String urlToImage;
    public String publishedAt;
    public String content;

    public String storyId;
    public String tags;

    public boolean isStory = false;

    public static class Source {
        public String id;
        public String name;
    }

    public NewsArticle() {
    }

    public NewsArticle(
            String storyId,
            String title,
            String author,
            String description,
            String tags) {

        this.storyId = storyId;
        this.title = title;
        this.author = author;
        this.description = description;
        this.tags = tags;
        this.content = description;
        this.isStory = true;
    }

    public String getTitle() {
        return title == null ? "제목 없음" : title;
    }

    public String getAuthor() {
        return author == null ? "작성자 없음" : author;
    }

    public String getDescription() {
        return description == null ? "" : description;
    }

    public String getSource() {
        return source == null || source.name == null
                ? "" : source.name;
    }

    public String getTags() {

        if (isStory) {
            return tags == null ? "스토리라인" : tags;
        }

        String text = (getTitle() + " " + getDescription())
                .toUpperCase(java.util.Locale.ROOT);

        if (text.contains("WWE") && text.contains("AEW"))
            return "WWE,AEW,뉴스";

        if (text.contains("WWE"))
            return "WWE,뉴스";

        if (text.contains("AEW"))
            return "AEW,뉴스";

        return "프로레슬링,뉴스";
    }
}
