
package com.example.ringmanager.News;

import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;

public class NewsResponse {

    @SerializedName("news_results")
    private List<NewsArticle> newsResults;

    public String error;

    public List<NewsArticle> getNewsResults() {

        if (newsResults == null) {

            return new ArrayList<>();
        }

        return newsResults;
    }
}
