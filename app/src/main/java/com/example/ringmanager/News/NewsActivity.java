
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
import com.example.ringmanager.MainActivity;
import com.example.ringmanager.R;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NewsActivity extends AppCompatActivity {

    // ========================================
    // 1. 변수 선언
    // ========================================

    private EditText etSearch;

    private View btnSearch;

    private TextView btnWWE;
    private TextView btnAEW;

    private ProgressBar progressBar;

    private TextView tvEmpty;

    private RecyclerView recyclerView;

    private NewsAdapter adapter;

    private Call<NewsResponse> newsCall;

    private String selectedBrand = "WWE";

    private final List<NewsArticle> newsList =
            new ArrayList<>();

    // ========================================
    // 2. 화면 실행
    // ========================================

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

    // ========================================
    // 3. XML 연결
    // ========================================

    private void initViews() {

        etSearch = findViewById(
                R.id.etSearch
        );

        btnSearch = findViewById(
                R.id.btnSearch
        );

        btnWWE = findViewById(
                R.id.btnWWE
        );

        btnAEW = findViewById(
                R.id.btnAEW
        );

        progressBar = findViewById(
                R.id.progressBar
        );

        tvEmpty = findViewById(
                R.id.tvEmpty
        );

        recyclerView = findViewById(
                R.id.recyclerNews
        );
    }

    // ========================================
    // 4. RecyclerView 설정
    // ========================================

    private void setupRecyclerView() {

        recyclerView.setLayoutManager(
                new LinearLayoutManager(this)
        );

        recyclerView.setHasFixedSize(false);

        adapter = new NewsAdapter(item -> {

            openNewsDetail(item);
        });

        recyclerView.setAdapter(adapter);
    }

    // ========================================
    // 5. 뉴스 상세 화면 이동
    // ========================================

    private void openNewsDetail(NewsArticle item) {

        Intent intent = new Intent(
                NewsActivity.this,
                NewsDetailActivity.class
        );

        intent.putExtra(
                "title",
                item.getTitle()
        );

        intent.putExtra(
                "author",
                item.getAuthor()
        );

        intent.putExtra(
                "source",
                item.getSource()
        );

        intent.putExtra(
                "content",
                item.getDescription()
        );

        intent.putExtra(
                "url",
                item.getUrl()
        );

        intent.putExtra(
                "imageUrl",
                item.getImageUrl()
        );

        intent.putExtra(
                "publishedAt",
                item.getPublishedAt()
        );

        intent.putExtra(
                "tags",
                item.getTags()
        );

        intent.putExtra(
                "fullContent",
                item.getDescription()
        );

        intent.putExtra(
                "isStory",
                false
        );

        startActivity(intent);
    }

    // ========================================
    // 6. 버튼 클릭 이벤트
    // ========================================

    private void setupListeners() {

        // 검색 버튼
        btnSearch.setOnClickListener(v -> {

            searchNews();
        });

        // 키보드 검색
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

        // WWE 버튼
        btnWWE.setOnClickListener(v -> {

            selectBrand("WWE");

            etSearch.setText("");

            hideKeyboard();

            loadNews("WWE");
        });

        // AEW 버튼
        btnAEW.setOnClickListener(v -> {

            selectBrand("AEW");

            etSearch.setText("");

            hideKeyboard();

            loadNews("AEW");
        });
    }

    // ========================================
    // 7. 뉴스 검색
    // ========================================

    private void searchNews() {

        String keyword =
                etSearch.getText()
                        .toString()
                        .trim();

        hideKeyboard();

        if (keyword.isEmpty()) {

            loadNews(selectedBrand);

        } else {

            loadNews(
                    selectedBrand + " " + keyword
            );
        }
    }

    // ========================================
    // 8. WWE / AEW 버튼 색상
    // ========================================

    private void selectBrand(String brand) {

        selectedBrand = brand;

        int selectedColor =
                Color.parseColor("#B71C1C");

        int normalColor =
                Color.parseColor("#252525");

        btnWWE.setBackgroundTintList(
                ColorStateList.valueOf(
                        "WWE".equals(brand)
                                ? selectedColor
                                : normalColor
                )
        );

        btnAEW.setBackgroundTintList(
                ColorStateList.valueOf(
                        "AEW".equals(brand)
                                ? selectedColor
                                : normalColor
                )
        );

        btnWWE.setTextColor(Color.WHITE);

        btnAEW.setTextColor(Color.WHITE);
    }

    // ========================================
    // 9. SerpAPI 뉴스 요청
    // ========================================

    private void loadNews(String keyword) {

        // 기존 요청 취소
        cancelRequest();

        // API Key 확인
        String apiKey = BuildConfig.SERPAPI_KEY;

        if (apiKey == null
                || apiKey.trim().isEmpty()) {

            showMessage(
                    "SERPAPI_KEY가 설정되지 않았습니다."
            );

            return;
        }

        // 로딩 시작
        showLoading(true);

        tvEmpty.setVisibility(View.GONE);

        recyclerView.setVisibility(View.GONE);

        newsList.clear();

        adapter.setItems(newsList);

        // Retrofit API 요청
        newsCall = RetrofitClient.getService()

                .searchNews(

                        "google_news",

                        keyword,

                        "us",

                        "en",

                        apiKey
                );

        newsCall.enqueue(
                new Callback<NewsResponse>() {

                    // ========================
                    // API 요청 성공
                    // ========================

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

                        showLoading(false);

                        // HTTP 오류
                        if (!response.isSuccessful()) {

                            showMessage(
                                    "API 오류 : "
                                            + response.code()
                            );

                            return;
                        }

                        NewsResponse result =
                                response.body();

                        if (result == null) {

                            showMessage(
                                    "뉴스 데이터를 불러오지 못했습니다."
                            );

                            return;
                        }

                        // SerpAPI 자체 오류
                        if (result.error != null
                                && !result.error.isEmpty()) {

                            showMessage(
                                    "SerpAPI 오류: "
                                            + result.error
                            );

                            return;
                        }

                        // 뉴스 목록
                        List<NewsArticle> list =
                                result.getNewsResults();

                        newsList.clear();

                        // 뉴스 및 중첩 뉴스 처리
                        addNewsItems(list);

                        adapter.setItems(newsList);

                        // 검색 결과 확인
                        if (newsList.isEmpty()) {

                            showMessage(
                                    keyword
                                            + " 검색 결과가 없습니다."
                            );

                        } else {

                            tvEmpty.setVisibility(
                                    View.GONE
                            );

                            recyclerView.setVisibility(
                                    View.VISIBLE
                            );

                            recyclerView.scrollToPosition(0);
                        }
                    }

                    // ========================
                    // API 요청 실패
                    // ========================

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

                        showLoading(false);

                        showMessage(
                                "뉴스 연결에 실패했습니다.\n"
                                        + t.getMessage()
                        );
                    }
                }
        );
    }

    // ========================================
    // 10. 뉴스 목록 처리
    // ========================================

    private void addNewsItems(
            List<NewsArticle> list) {

        if (list == null) {

            return;
        }

        for (NewsArticle item : list) {

            if (item == null) {

                continue;
            }

            // 실제 기사 추가
            if (!item.getTitle().trim().isEmpty()
                    && !item.getUrl().trim().isEmpty()) {

                item.tags = selectedBrand;

                newsList.add(item);
            }

            // 중첩 기사 추가
            if (item.stories != null
                    && !item.stories.isEmpty()) {

                addNewsItems(item.stories);
            }
        }
    }

    // ========================================
    // 11. 로딩 표시
    // ========================================

    private void showLoading(boolean loading) {

        progressBar.setVisibility(
                loading
                        ? View.VISIBLE
                        : View.GONE
        );
    }

    // ========================================
    // 12. 오류 메시지
    // ========================================

    private void showMessage(String message) {

        showLoading(false);

        recyclerView.setVisibility(View.GONE);

        tvEmpty.setText(message);

        tvEmpty.setVisibility(View.VISIBLE);
    }

    // ========================================
    // 13. 키보드 숨기기
    // ========================================

    private void hideKeyboard() {

        InputMethodManager manager =
                (InputMethodManager)
                        getSystemService(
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

    // ========================================
    // 14. 하단 네비게이션
    // ========================================

    private void setupNavigation() {

        setClick(
                R.id.nav_player,
                () -> showToast("선수 메뉴")
        );

        setClick(
                R.id.nav_event,
                () -> showToast("이벤트 메뉴")
        );

        setClick(
                R.id.nav_home,
                () -> {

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
                }
        );

        setClick(
                R.id.nav_title,
                () -> showToast("타이틀 메뉴")
        );

        setClick(
                R.id.nav_news,
                () -> {

                    etSearch.setText("");

                    loadNews(selectedBrand);
                }
        );

        setClick(
                R.id.btn_profile,
                () -> showToast("프로필 메뉴")
        );
    }

    // 안전한 클릭 이벤트 연결
    private void setClick(int id, Runnable action) {

        View view = findViewById(id);

        if (view != null) {

            view.setOnClickListener(v -> {

                action.run();
            });
        }
    }

    // ========================================
    // 15. Toast 메시지
    // ========================================

    private void showToast(String message) {

        Toast.makeText(
                this,
                message,
                Toast.LENGTH_SHORT
        ).show();
    }

    // ========================================
    // 16. API 요청 취소
    // ========================================

    private void cancelRequest() {

        if (newsCall != null) {

            newsCall.cancel();

            newsCall = null;
        }
    }

    // ========================================
    // 17. 화면 종료
    // ========================================

    @Override
    protected void onDestroy() {

        cancelRequest();

        super.onDestroy();
    }
}
