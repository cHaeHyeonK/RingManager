package com.example.ringmanager;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;

import com.example.ringmanager.Event.EventMainActivity;
import com.example.ringmanager.Player.PlayerActivity;
import com.example.ringmanager.util.ProfileNavigator;

import com.example.ringmanager.News.NewsActivity;
import com.google.firebase.auth.FirebaseAuth;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.ringmanager.Home.HomeEventAdapter;
import com.example.ringmanager.Home.HomeNewsAdapter;
import com.example.ringmanager.Home.HomePlayerAdapter;
import com.example.ringmanager.Home.HomeTitleAdapter;
import com.example.ringmanager.title.TitleActivity;
import com.google.android.gms.tasks.Tasks;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import com.google.gson.annotations.SerializedName;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;

import retrofit2.converter.gson.GsonConverterFactory;

import retrofit2.http.GET;
import retrofit2.http.Query;

public class MainActivity extends AppCompatActivity {

    // =====================================
    // Firebase
    // =====================================

    private DatabaseReference database;

    // =====================================
    // NewsAPI
    // =====================================

    private static final String NEWS_BASE_URL = "https://serpapi.com/";

    private static final String SERPAPI_KEY = BuildConfig.SERPAPI_KEY;

    private Call<HomeNewsResponse> homeNewsCall;

    private HomeNewsApi newsApi;

    private RecyclerView recyclerHomeNews;
    private HomeNewsAdapter homeNewsAdapter;
    private RecyclerView recyclerHomePlayer;
    private HomePlayerAdapter homePlayerAdapter;
    private RecyclerView recyclerHomeTitle;
    private HomeTitleAdapter homeTitleAdapter;
    private RecyclerView recyclerHomeEvent;
    private HomeEventAdapter homeEventAdapter;

    // =====================================
    // onCreate
    // =====================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Firebase 연결
        database = FirebaseDatabase
                .getInstance()
                .getReference();
        // Retrofit 설정
        setupRetrofit();
        // 프로필 버튼
        setupProfile();
        // 하단 네비게이션
        setupNavigation();
        // 전체 보기 버튼
        setupMoreButtons();
        setupHomeAdapters();
    }

    private void setupHomeAdapters(){
        // 최신 뉴스
        recyclerHomeNews = findViewById(R.id.recycler_home_news);
        homeNewsAdapter = new HomeNewsAdapter();
        recyclerHomeNews.setLayoutManager(new LinearLayoutManager(this));
        recyclerHomeNews.setAdapter(homeNewsAdapter);
        //WWE 슈퍼스타
        recyclerHomePlayer = findViewById(R.id.recycler_home_player);
        homePlayerAdapter = new HomePlayerAdapter();
        recyclerHomePlayer.setLayoutManager(new LinearLayoutManager(this,LinearLayoutManager.HORIZONTAL,false));
        recyclerHomePlayer.setAdapter(homePlayerAdapter);
        //WWE 챔피언쉽
        recyclerHomeTitle = findViewById(R.id.recycler_home_title);
        homeTitleAdapter = new HomeTitleAdapter();
        recyclerHomeTitle.setLayoutManager(new LinearLayoutManager(this));
        recyclerHomeNews.setAdapter(homeTitleAdapter);

        // 다음 이벤트
        recyclerHomeEvent = findViewById(R.id.recycler_home_event);
        homeEventAdapter = new HomeEventAdapter();
        recyclerHomeEvent.setLayoutManager(new LinearLayoutManager(this));
        recyclerHomeEvent.setAdapter(homeEventAdapter);



    }

    // =====================================
    // 화면 시작
    // =====================================

    @Override
    protected void onStart() {
        super.onStart();
        // Firebase 선수 및 타이틀
        loadHomeData();
        // WWE 뉴스 API
        loadHomeNews();
    }

    // =====================================
    // 화면 종료
    // =====================================

    @Override
    protected void onStop() {

        if (homeNewsCall != null) {
            homeNewsCall.cancel();
        }
        super.onStop();
    }

    // =====================================
    // Retrofit 설정
    // =====================================

    private void setupRetrofit() {

        Retrofit retrofit = new Retrofit.Builder().baseUrl(NEWS_BASE_URL)
                .addConverterFactory(GsonConverterFactory.create()).build();
        newsApi = retrofit.create(HomeNewsApi.class);
    }

    // =====================================
    // 프로필 버튼
    // =====================================

    private void setupProfile() {

        ProfileNavigator.bind(this);
    }



    // =====================================
