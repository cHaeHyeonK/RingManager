
package com.example.ringmanager.News;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ringmanager.BuildConfig;
import com.example.ringmanager.Event.EventMainActivity;
import com.example.ringmanager.MainActivity;
import com.example.ringmanager.Player.PlayerActivity;
import com.example.ringmanager.R;
import com.example.ringmanager.title.TitleActivity;
import com.example.ringmanager.util.ProfileNavigator;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NewsActivity extends AppCompatActivity {

    private EditText etSearch;
    private View btnSearch;

    private TextView btnWWE;
    private TextView btnAEW;
    private TextView tvEmpty;

    private ProgressBar progressBar;
    private RecyclerView recyclerView;

    private NewsAdapter adapter;

    private Call<NewsResponse> newsCall;

    private String selectedBrand = "WWE";

    private final List<NewsArticle> newsList =
            new ArrayList<>();

    private final Set<String> newsUrls =
            new HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_news);
        initViews();
        setupRecyclerView();
        setupListeners();
        setupNavigation();
        selectBrand("WWE");
        loadNews("WWE");
    }

    // 1. XML 연결
    private void initViews() {

        etSearch = findViewById(R.id.etSearch);

        btnSearch = findViewById(R.id.btnSearch);

        btnWWE = findViewById(R.id.btnWWE);

        btnAEW = findViewById(R.id.btnAEW);

        progressBar = findViewById(R.id.progressBar);

        tvEmpty = findViewById(R.id.tvEmpty);

        recyclerView = findViewById(R.id.recyclerNews);
    }

    // 2. RecyclerView 설정
    private void setupRecyclerView() {

        recyclerView.setLayoutManager(
                new LinearLayoutManager(this)
        );

        adapter = new NewsAdapter(item -> {openNewsDetail(item);});

        recyclerView.setAdapter(adapter);
    }

    // 3. 뉴스 상세 화면 이동
    private void openNewsDetail(NewsArticle item) {

        if (item == null) {
            return;
        }

        Intent intent = new Intent(
                NewsActivity.this,
                NewsDetailActivity.class
        );

        intent.putExtra("title", item.getTitle());
        intent.putExtra("author", item.getAuthor());
        intent.putExtra("source", item.getSource());
        intent.putExtra("content", item.getDescription());
        intent.putExtra("url", item.getUrl());
        intent.putExtra("imageUrl", item.getImageUrl());
        intent.putExtra("publishedAt", item.getPublishedAt());
        intent.putExtra("tags", item.getTags());

        startActivity(intent);
    }

    // 4. 버튼 이벤트
    private void setupListeners() {

        btnSearch.setOnClickListener(
                v -> searchNews()
        );

        etSearch.setOnEditorActionListener(
                (v, actionId, event) -> {

                    if (actionId ==
                            EditorInfo.IME_ACTION_SEARCH) {

                        searchNews();

                        return true;
                    }

                    return false;
                }
        );

        btnWWE.setOnClickListener(v -> {

            selectBrand("WWE");

            etSearch.setText("");

            hideKeyboard();

            loadNews("WWE");
        });

        btnAEW.setOnClickListener(v -> {

            selectBrand("AEW");

            etSearch.setText("");

            hideKeyboard();

            loadNews("AEW");
        });
    }

    // 5. 뉴스 검색
    private void searchNews() {

        String keyword = etSearch
                .getText()
                .toString()
                .trim();

        hideKeyboard();

        if (keyword.isEmpty()) {

            loadNews(selectedBrand);

        } else {

            loadNews(selectedBrand + " " + keyword);
        }
    }

    // 6. WWE / AEW 선택
    private void selectBrand(String brand) {

        selectedBrand = brand;

        int red = Color.parseColor("#B71C1C");

        int black = Color.parseColor("#252525");

        btnWWE.setBackgroundTintList(
                ColorStateList.valueOf(
                        "WWE".equals(brand) ? red : black
                )
        );

        btnAEW.setBackgroundTintList(
                ColorStateList.valueOf(
                        "AEW".equals(brand) ? red : black
                )
        );

        btnWWE.setTextColor(Color.WHITE);

        btnAEW.setTextColor(Color.WHITE);
    }

    // 7. 실제 뉴스 API 요청
    private void loadNews(String keyword) {

        cancelRequest();

        String apiKey = BuildConfig.SERPAPI_KEY;

        if (apiKey.trim().isEmpty()) {

            showMessage("SERPAPI_KEY가 설정되지 않았습니다.");

            return;
        }

        progressBar.setVisibility(View.VISIBLE);

        tvEmpty.setVisibility(View.GONE);

        recyclerView.setVisibility(View.GONE);

        newsList.clear();

        newsUrls.clear();

        adapter.setItems(newsList);

        newsCall = RetrofitClient.getService()
                .searchNews(
                        "google_news",
                        keyword,
                        "us",
                        "en",
                        apiKey
                );

        newsCall.enqueue(new Callback<NewsResponse>() {

            @Override
            public void onResponse(
                    @NonNull Call<NewsResponse> call,
                    @NonNull Response<NewsResponse> response) {

                if (call.isCanceled()
                        || call != newsCall
                        || isFinishing()
                        || isDestroyed()) {
                    return;
                }

                progressBar.setVisibility(View.GONE);

                if (!response.isSuccessful()) {

                    showMessage(
                            "API 오류 : " + response.code()
                    );

                    return;
                }

                NewsResponse result = response.body();

                if (result == null) {

                    showMessage("뉴스 데이터가 없습니다.");

                    return;
                }

                if (result.error != null
                        && !result.error.trim().isEmpty()) {

                    showMessage(result.error);

                    return;
                }

                newsList.clear();

                newsUrls.clear();

                addNewsItems(result.getNewsResults());

                adapter.setItems(newsList);

                if (newsList.isEmpty()) {

                    showMessage("검색 결과가 없습니다.");

                } else {

                    tvEmpty.setVisibility(View.GONE);

                    recyclerView.setVisibility(View.VISIBLE);

                    recyclerView.scrollToPosition(0);
                }
            }

            @Override
            public void onFailure(
                    @NonNull Call<NewsResponse> call,
                    @NonNull Throwable t) {

                if (call.isCanceled()
                        || call != newsCall
                        || isFinishing()
                        || isDestroyed()) {
                    return;
                }

                showMessage(
                        "뉴스 연결 실패\n" + t.getMessage()
                );
            }
        });
    }

    // 8. 뉴스 목록 처리
    private void addNewsItems(List<NewsArticle> list) {

        if (list == null) {
            return;
        }

        for (NewsArticle item : list) {

            if (item == null) {
                continue;
            }

            String title = item.getTitle().trim();

            String url = item.getUrl().trim();

            if (!title.isEmpty()
                    && !url.isEmpty()
                    && newsUrls.add(url)) {

                item.tags = selectedBrand;

                newsList.add(item);
            }

            if (item.stories != null) {

                addNewsItems(item.stories);
            }
        }
    }

    // 9. 상태 메시지
    private void showMessage(String message) {

        progressBar.setVisibility(View.GONE);

        recyclerView.setVisibility(View.GONE);

        tvEmpty.setText(message);

        tvEmpty.setVisibility(View.VISIBLE);
    }

    // 10. 키보드 숨기기
    private void hideKeyboard() {

        InputMethodManager manager =
                (InputMethodManager) getSystemService(
                        Context.INPUT_METHOD_SERVICE
                );

        if (manager != null) {

            manager.hideSoftInputFromWindow(
                    etSearch.getWindowToken(),
                    0
            );
        }

        etSearch.clearFocus();
    }



    // 11. 하단 네비게이션
    private void setupNavigation() {

        // 선수 메뉴
        setClick(R.id.nav_player, () -> {

            Intent intent = new Intent(
                    NewsActivity.this,
                    PlayerActivity.class
            );

            intent.addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
                            | Intent.FLAG_ACTIVITY_SINGLE_TOP
            );

            startActivity(intent);
            finish();
        });

        // 이벤트 메뉴
        setClick(R.id.nav_event, () -> {

            Intent intent = new Intent(
                    NewsActivity.this,
                    EventMainActivity.class
            );

            intent.addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
                            | Intent.FLAG_ACTIVITY_SINGLE_TOP
            );

            startActivity(intent);
            finish();
        });

        setClick(R.id.nav_home, () -> {

            Intent intent = new Intent(
                    NewsActivity.this,
                    MainActivity.class
            );

            intent.addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
                            | Intent.FLAG_ACTIVITY_SINGLE_TOP
            );

            startActivity(intent);

            finish();
        });

        setClick(R.id.nav_title, () -> {

            startActivity(new Intent(
                    NewsActivity.this,
                    TitleActivity.class
            ));

            finish();
        });

        setClick(R.id.nav_news, () -> {

            etSearch.setText("");

            hideKeyboard();

            loadNews(selectedBrand);
        });

        ProfileNavigator.bind(this);
    }

    private void setClick(int id, Runnable action) {

        View view = findViewById(id);

        if (view != null) {view.setOnClickListener(v -> action.run());
        }
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void cancelRequest() {

        if (newsCall != null) {
            newsCall.cancel();
            newsCall = null;
        }
    }

    @Override
    protected void onDestroy() {
        cancelRequest();
        super.onDestroy();
    }
}
