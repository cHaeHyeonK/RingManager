package com.example.ringmanager.Home;

import com.example.ringmanager.News.NewsResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface HomeNewsApi {
    @GET("search")
    Call<NewsResponse> searchNews(
            @Query("engine") String engine,
            @Query("q") String query,
            @Query("gl") String country,
            @Query("hl") String language,
            @Query("api_key") String apiKey
    );
}
