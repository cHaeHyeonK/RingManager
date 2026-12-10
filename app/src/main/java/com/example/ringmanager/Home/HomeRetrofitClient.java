package com.example.ringmanager.Home;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class HomeRetrofitClient {
    private static final String BASE_URL = "https://serpapi.com/";
    private static Retrofit retrofit;

    public static HomeNewsApi getService() {
        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit.create(HomeNewsApi.class);
    }
}