// 하단 네비게이션
// =====================================

    private void setupNavigation() {

        // 선수 메뉴
        setClick(R.id.nav_player, () -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    PlayerActivity.class
            );

            intent.addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
                            | Intent.FLAG_ACTIVITY_SINGLE_TOP
            );

            startActivity(intent);
        });

        // 이벤트 메뉴
        setClick(R.id.nav_event, () -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    EventMainActivity.class
            );

            intent.addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
                            | Intent.FLAG_ACTIVITY_SINGLE_TOP
            );

            startActivity(intent);
        });

        // 홈 메뉴
        setClick(R.id.nav_home, () -> {

            loadHomeData();

            loadHomeNews();
        });

        // 타이틀 메뉴
        setClick(R.id.nav_title, () -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    TitleActivity.class
            );

            intent.addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
                            | Intent.FLAG_ACTIVITY_SINGLE_TOP
            );

            startActivity(intent);
        });

        // 뉴스 메뉴
        setClick(R.id.nav_news, () -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    NewsActivity.class
            );

            intent.addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
                            | Intent.FLAG_ACTIVITY_SINGLE_TOP
            );

            startActivity(intent);
        });

        // 프로필 메뉴
        ProfileNavigator.bind(this);
    }

    // 버튼 클릭 이벤트
    private void setClick(int id, Runnable action) {

        View view = findViewById(id);

        if (view != null) {

            view.setOnClickListener(v -> action.run());
        }
    }

    // =====================================
    // 전체 보기 버튼
    // =====================================

    private void setupMoreButtons() {

        // 뉴스 전체 보기
        bindClick("btn_all_news", () ->

                openPage(

                        "News.NewsActivity",

                        "NewsActivity"
                )
        );

        // 선수 전체 보기
        bindClick("btn_all_players", () ->

                openPage(

                        "Player.PlayerActivity",

                        "PlayerActivity"
                )
        );

        // 타이틀 전체 보기
        bindClick("btn_all_titles", () -> {

            Intent intent = new Intent(

                    MainActivity.this,

                    com.example.ringmanager.title.TitleActivity.class
            );

            startActivity(intent);
        });

        // 이벤트 전체 보기
        bindClick("btn_all_events", () ->

                openPage(

                        "Event.EventMainActivity",

                        "EventMainActivity",

                        "Event.EventActivity",

                        "EventActivity"
                )
        );
    }

    // =====================================
    // WWE 뉴스 API 불러오기
    // =====================================

    private void loadHomeNews() {

        // 기존 요청 취소
        if (homeNewsCall != null) {

            homeNewsCall.cancel();
        }

        clearNewsCard(1);
        clearNewsCard(2);

        setText(
                "txt_news_title_1",
                "뉴스 불러오는 중..."
        );

        // API Key 확인
        if (SERPAPI_KEY == null
                || SERPAPI_KEY.trim().isEmpty()) {

            showNewsError(
                    "NewsAPI Key를 확인하세요."
            );

            return;
        }

        // WWE 뉴스 검색
        homeNewsCall = newsApi.getNews(

                "WWE OR \"World Wrestling Entertainment\"",

                "en",

                "publishedAt",

                2,

                SERPAPI_KEY
        );

        homeNewsCall.enqueue(

                new Callback<HomeNewsResponse>() {

                    @Override
                    public void onResponse(

                            Call<HomeNewsResponse> call,

                            Response<HomeNewsResponse> response) {

                        if (call.isCanceled()
                                || call != homeNewsCall
                                || isFinishing()
                                || isDestroyed()) {

                            return;
                        }

                        if (response.isSuccessful()
                                && response.body() != null) {

                            List<HomeNewsArticle> articles =
                                    response.body().articles;

                            if (articles != null
                                    && !articles.isEmpty()) {

                                showHomeNews(articles);

                            } else {

                                showNewsError(
                                        "등록된 뉴스가 없습니다."
                                );
                            }

                        } else {

                            showNewsError(

                                    "뉴스 조회 실패 : "
                                            + response.code()
                            );
                        }
                    }

                    @Override
                    public void onFailure(

                            Call<HomeNewsResponse> call,

                            Throwable t) {

                        if (call.isCanceled()
                                || call != homeNewsCall
                                || isFinishing()
                                || isDestroyed()) {

                            return;
                        }

                        showNewsError(
                                "뉴스 API 연결 실패"
                        );
                    }
                });
    }

    // =====================================
    // 홈 화면 뉴스 출력
    // =====================================

    private void showHomeNews(
            List<HomeNewsArticle> articles) {

        for (int i = 1; i <= 2; i++) {

            clearNewsCard(i);

            if (i > articles.size()) {

                continue;
            }

            HomeNewsArticle article =
                    articles.get(i - 1);

            if (article == null) {

                continue;
            }

            // 뉴스 제목
            setText(

                    "txt_news_title_" + i,

                    article.title == null
                            ? "제목 없음"
                            : article.title
            );

            // 언론사
            String sourceName = "WWE NEWS";

            if (article.source != null
                    && article.source.name != null) {

                sourceName = article.source.name;
            }

            // 게시 날짜
            String date = "";

            if (article.publishedAt != null
                    && article.publishedAt.length() >= 10) {

                date = article.publishedAt
                        .substring(0, 10);
            }

            setText(

                    "txt_news_source_" + i,

                    date.isEmpty()
                            ? sourceName
                            : sourceName + " · " + date
            );

            // 뉴스 이미지
            View imageView =
                    findView("img_news_" + i);

            if (imageView instanceof ImageView) {

                Glide.with(MainActivity.this)

                        .load(article.urlToImage)

                        .centerCrop()

                        .placeholder(
                                android.R.drawable.ic_menu_gallery
                        )

                        .error(
                                android.R.drawable.ic_menu_gallery
                        )

                        .into((ImageView) imageView);
            }

            // 뉴스 클릭 시 기사 원문 이동
            final String articleUrl = article.url;

            bindClick(

                    "card_news_" + i,

                    () -> openNewsArticle(articleUrl)
            );
        }
    }

    // =====================================
    // 뉴스 카드 초기화
    // =====================================

    private void clearNewsCard(int index) {

        setText(
                "txt_news_title_" + index,
                ""
        );

        setText(
                "txt_news_source_" + index,
                ""
        );

        View image = findView(
                "img_news_" + index
        );

        if (image instanceof ImageView) {

            Glide.with(this).clear(image);
            ((ImageView) image).setImageResource(
                    android.R.drawable.ic_menu_gallery
            );
        }

        View card = findView(
                "card_news_" + index
        );

        if (card != null) {
            card.setOnClickListener(null);
        }
    }

    // =====================================
    // 뉴스 기사 열기
    // =====================================

    private void openNewsArticle(String url) {

        if (url == null || url.isEmpty()) {
            return;
        }

        Uri uri = Uri.parse(url);

        String scheme = uri.getScheme();

        if (!"https".equalsIgnoreCase(scheme)
                && !"http".equalsIgnoreCase(scheme)) {
            return;
        }

        try {

            Intent intent = new Intent(
                    Intent.ACTION_VIEW, uri
            );

            startActivity(intent);

        } catch (Exception e) {

            Toast.makeText(

                    this,

                    "뉴스를 열 수 없습니다.",

                    Toast.LENGTH_SHORT

            ).show();
        }
    }

    // =====================================
    // 뉴스 오류 처리
    // =====================================

    private void showNewsError(String message) {

        clearNewsCard(1);

        clearNewsCard(2);

        setText(
                "txt_news_title_1",
                message
        );
    }

    // =====================================
    // Firebase 데이터 불러오기
    // =====================================

    private void loadHomeData() {

        Tasks.whenAllSuccess(

                database.child("players").get(),

                database.child("titles").get(),

                database.child("champions").get()

        ).addOnSuccessListener(this, results -> {

            DataSnapshot players =
                    (DataSnapshot) results.get(0);

            DataSnapshot titles =
                    (DataSnapshot) results.get(1);

            DataSnapshot champions =
                    (DataSnapshot) results.get(2);

            // 선수 정보 출력
            showPlayers(players);

            // 타이틀 정보 출력
            showTitles(

                    players,

                    titles,

                    champions
            );

        }).addOnFailureListener(this, e -> {

            Toast.makeText(

                    MainActivity.this,

                    "Firebase 조회 실패 : "
                            + e.getMessage(),

                    Toast.LENGTH_LONG

            ).show();
        });
    }

    // =====================================
    // WWE 선수 정보 출력
    // =====================================

    private void showPlayers(DataSnapshot players) {

        // 기존 선수 정보 초기화
        for (int i = 1; i <= 3; i++) {

            setText(
                    "txt_player_name_" + i,
                    ""
            );

            setText(
                    "txt_player_brand_" + i,
                    ""
            );

            loadImage(
                    "img_player_" + i,
                    ""
            );
        }

        int index = 1;

        for (DataSnapshot player :
                players.getChildren()) {

            if (index > 3) {

                break;
            }

            // 선수 이름
            String name = readText(

                    player,

                    "ringName",

                    "이름 없음"
            );

            // 소속 브랜드
            String brand = readText(
                    player,
                    "brand",
                    "WWE"
            );
            // 선수 이미지
            String imageUrl = readText(
                    player,
                    "imageUrl",
                    ""
            );

            setText(

                    "txt_player_name_" + index,

                    name
            );

            setText(

                    "txt_player_brand_" + index,

                    brand
            );

            loadImage(

                    "img_player_" + index,

                    imageUrl
            );

            index++;
        }
    }

    // =====================================
    // WWE 타이틀 정보 출력
    // =====================================

    private void showTitles(

            DataSnapshot players,

            DataSnapshot titles,

            DataSnapshot champions) {

        // 기존 타이틀 초기화
        for (int i = 1; i <= 2; i++) {

            setText(
                    "txt_title_name_" + i,
                    ""
            );

            setText(
                    "txt_champion_name_" + i,
                    ""
            );

            loadImage(
                    "img_title_" + i,
                    ""
            );
        }

        int index = 1;

        String today = new SimpleDateFormat(

                "yyyy-MM-dd",

                Locale.US

        ).format(new Date());

        for (DataSnapshot title :
                titles.getChildren()) {

            if (index > 2) {

                break;
            }

            String titleId = title.getKey();

            if (titleId == null) {

                continue;
            }

            // 타이틀 이름
            String titleName = readText(

                    title,

                    "title",

                    "타이틀 정보 없음"
            );

            // 타이틀 벨트 이미지
            String imageUrl = readText(

                    title,

                    "imageUrl",

                    ""
            );

            String championName =
                    "챔피언 기록 없음";

            String latestWonDate = "";

            // 현재 챔피언 조회
            for (DataSnapshot champion :
                    champions.getChildren()) {

                String recordTitleId = readText(

                        champion,

                        "titleId",

                        ""
                );

                if (!titleId.equals(recordTitleId)) {

                    continue;
                }

                String wonDate = readText(

                        champion,

                        "wonDate",

                        ""
                );

                String lostDate = readText(

                        champion,

                        "lostDate",

                        ""
                );

                boolean isCurrent =

                        isValidDate(wonDate)

                                && wonDate.compareTo(today) <= 0

                                && (

                                lostDate.isEmpty()

                                        || (

                                        isValidDate(lostDate)

                                                && lostDate.compareTo(today) > 0
                                )
                        );

                if (isCurrent
                        && wonDate.compareTo(
                        latestWonDate
                ) > 0) {

                    String playerId = readText(

                            champion,

                            "playerId",

                            ""
                    );

                    if (playerId.isEmpty()) {

                        continue;
                    }

                    championName = readText(

                            players.child(playerId),

                            "ringName",

                            "선수 정보 없음"
                    );

                    latestWonDate = wonDate;
                }
            }

            // 타이틀 이름 출력
            setText(

                    "txt_title_name_" + index,

                    titleName
            );

            // 현재 챔피언 출력
            setText(

                    "txt_champion_name_" + index,

                    championName
            );

            // 벨트 이미지 출력
            loadImage(

                    "img_title_" + index,

                    imageUrl
            );

            index++;
        }
    }

    // =====================================
    // 날짜 유효성 검사
    // =====================================

    private boolean isValidDate(String value) {

        if (value == null
                || !value.matches("\\d{4}-\\d{2}-\\d{2}")) {

            return false;
        }

        try {

            SimpleDateFormat format =
                    new SimpleDateFormat(

                            "yyyy-MM-dd",

                            Locale.US
                    );

            format.setLenient(false);

            return format.parse(value) != null;

        } catch (Exception e) {

            return false;
        }
    }

    // =====================================
    // Glide 이미지 불러오기
    // =====================================

    private void loadImage(

            String idName,

            String imageUrl) {

        View view = findView(idName);

        if (!(view instanceof ImageView)) {

            return;
        }

        ImageView imageView = (ImageView) view;

        Glide.with(this).clear(imageView);

        if (imageUrl == null
                || imageUrl.trim().isEmpty()) {

            imageView.setImageResource(

                    android.R.drawable.ic_menu_gallery
            );

            return;
        }

        Glide.with(this)

                .load(imageUrl)

                .fitCenter()

                .placeholder(
                        android.R.drawable.ic_menu_gallery
                )

                .error(
                        android.R.drawable.ic_menu_gallery
                )

                .into(imageView);
    }

    // =====================================
    // Firebase 문자열 읽기
    // =====================================

    private String readText(

            DataSnapshot snapshot,

            String key,

            String defaultValue) {

        Object value = snapshot

                .child(key)

                .getValue();

        if (value == null) {

            return defaultValue;
        }

        String result =
                String.valueOf(value).trim();

        return result.isEmpty()

                ? defaultValue

                : result;
    }

    // =====================================
    // XML ID 안전하게 찾기
    // =====================================

    private View findView(String idName) {

        int id = getResources().getIdentifier(

                idName,

                "id",

                getPackageName()
        );

        if (id == 0) {

            return null;
        }

        return findViewById(id);
    }

    // =====================================
    // TextView 출력
    // =====================================

    private void setText(

            String idName,

            String value) {

        View view = findView(idName);

        if (view instanceof TextView) {

            ((TextView) view).setText(value);
        }
    }

    // =====================================
    // 버튼 클릭 이벤트
    // =====================================

    private void bindClick(

            String idName,

            Runnable action) {

        View view = findView(idName);

        if (view != null) {

            view.setOnClickListener(v ->

                    action.run()
            );
        }
    }

    // =====================================
    // 다른 Activity 이동
    // =====================================

    private void openPage(String... activityNames) {

        for (String activityName : activityNames) {

            try {

                Class<?> target = Class.forName(

                        "com.example.ringmanager."
                                + activityName
                );

                Intent intent = new Intent(

                        MainActivity.this,

                        target
                );

                startActivity(intent);

                return;

            } catch (ClassNotFoundException
                     | android.content.ActivityNotFoundException e) {

                // 다음 Activity 경로 확인
            }
        }

        Toast.makeText(

                MainActivity.this,

                "페이지 또는 Manifest 등록을 확인하세요.",

                Toast.LENGTH_SHORT

        ).show();
    }

    // =====================================
    // Retrofit 뉴스 API 인터페이스
    // =====================================

    public interface HomeNewsApi {

        @GET("v2/everything")
        Call<HomeNewsResponse> getNews(

                @Query("q") String query,

                @Query("language") String language,

                @Query("sortBy") String sortBy,

                @Query("pageSize") int pageSize,

                @Query("apiKey") String apiKey
        );
    }

    // =====================================
    // 뉴스 응답 데이터
    // =====================================

    public static class HomeNewsResponse {

        @SerializedName("status")
        String status;

        @SerializedName("totalResults")
        int totalResults;

        @SerializedName("articles")
        List<HomeNewsArticle> articles;
    }

    // =====================================
    // 뉴스 기사 데이터
    // =====================================

    public static class HomeNewsArticle {

        @SerializedName("title")
        String title;

        @SerializedName("description")
        String description;

        @SerializedName("url")
        String url;

        @SerializedName("urlToImage")
        String urlToImage;

        @SerializedName("publishedAt")
        String publishedAt;

        @SerializedName("source")
        HomeNewsSource source;
    }

    // =====================================
    // 뉴스 언론사
    // =====================================

    public static class HomeNewsSource {

        @SerializedName("name")
        String name;
    }
}