package com.example.ringmanager.News;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import com.example.ringmanager.BuildConfig;
import androidx.appcompat.app.AppCompatActivity;

import com.example.ringmanager.MainActivity;
import com.example.ringmanager.R;
import com.google.gson.internal.GsonBuildConfig;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NewsActivity extends AppCompatActivity {

    // ========================================
    // 1. XML 화면 변수
    // ========================================

    private TextView tabNews;
    private TextView tabStory;
    private TextView txtStatus;

    private EditText editSearch;

    private ProgressBar progressBar;

    private NewsAdapter adapter;

    // ========================================
    // 2. API 및 뉴스 데이터 변수
    // ========================================

    private Call<NewsResponse> newsCall;

    private boolean isLoading = false;

    private final List<NewsArticle> articles =
            new ArrayList<>();

    // ========================================
    // 3. onCreate
    // ========================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_news);

        // XML 화면 연결
        initViews();

        // 뉴스 및 스토리라인 탭
        initTabs();

        // 검색 기능
        initSearch();

        // 하단 네비게이션
        initNavigation();

        // 처음 실행할 때 스토리라인 출력
        loadStory();
    }

    // ========================================
    // 4. XML 화면 연결
    // ========================================

    private void initViews() {

        // 뉴스 탭
        tabNews = findViewById(R.id.tab_news);

        // 스토리라인 탭
        tabStory = findViewById(R.id.tab_story);

        // 검색창
        editSearch = findViewById(R.id.edit_search);

        // 상태 메시지
        txtStatus = findViewById(R.id.txt_status);

        // API 로딩 표시
        progressBar = findViewById(R.id.news_loading);

        // 뉴스 목록 영역
        LinearLayout container =
                findViewById(R.id.news_container);

        // 뉴스 어댑터 연결
        adapter = new NewsAdapter(this, container);
    }

    // ========================================
    // 5. 뉴스 및 스토리라인 탭 이벤트
    // ========================================

    private void initTabs() {

        // 뉴스 탭 클릭
        tabNews.setOnClickListener(v -> {

            loadNews();
        });

        // 스토리라인 탭 클릭
        tabStory.setOnClickListener(v -> {

            loadStory();
        });
    }

    // ========================================
    // 6. 검색 기능
    // ========================================

    private void initSearch() {

        // 프로필 모양 검색 버튼 클릭
        findViewById(R.id.btn_profile)
                .setOnClickListener(v -> {

                    if (editSearch.getVisibility()
                            == View.VISIBLE) {

                        hideKeyboard();

                        editSearch.setVisibility(View.GONE);

                        editSearch.setText("");

                        editSearch.clearFocus();

                    } else {

                        editSearch.setVisibility(View.VISIBLE);

                        editSearch.requestFocus();

                        InputMethodManager imm =
                                (InputMethodManager)
                                        getSystemService(
                                                Context.INPUT_METHOD_SERVICE
                                        );

                        if (imm != null) {

                            imm.showSoftInput(
                                    editSearch,
                                    InputMethodManager.SHOW_IMPLICIT
                            );
                        }
                    }
                });

        // 검색어 실시간 감지
        editSearch.addTextChangedListener(
                new TextWatcher() {

                    @Override
                    public void beforeTextChanged(
                            CharSequence s,
                            int start,
                            int count,
                            int after) {
                    }

                    @Override
                    public void onTextChanged(
                            CharSequence s,
                            int start,
                            int before,
                            int count) {

                        if (!isLoading) {

                            showArticles();
                        }
                    }

                    @Override
                    public void afterTextChanged(
                            Editable s) {
                    }
                });
    }

    // ========================================
    // 7. 탭 선택 디자인 변경
    // ========================================

    private void selectTab(boolean isStory) {

        tabNews.setSelected(!isStory);

        tabStory.setSelected(isStory);

        if (isStory) {

            // 스토리라인 선택
            tabNews.setTextColor(
                    Color.parseColor("#FFFFFF")
            );

            tabStory.setTextColor(
                    Color.parseColor("#A895D5")
            );

        } else {

            // 뉴스 선택
            tabNews.setTextColor(
                    Color.parseColor("#A895D5")
            );

            tabStory.setTextColor(
                    Color.parseColor("#FFFFFF")
            );
        }
    }

    // ========================================
    // 8. NewsAPI 실제 뉴스 가져오기
    // ========================================

    private void loadNews() {

        // 이전 API 요청 취소
        cancelRequest();

        // 뉴스 탭 선택
        selectTab(false);

        // 기존 뉴스 제거
        articles.clear();

        adapter.showNews(articles, "");

        txtStatus.setVisibility(View.GONE);

        // API Key 확인
        if (BuildConfig.NEWS_API_KEY.trim().isEmpty()) {

            showError(
                    "NewsAPI Key가 설정되지 않았습니다."
            );

            return;
        }

        // 로딩 시작
        isLoading = true;

        progressBar.setVisibility(View.VISIBLE);

        // Retrofit 연결
        NewsApiService service =
                RetrofitClient.getApiService();

        // 프로레슬링 뉴스 검색
        newsCall = service.getNews(

                "WWE OR AEW OR \"professional wrestling\"",

                "en",

                "publishedAt",

                30,

                BuildConfig.NEWS_API_KEY
        );

        // 비동기 API 요청
        newsCall.enqueue(new Callback<NewsResponse>() {

            @Override
            public void onResponse(
                    Call<NewsResponse> call,
                    Response<NewsResponse> response) {

                // 이전 요청 또는 종료된 화면 무시
                if (call != newsCall
                        || call.isCanceled()
                        || isFinishing()
                        || isDestroyed()) {

                    return;
                }

                isLoading = false;

                progressBar.setVisibility(View.GONE);

                // API 요청 성공
                if (response.isSuccessful()
                        && response.body() != null
                        && response.body().getArticles() != null) {

                    articles.clear();

                    for (NewsArticle article :
                            response.body().getArticles()) {

                        if (article == null) {

                            continue;
                        }

                        String title = article.getTitle();

                        // 삭제되었거나 제목이 없는 기사 제외
                        if (title == null
                                || title.trim().isEmpty()
                                || "[Removed]".equals(title)) {

                            continue;
                        }

                        articles.add(article);
                    }

                    // 뉴스 화면 출력
                    showArticles();

                } else {

                    showError(
                            "뉴스를 불러오지 못했습니다."
                                    + "\n오류 코드 : "
                                    + response.code()
                    );
                }
            }

            @Override
            public void onFailure(
                    Call<NewsResponse> call,
                    Throwable t) {

                if (call != newsCall
                        || call.isCanceled()
                        || isFinishing()
                        || isDestroyed()) {

                    return;
                }

                showError(
                        "뉴스 연결 실패"
                                + "\n"
                                + t.getMessage()
                );
            }
        });
    }

    // ========================================
    // 9. 스토리라인 목록 출력
    // ========================================

    private void loadStory() {

        // 진행 중인 뉴스 API 요청 취소
        cancelRequest();

        // 스토리라인 탭 선택
        selectTab(true);

        progressBar.setVisibility(View.GONE);

        txtStatus.setVisibility(View.GONE);

        // 기존 데이터 제거
        articles.clear();

        // 첫 번째 스토리라인
        articles.add(new NewsArticle(

                "story_001",

                "왕좌를 노린 배신",

                "메이스 콜 · 타이탄 크로스 · 루비 벡스 · 닥 해벅",

                "IRON PACT의 2인자 메이스 콜이 "
                        + "리더 타이탄 크로스를 공격하고 팀을 떠났다. "
                        + "콜은 루비 벡스와 CROWN SYNDICATE를 결성했고, "
                        + "IRON CROWN에서 월드 타이틀을 노린다.",

                "배신,스테이블,타이틀 도전"
        ));

        // 두 번째 스토리라인
        articles.add(new NewsArticle(

                "story_002",

                "서울의 황제",

                "브루투스 강 · 잭스 노바",

                "브루투스 강과 잭스 노바는 "
                        + "FURY 챔피언십을 두고 세 번 맞붙어 "
                        + "한 번씩 벨트를 주고받았다. "
                        + "네 번째 대결은 강의 고향 서울에서 열린다.",

                "라이벌,타이틀 도전"
        ));

        // 세 번째 스토리라인
        articles.add(new NewsArticle(

                "story_003",

                "두 여왕",

                "발키리 · 마야 스톰",

                "발키리는 SUMMER SIEGE에서 "
                        + "마야 스톰을 꺾고 타이틀을 지켰지만, "
                        + "스톰은 판정에 불복하며 "
                        + "반칙 없는 리매치를 요구했다.",

                "라이벌,타이틀 도전"
        ));

        // 스토리라인 출력
        showArticles();
    }

    // ========================================
    // 10. 뉴스 및 검색 결과 출력
    // ========================================

    private void showArticles() {

        String keyword = editSearch.getText()

                .toString()

                .trim();

        // NewsAdapter에서 검색 및 카드 출력
        int count = adapter.showNews(
                articles,
                keyword
        );

        // 검색 결과가 없는 경우
        if (count == 0) {

            if (keyword.isEmpty()) {

                txtStatus.setText(
                        "등록된 뉴스가 없습니다."
                );

            } else {

                txtStatus.setText(
                        "검색 결과가 없습니다."
                );
            }

            txtStatus.setVisibility(View.VISIBLE);

        } else {

            txtStatus.setVisibility(View.GONE);
        }
    }

    // ========================================
    // 11. 하단 네비게이션
    // ========================================

    private void initNavigation() {

        // 선수 메뉴
        findViewById(R.id.nav_player)
                .setOnClickListener(v -> {

                    showMessage("선수 페이지 준비 중입니다.");
                });

        // 이벤트 메뉴
        findViewById(R.id.nav_event)
                .setOnClickListener(v -> {

                    showMessage("이벤트 페이지 준비 중입니다.");
                });

        // RM 메인 화면
        findViewById(R.id.nav_home)
                .setOnClickListener(v -> {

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

        // 타이틀 메뉴
        findViewById(R.id.nav_title)
                .setOnClickListener(v -> {

                    showMessage("타이틀 페이지 준비 중입니다.");
                });

        // 현재 뉴스 메뉴
        findViewById(R.id.nav_news)
                .setOnClickListener(v -> {

                    // 뉴스 화면에 있으므로 이동하지 않음
                });
    }

    // ========================================
    // 12. 오류 메시지
    // ========================================

    private void showError(String message) {

        isLoading = false;

        progressBar.setVisibility(View.GONE);

        txtStatus.setText(message);

        txtStatus.setVisibility(View.VISIBLE);
    }

    // ========================================
    // 13. Toast 메시지
    // ========================================

    private void showMessage(String message) {

        Toast.makeText(

                this,

                message,

                Toast.LENGTH_SHORT

        ).show();
    }

    // ========================================
    // 14. 키보드 숨기기
    // ========================================

    private void hideKeyboard() {

        InputMethodManager imm =
                (InputMethodManager)
                        getSystemService(
                                Context.INPUT_METHOD_SERVICE
                        );

        if (imm != null) {

            imm.hideSoftInputFromWindow(
                    editSearch.getWindowToken(),
                    0
            );
        }
    }

    // ========================================
    // 15. API 요청 취소
    // ========================================

    private void cancelRequest() {

        if (newsCall != null) {

            newsCall.cancel();

            newsCall = null;
        }

        isLoading = false;
    }

    // ========================================
    // 16. 화면 종료
    // ========================================

    @Override
    protected void onDestroy() {

        cancelRequest();

        super.onDestroy();
    }


}
