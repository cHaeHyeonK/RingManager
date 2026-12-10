
package com.example.ringmanager.News;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface NewsApiService {

    @GET("search.json")
    Call<NewsResponse> searchNews(

            @Query("engine") String engine,

            @Query("q") String keyword,

            @Query("gl") String country,

            @Query("hl") String language,

            @Query("api_key") String apiKey
    );
}
