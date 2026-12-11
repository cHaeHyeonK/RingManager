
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
import com.example.ringmanager.title.TitleActivity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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

    private final Set<String> newsUrls =
            new HashSet<>();

    // ========================================
    // 2. Activity 실행
    // ========================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_news);

        // XML 연결
        initViews();

        // RecyclerView 설정
        setupRecyclerView();

        // 버튼 클릭 이벤트
        setupListeners();

        // 하단 메뉴 설정
        setupNavigation();

        // 기본 WWE 선택
        selectBrand("WWE");

        // WWE 뉴스 불러오기
        loadNews("WWE");
    }

    // ========================================
    // 3. XML ID 연결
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

        // 뉴스 클릭 이벤트
        adapter = new NewsAdapter(
                this::openNewsDetail
        );

        recyclerView.setAdapter(adapter);
    }

    // ========================================
    // 5. 뉴스 상세 화면 이동
    // ========================================

    private void openNewsDetail(NewsArticle item) {

        if (item == null) {
            return;
        }

        Intent intent = new Intent(
                NewsActivity.this,
                NewsDetailActivity.class
        );

        // 뉴스 제목
        intent.putExtra(
                "title",
                item.getTitle()
        );

        // 작성자
        intent.putExtra(
                "author",
                item.getAuthor()
        );

        // 뉴스 출처
        intent.putExtra(
                "source",
                item.getSource()
        );

        // 뉴스 내용
        intent.putExtra(
                "content",
                item.getDescription()
        );

        // 원본 뉴스 주소
        intent.putExtra(
                "url",
                item.getUrl()
        );

        // 뉴스 이미지
        intent.putExtra(
                "imageUrl",
                item.getImageUrl()
        );

        // 뉴스 작성 날짜
        intent.putExtra(
                "publishedAt",
                item.getPublishedAt()
        );

        // WWE / AEW 태그
        intent.putExtra(
                "tags",
                item.getTags()
        );

        // API에서 제공한 기사 요약
        intent.putExtra(
                "fullContent",
                item.getDescription()
        );

        // 일반 뉴스 여부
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
        btnSearch.setOnClickListener(
                v -> searchNews()
        );

        // 키보드 검색 버튼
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
    // 7. 뉴스 검색 기능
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
    // 8. WWE / AEW 선택 및 색상 변경
    // ========================================

    private void selectBrand(String brand) {

        selectedBrand = brand;

        int selectedColor =
                Color.parseColor("#B71C1C");

        int normalColor =
                Color.parseColor("#252525");

        // WWE 버튼 색상
        btnWWE.setBackgroundTintList(
                ColorStateList.valueOf(
                        "WWE".equals(brand)
                                ? selectedColor
                                : normalColor
                )
        );

        // AEW 버튼 색상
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
    // 9. SerpAPI 실제 뉴스 불러오기
    // ========================================

    private void loadNews(String keyword) {

        // 기존 API 요청 취소
        cancelRequest();

        // API Key 확인
        String apiKey =
                BuildConfig.SERPAPI_KEY;

        if (apiKey.trim().isEmpty()) {

            showMessage(
                    "SERPAPI_KEY가 설정되지 않았습니다."
            );

            return;
        }

        // 로딩 시작
        showLoading(true);

        // 기존 화면 초기화
        tvEmpty.setVisibility(View.GONE);

        recyclerView.setVisibility(View.GONE);

        newsList.clear();

        newsUrls.clear();

        adapter.setItems(newsList);

        // Retrofit 연결
        NewsApiService service =
                RetrofitClient.getService();

        // SerpAPI 요청
        newsCall = service.searchNews(

                "google_news",

                keyword,

                "us",

                "en",

                apiKey
        );

        // 비동기 API 요청
        newsCall.enqueue(
                new Callback<NewsResponse>() {

                    // ============================
                    // API 요청 성공
                    // ============================

                    @Override
                    public void onResponse(
                            @NonNull Call<NewsResponse> call,
                            @NonNull Response<NewsResponse> response) {

                        // 취소되거나 종료된 요청 확인
                        if (call.isCanceled()
                                || call != newsCall
                                || isFinishing()
                                || isDestroyed()) {

                            return;
                        }

                        showLoading(false);

                        // HTTP 응답 오류 확인
                        if (!response.isSuccessful()) {

                            showMessage(
                                    "API 오류 : "
                                            + response.code()
                            );

                            return;
                        }

                        NewsResponse result =
                                response.body();

                        // 응답 데이터 확인
                        if (result == null) {

                            showMessage(
                                    "뉴스 데이터를 불러오지 못했습니다."
                            );

                            return;
                        }

                        // SerpAPI 자체 오류 확인
                        if (result.error != null
                                && !result.error.trim().isEmpty()) {

                            showMessage(
                                    "SerpAPI 오류 : "
                                            + result.error
                            );

                            return;
                        }

                        // 뉴스 목록 가져오기
                        List<NewsArticle> list =
                                result.getNewsResults();

                        newsList.clear();

                        newsUrls.clear();

                        // 뉴스 목록 및 중첩 기사 처리
                        addNewsItems(list);

                        // Adapter에 데이터 전달
                        adapter.setItems(newsList);

                        // 검색 결과가 없는 경우
                        if (newsList.isEmpty()) {

                            showMessage(
                                    "'" + keyword
                                            + "' 검색 결과가 없습니다."
                            );

                        } else {

                            // 상태 메시지 숨기기
                            tvEmpty.setVisibility(
                                    View.GONE
                            );

                            // 뉴스 목록 표시
                            recyclerView.setVisibility(
                                    View.VISIBLE
                            );

                            // 목록 맨 위로 이동
                            recyclerView.scrollToPosition(0);
                        }
                    }

                    // ============================
                    // API 요청 실패
                    // ============================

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
    // 10. 뉴스 목록 데이터 처리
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

            String title = item.getTitle().trim();

            String url = item.getUrl().trim();

            // 제목과 URL이 있는 뉴스만 추가
            if (!title.isEmpty()
                    && !url.isEmpty()) {

                // 중복 뉴스 제거
                if (newsUrls.add(url)) {

                    item.tags = selectedBrand;

                    newsList.add(item);
                }
            }

            // Google News 중첩 뉴스 처리
            if (item.stories != null
                    && !item.stories.isEmpty()) {

                addNewsItems(item.stories);
            }
        }
    }

    // ========================================
    // 11. 로딩 화면 표시
    // ========================================

    private void showLoading(boolean loading) {

        progressBar.setVisibility(

                loading
                        ? View.VISIBLE
                        : View.GONE
        );
    }

    // ========================================
    // 12. 오류 및 상태 메시지 표시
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
    // 14. 하단 네비게이션 설정
    // ========================================

    private void setupNavigation() {

        // ------------------------------------
        // 선수 메뉴
        // ------------------------------------

        setClick(
                R.id.nav_player,
                () -> {
                    Intent intent = new Intent(
                            NewsActivity.this,
                            com.example.ringmanager.Player.PlayerActivity.class
                    );

                    intent.addFlags(
                            Intent.FLAG_ACTIVITY_CLEAR_TOP
                                    | Intent.FLAG_ACTIVITY_SINGLE_TOP
                    );

                    startActivity(intent);

                    finish();

                }
        );

        // ------------------------------------
        // 이벤트 메뉴
        // ------------------------------------

        setClick(
                R.id.nav_event,
                () -> {
                    Intent intent = new Intent(
                            NewsActivity.this,
                            com.example.ringmanager.Event.EventMainActivity.class
                    );

                    intent.addFlags(
                            Intent.FLAG_ACTIVITY_CLEAR_TOP
                                    | Intent.FLAG_ACTIVITY_SINGLE_TOP
                    );

                    startActivity(intent);

                    finish();
                }
        );

        // ------------------------------------
        // RM 홈 메뉴
        // ------------------------------------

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

        // ------------------------------------
        // 타이틀 메뉴
        // ------------------------------------

        setClick(R.id.nav_title, () -> {

            Intent intent = new Intent(
                    NewsActivity.this,
                    com.example.ringmanager.title.TitleActivity.class
            );

            startActivity(intent);

            finish();
        });

        // ------------------------------------
        // 뉴스 메뉴
        // ------------------------------------

        setClick(R.id.nav_news, () -> {

            etSearch.setText("");

            hideKeyboard();

            loadNews(selectedBrand);
        });

        // ------------------------------------
        // 프로필 메뉴
        // ------------------------------------

        setClick(
                R.id.btn_profile,
                () -> showToast("프로필 메뉴")
        );
    }

    // ========================================
    // 15. 안전한 버튼 클릭 연결
    // ========================================

    private void setClick(int id, Runnable action) {

        View view = findViewById(id);

        if (view != null) {

            view.setOnClickListener(
                    v -> action.run()
            );
        }
    }

    // ========================================
    // 16. Toast 메시지
    // ========================================

    private void showToast(String message) {

        Toast.makeText(

                NewsActivity.this,

                message,

                Toast.LENGTH_SHORT

        ).show();
    }

    // ========================================
    // 17. API 요청 취소
    // ========================================

    private void cancelRequest() {

        if (newsCall != null) {

            newsCall.cancel();

            newsCall = null;
        }
    }

    // ========================================
    // 18. Activity 종료
    // ========================================

    @Override
    protected void onDestroy() {

        cancelRequest();

        super.onDestroy();
    }
}
