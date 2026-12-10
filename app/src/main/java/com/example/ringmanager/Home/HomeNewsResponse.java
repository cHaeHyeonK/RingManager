package com.example.ringmanager.Home;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class HomeNewsResponse {
    @SerializedName("news_results")
    public List<NewsItem> newsResults;

    public String error;

    public static class NewsItem {
        public String title;
        public String link;
        public String thumbnail;
        public String date;
        @SerializedName("iso_date")
        public String isoDate;
        public Source source;

        public NewsItem highlight;
        public List<NewsItem> stories;

        public NewsItem main() {
            if (title == null && highlight != null) return highlight;
            return this;
        }
    }

    public static class Source {
        public String name;
        public String icon;
    }
}
