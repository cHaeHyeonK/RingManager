package com.example.ringmanager;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.ringmanager.Event.EventMainActivity;
import com.example.ringmanager.Player.PlayerActivity;
import com.example.ringmanager.util.ProfileNavigator;

import com.example.ringmanager.News.NewsActivity;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.ringmanager.Home.HomeEventAdapter;
import com.example.ringmanager.Home.HomeNewsAdapter;
import com.example.ringmanager.Player.PlayerAdapter;
import com.example.ringmanager.Player.PlayerListItem;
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
import java.util.ArrayList;
import com.example.ringmanager.Home.HomeCardAdapter;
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
    private PlayerAdapter homePlayerAdapter;
    private final ArrayList<PlayerListItem> homePlayerList = new ArrayList<>();
    private RecyclerView recyclerHomeTitle;
    private HomeTitleAdapter homeTitleAdapter;
    private RecyclerView recyclerHomeEvent;
    private HomeEventAdapter homeEventAdapter;
    private com.google.firebase.database.ValueEventListener eventListener;

    // =====================================
    // onCreate
    // =====================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Firebase 연결
        database = FirebaseDatabase
                .getInstance("https://ringmanager-default-rtdb.asia-southeast1.firebasedatabase.app/")
                .getReference();
        // Retrofit 설정
        setupRetrofit();
        // 프로필 버튼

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
        homePlayerAdapter = new PlayerAdapter(homePlayerList, MainActivity.this);
        recyclerHomePlayer.setLayoutManager(new LinearLayoutManager(this,LinearLayoutManager.HORIZONTAL,false));
        recyclerHomePlayer.setAdapter(homePlayerAdapter);
        //WWE 챔피언쉽
        recyclerHomeTitle = findViewById(R.id.recycler_home_title);
        homeTitleAdapter = new HomeTitleAdapter();
        recyclerHomeTitle.setLayoutManager(new LinearLayoutManager(this));
        recyclerHomeTitle.setAdapter(homeTitleAdapter);

        // 다음 이벤트
        recyclerHomeEvent = findViewById(R.id.recycler_home_event);
        homeEventAdapter = new HomeEventAdapter(this::openEvents);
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
        if (eventListener != null) {
            database.child("events").removeEventListener(eventListener);
            eventListener = null;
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

                    TitleActivity.class
            );

            startActivity(intent);
        });

        setClick(R.id.btn_all_events, this::openEvents);
        setClick(R.id.main_event_card, this::openEvents);
    }

    // =====================================
    // WWE 뉴스 API 불러오기
    // =====================================

    private void loadHomeNews() {

        // 기존 요청 취소
        if (homeNewsCall != null) {

            homeNewsCall.cancel();
        }

        homeNewsAdapter.setItems(java.util.Collections.emptyList());

        setText(
                "txt_news_title_1",
                "뉴스 불러오는 중..."
        );

        // API Key 확인
        if (SERPAPI_KEY == null
                || SERPAPI_KEY.trim().isEmpty()) {

            showNewsError(
                    "SerpAPI Key를 확인하세요."
            );

            return;
        }

        // WWE 뉴스 검색
        homeNewsCall = newsApi.getNews(
                "google_news", "WWE", "us", "en", SERPAPI_KEY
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
                                    flattenNews(response.body().articles);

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

    private List<HomeNewsArticle> flattenNews(List<HomeNewsArticle> articles) {
        List<HomeNewsArticle> result = new ArrayList<>();
        if (articles == null) return result;
        for (HomeNewsArticle article : articles) {
            if (article == null) continue;
            if (article.title != null && article.url != null) result.add(article);
            if (article.stories != null) result.addAll(flattenNews(article.stories));
        }
        return result;
    }

    private void showHomeNews(List<HomeNewsArticle> articles) {
        List<HomeCardAdapter.Item> items = new ArrayList<>();
        for (HomeNewsArticle a : articles) {
            String source = a.source == null ? "WWE NEWS" : a.source.name;
            items.add(new HomeCardAdapter.Item(a.title, source + " · " + (a.publishedAt == null ? "" : a.publishedAt), "", a.urlToImage, a.url));
            if (items.size() >= 5) break;
        }
        homeNewsAdapter.setItems(items);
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
        android.util.Log.e("HOME_NEWS", message);
        homeNewsAdapter.setItems(java.util.Collections.singletonList(new HomeCardAdapter.Item(message, "", "", "", "")));
    }

    // =====================================
    // Firebase 데이터 불러오기
    // =====================================

    private void loadHomeData() {
        database.child("players").get().addOnSuccessListener(this, this::showPlayers)
                .addOnFailureListener(this, e -> android.util.Log.e("HOME_PLAYER", "조회 실패", e));
        Tasks.whenAllSuccess(database.child("players").get(), database.child("titles").get(), database.child("champions").get())
                .addOnSuccessListener(this, results -> showTitles((DataSnapshot) results.get(0), (DataSnapshot) results.get(1), (DataSnapshot) results.get(2)))
                .addOnFailureListener(this, e -> android.util.Log.e("HOME_TITLE", "조회 실패", e));
        if (eventListener == null) {
            eventListener = new com.google.firebase.database.ValueEventListener() {
                @Override public void onDataChange(DataSnapshot snapshot) {
                    showEvents(snapshot);
                }
                @Override public void onCancelled(com.google.firebase.database.DatabaseError error) {
                    android.util.Log.e("HOME_EVENT", error.getMessage());
                    homeEventAdapter.setEvents(java.util.Collections.emptyList());
                    updateEventBanner("이벤트 조회 실패", "", "", "");
                }
            };
            database.child("events").addValueEventListener(eventListener);
        }
    }

    private void openEvents() {
        Intent intent = new Intent(this, EventMainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
    }

    private void showEvents(DataSnapshot snapshot) {
        List<HomeEventAdapter.Event> items = new ArrayList<>();
        java.util.Calendar today = java.util.Calendar.getInstance();
        today.set(java.util.Calendar.HOUR_OF_DAY, 0);
        today.set(java.util.Calendar.MINUTE, 0);
        today.set(java.util.Calendar.SECOND, 0);
        today.set(java.util.Calendar.MILLISECOND, 0);
        for (DataSnapshot event : snapshot.getChildren()) {
            String name = firstText(event, "showName", "eventName", "name", "title", "eventTitle");
            String date = firstText(event, "eventDate", "date", "startDate");
            String location = firstText(event, "eventLocation", "location", "venue", "place");
            String time = firstText(event, "eventTime", "time", "startTime");
            String brand = firstText(event, "brand");
            String image = firstText(event, "eventImage", "event_image", "imageUrl", "image", "photoUrl");
            if (name.isEmpty() || date.length() < 10 || !isValidDate(date.substring(0, 10))) {
                android.util.Log.w("HOME_EVENT", "Invalid event: " + event.getKey());
                continue;
            }
            String day = date.substring(0, 10);
            try {
                Date parsed = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(day);
                if (parsed == null || parsed.before(today.getTime())) continue;
                java.util.Calendar cursor = (java.util.Calendar) today.clone();
                int days = 0;
                while (cursor.getTime().before(parsed)) { cursor.add(java.util.Calendar.DATE, 1); days++; }
                String dday = days == 0 ? "D-DAY" : "D-" + days;
                String displayDate = date + (time.isEmpty() || date.contains(time) ? "" : " " + time);
                items.add(new HomeEventAdapter.Event(name, displayDate, location, brand, image, dday, day));
            } catch (java.text.ParseException e) {
                android.util.Log.w("HOME_EVENT", "Invalid date", e);
            }
        }
        items.sort((a, b) -> a.sortDate.compareTo(b.sortDate) != 0 ? a.sortDate.compareTo(b.sortDate) : a.date.compareTo(b.date));
        homeEventAdapter.setEvents(items);
        if (items.isEmpty()) updateEventBanner("예정 이벤트 없음", "", "", "");
        else {
            HomeEventAdapter.Event next = items.get(0);
            updateEventBanner(next.name, next.date, next.location, next.dday);
        }
    }

    private void updateEventBanner(String name, String date, String location, String dday) {
        setText("txt_main_event_name", name);
        setText("txt_main_event_date", date);
        setText("txt_main_event_location", location);
        setText("txt_main_event_dday", dday);
    }

    // =====================================
    // WWE 선수 정보 출력
    // =====================================

    private void showPlayers(DataSnapshot players) {
        homePlayerList.clear();
        for (DataSnapshot data : players.getChildren()) {
            try {
                PlayerListItem item = data.getValue(PlayerListItem.class);
                if (item != null) {
                    item.setId(data.getKey());
                    homePlayerList.add(item);
                }
                if (homePlayerList.size() >= 10) break;
            } catch (Exception e) {
                android.util.Log.e("HOME_PLAYER", "선수 데이터 오류: " + data.getKey(), e);
            }
        }
        homePlayerAdapter = new PlayerAdapter(homePlayerList, MainActivity.this);
        recyclerHomePlayer.setAdapter(homePlayerAdapter);
    }

    private String firstText(DataSnapshot data, String... keys) {
        for (String key : keys) {
            String value = readText(data, key, "");
            if (!value.isEmpty()) return value;
        }
        return "";
    }

    private String imageOf(DataSnapshot data) {
        return firstText(data, "imageUrl", "image", "photoUrl", "photo", "imageURL", "image_url");
    }

    // =====================================
    // WWE 타이틀 정보 출력
    // =====================================

    private void showTitles(

            DataSnapshot players,

            DataSnapshot titles,

            DataSnapshot champions) {

        List<HomeCardAdapter.Item> items = new ArrayList<>();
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

            items.add(new HomeCardAdapter.Item(titleName, championName, latestWonDate, imageOf(title), ""));
            index++;
        }
        homeTitleAdapter.setItems(items);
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

        @GET("search.json")
        Call<HomeNewsResponse> getNews(
                @Query("engine") String engine,
                @Query("q") String query,
                @Query("gl") String country,
                @Query("hl") String language,
                @Query("api_key") String apiKey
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

        @SerializedName("news_results")
        List<HomeNewsArticle> articles;
    }

    // =====================================
    // 뉴스 기사 데이터
    // =====================================

    public static class HomeNewsArticle {

        @SerializedName("title")
        String title;

        @SerializedName("snippet")
        String description;

        @SerializedName("link")
        String url;

        @SerializedName("thumbnail")
        String urlToImage;

        @SerializedName("date")
        String publishedAt;

        @SerializedName("source")
        HomeNewsSource source;

        @SerializedName("stories")
        List<HomeNewsArticle> stories;
    }

    // =====================================
    // 뉴스 언론사
    // =====================================

    public static class HomeNewsSource {

        @SerializedName("name")
        String name;
    }
}