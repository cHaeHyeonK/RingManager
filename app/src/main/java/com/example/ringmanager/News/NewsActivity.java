package com.example.ringmanager.News;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.ringmanager.R;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NewsActivity extends AppCompatActivity {

    private TextView tabNews;
    private TextView tabStory;
    private TextView txtStatus;

    private EditText editSearch;
    private ProgressBar progressBar;


    // 뉴스 어댑터
    private NewsAdapter adapter;

    // API 요청
    private Call<NewsResponse> newsCall;

    private boolean isLoading = false;

    // 뉴스 및 스토리라인 데이터
    private final List<NewsArticle> articles =
            new ArrayList<>();


    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_news);

        //XML 연결
        tabNews  = findViewById(R.id.tab_news);
        tabStory = findViewById(R.id.tab_story);
        txtStatus = findViewById(R.id.txt_status);

        editSearch = findViewById(R.id.ed);

        progressBar = findViewById(R.id.news_loading);


    }

}
