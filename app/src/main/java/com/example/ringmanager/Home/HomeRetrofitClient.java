package com.example.ringmanager.Home;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class HomeRetrofitClient {
    private static final String BASE_URL =
            "https://newsapi.org/";

    private static Retrofit retrofit;

    public static Retrofit getClient() {

        if (retrofit == null) {

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(
                            GsonConverterFactory.create()
                    )
                    .build();
        }

        return retrofit;
    }

    // 추가: API 인터페이스를 바로 꺼내 쓰는 메서드
    public static HomeNewsApi getApi() {
        return getClient().create(HomeNewsApi.class);
    }
}
