package com.example.ringmanager.title;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.example.ringmanager.Event.EventMainActivity;
import com.example.ringmanager.News.NewsActivity;
import com.example.ringmanager.Player.PlayerActivity;
import com.example.ringmanager.util.ProfileNavigator;


import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ringmanager.MainActivity;
import com.example.ringmanager.R;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.Firebase;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class TitleActivity extends AppCompatActivity {

    private DatabaseReference database;

    private RecyclerView recyclerTitles;

    private TextView txtTitleCount;
    private TextView txtTitleEmpty;

    private TitleAdapter titleAdapter;

    private final List<Championship> allTitles =
            new ArrayList<>();

    private EditText editSearch;
    private ProgressBar progressBar;

    // 브랜드 필터
    private TextView filterAll;
    private TextView filterRaw;
    private TextView filterSmackdown;
    private TextView filterNxt;

    private String selectedBrand = "ALL";

    private boolean loading = false;
    private boolean loadFailed = false;

    private int requestId = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_title);
        initViews();

        database = FirebaseDatabase
                .getInstance()
                .getReference();
        setupRecyclerView();

        setupSearch();

        setupFilters();

        setupNavigation();
        ProfileNavigator.bind(this);
    }

    @Override
    protected void onStart() {
        super.onStart();

        loadFirebaseTitles();
    }

    @Override
    protected void onStop() {

        requestId++;

        super.onStop();
    }

    private void initViews() {
        recyclerTitles = findViewById(
                R.id.recycler_titles
        );
        txtTitleCount = findViewById(
                R.id.txt_title_count
        );

        txtTitleEmpty = findViewById(
                R.id.txt_title_empty
        );

        editSearch = findViewById(
                R.id.edit_title_search
        );

        progressBar = findViewById(
                R.id.title_progress
        );

        filterAll = findViewById(R.id.filter_all);

        filterRaw = findViewById(R.id.filter_raw);

        filterSmackdown = findViewById(
                R.id.filter_smackdown
        );

        filterNxt = findViewById(R.id.filter_nxt);
    }

    private void setupRecyclerView() {

        recyclerTitles.setLayoutManager(
                new LinearLayoutManager(this)
        );

        titleAdapter = new TitleAdapter(
                this::showTitleHistory
        );

        recyclerTitles.setAdapter(titleAdapter);
    }

    private void loadFirebaseTitles() {
        final int currentRequest = ++requestId;

        loading = true;
        loadFailed = false;

        progressBar.setVisibility(View.VISIBLE);

        txtTitleEmpty.setVisibility(View.GONE);

        txtTitleCount.setText("불러오는 중...");

        allTitles.clear();

        titleAdapter.setTitles(new ArrayList<>());

        // 공개 데이터 경로만 개별 조회
        Tasks.whenAllSuccess(

                database.child("players").get(),

                database.child("titles").get(),

                database.child("champions").get()

        ).addOnSuccessListener(this, results -> {

            if (currentRequest != requestId) {

                return;
            }

            DataSnapshot players =
                    (DataSnapshot) results.get(0);

            DataSnapshot titles =
                    (DataSnapshot) results.get(1);

            DataSnapshot champions =
                    (DataSnapshot) results.get(2);

            createChampionshipList(
                    players,
                    titles,
                    champions
            );

            loading = false;

            progressBar.setVisibility(View.GONE);

            applyFilters();

        }).addOnFailureListener(this, e -> {

            if (currentRequest != requestId) {

                return;
            }

            loading = false;
            loadFailed = true;

            progressBar.setVisibility(View.GONE);

            txtTitleCount.setText("조회 실패");

            txtTitleEmpty.setText(
                    "Firebase 연결 오류\n" + e.getMessage()
            );

            txtTitleEmpty.setVisibility(View.VISIBLE);
        });
    }

    private void createChampionshipList(
            DataSnapshot players,
            DataSnapshot titles,
            DataSnapshot champions
    ) {
        allTitles.clear();
        String today = getToday();
        for (DataSnapshot title : titles.getChildren()) {

            String titleId = title.getKey();

            if (titleId == null) {

                continue;
            }

            String titleName = readText(
                    title,
                    "title",
                    "타이틀 이름 없음"
            );

            String imageUrl = readText(
                    title,
                    "imageUrl",
                    ""
            );

            String championName = "챔피언 기록 없음";

            String brand = readText(title,"brand", "미등록");

            String wonDate = "";

            long reignDays = -1;

            List<Champion> records = new ArrayList<>();

            // 해당 타이틀의 챔피언 기록 조회
            for (DataSnapshot snapshot :
                    champions.getChildren()) {

                if (!titleId.equals(
                        readText(snapshot, "titleId", "")
                )) {

                    continue;
                }

                Champion champion = snapshot.getValue(
                        Champion.class
                );

                if (champion != null) {

                    records.add(champion);
                }
            }

            // 획득일 최신순 정렬
            records.sort((a, b) ->

                    safeText(b.getWonDate())
                            .compareTo(
                                    safeText(a.getWonDate())
                            )
            );

            List<String> history = new ArrayList<>();

            boolean currentFound = false;

            // 챔피언 기록 연결
            for (Champion record : records) {

                String playerId = safeText(
                        record.getPlayerId()
                );

                String startDate = safeText(
                        record.getWonDate()
                );

                String endDate = safeText(
                        record.getLostDate()
                );

                String playerName = "선수 정보 없음";

                String playerBrand = "미등록";

                if (!playerId.isEmpty()) {

                    DataSnapshot player =
                            players.child(playerId);

                    playerName = readText(
                            player,
                            "ringName",
                            "선수 정보 없음"
                    );

                    playerBrand = readText(
                            player,
                            "brand",
                            "미등록"
                    );
                }

                boolean validStart =
                        parseDate(startDate) != null;

                boolean validEnd =
                        endDate.isEmpty()
                                || parseDate(endDate) != null;

                // 현재 보유 여부
                boolean isCurrent =
                        validStart
                                && validEnd
                                && startDate.compareTo(today) <= 0
                                && (
                                endDate.isEmpty()
                                        || endDate.compareTo(today) > 0
                        );

                // 가장 최근 현재 챔피언 선택
                if (isCurrent && !currentFound) {

                    championName = playerName;

                    if(brand.equals("미등록")){
                        brand=playerBrand;
                    }

                    wonDate = startDate;

                    reignDays = calculateDays(
                            startDate,
                            today
                    );

                    currentFound = true;
                }

                String historyText =
                        playerName
                                + "\n"
                                + (startDate.isEmpty()
                                ? "획득일 미등록"
                                : startDate)
                                + " ~ "
                                + (endDate.isEmpty()
                                ? "종료일 미등록"
                                : endDate);

                if (isCurrent) {

                    historyText += "\n보유 중인 기록";
                }

                history.add(historyText);
            }

            Championship championship =
                    new Championship(

                            titleId,

                            titleName,

                            championName,

                            brand,

                            wonDate,

                            imageUrl,

                            reignDays,

                            history
                    );

            allTitles.add(championship);
        }

        // 타이틀 ID 순서로 정렬
        allTitles.sort((a, b) ->

                a.getTitleId().compareTo(
                        b.getTitleId()
                )
        );
    }

    private void setupSearch() {
        findViewById(R.id.btn_title_search)
                .setOnClickListener(v -> {

                    if (editSearch.getVisibility()
                            == View.VISIBLE) {

                        editSearch.setText("");

                        editSearch.setVisibility(
                                View.GONE
                        );

                    } else {

                        editSearch.setVisibility(
                                View.VISIBLE
                        );

                        editSearch.requestFocus();
                    }
                });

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

                        applyFilters();
                    }

                    @Override
                    public void afterTextChanged(Editable s) {
                    }
                });
    }

    private void setupFilters() {
        filterAll.setOnClickListener(v ->
                selectBrand("ALL"));

        filterRaw.setOnClickListener(v ->
                selectBrand("RAW"));

        filterSmackdown.setOnClickListener(v ->
                selectBrand("SMACKDOWN"));

        filterNxt.setOnClickListener(v ->
                selectBrand("NXT"));

        selectBrand("ALL");
    }

    private void selectBrand(String brand) {
        selectedBrand = brand;

        filterAll.setSelected(
                brand.equals("ALL")
        );

        filterRaw.setSelected(
                brand.equals("RAW")
        );

        filterSmackdown.setSelected(
                brand.equals("SMACKDOWN")
        );

        filterNxt.setSelected(
                brand.equals("NXT")
        );

        applyFilters();
    }

    private void applyFilters() {

        if (loading || loadFailed) {
            return;
        }

        String keyword = editSearch
                .getText()
                .toString()
                .trim()
                .toLowerCase(Locale.ROOT);

        List<Championship> filtered = new ArrayList<>();

        for (Championship title : allTitles) {

            boolean brandMatch =
                    selectedBrand.equals("ALL")
                            || safeText(title.getBrand())
                            .replaceAll("\\s+", "")
                            .equalsIgnoreCase(selectedBrand);

            boolean searchMatch =
                    title.getTitleName()
                            .toLowerCase(Locale.ROOT)
                            .contains(keyword)

                            || title.getChampionName()
                            .toLowerCase(Locale.ROOT)
                            .contains(keyword);

            if (brandMatch && searchMatch) {

                filtered.add(title);
            }
        }

        // RecyclerView 목록 갱신
        titleAdapter.setTitles(filtered);

        // 챔피언십 개수 표시
        txtTitleCount.setText(
                filtered.size() + "개 챔피언십"
        );

        // 데이터가 없을 경우
        txtTitleEmpty.setText(
                !keyword.isEmpty()
                        ? "검색된 챔피언십이 없습니다."
                        : selectedBrand.equals("ALL")
                        ? "등록된 챔피언십이 없습니다."
                        : selectedBrand + " 소속 챔피언십이 없습니다."
        );

        txtTitleEmpty.setVisibility(
                filtered.isEmpty()
                        ? View.VISIBLE
                        : View.GONE
        );
    }

    private void showTitleHistory(
            Championship championship){
        List<String> history =
                championship.getHistory();

        String[] items;

        if(history == null || history.isEmpty()){
            items = new String[]{
                    "등록된 챔피언 기록이 없습니다."
            };
        }else {
            items = history.toArray(new String[0]);
        }

        new AlertDialog.Builder(this).setTitle(
                championship.getTitleName()
        ).setItems(items, null)
                .setPositiveButton("닫기", null)
                .show();
    }
    private void setupNavigation(){
        findViewById(R.id.nav_home)
                .setOnClickListener(v -> {

                    Intent intent = new Intent(
                            TitleActivity.this,
                            MainActivity.class
                    );

                    intent.addFlags(
                            Intent.FLAG_ACTIVITY_CLEAR_TOP
                                    | Intent.FLAG_ACTIVITY_SINGLE_TOP
                    );

                    startActivity(intent);

                    finish();
                });

        // 선수 메뉴
        setClick(R.id.nav_player, () -> {

            Intent intent = new Intent(
                    TitleActivity.this,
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
                    TitleActivity.this,
                    EventMainActivity.class
            );

            intent.addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
                            | Intent.FLAG_ACTIVITY_SINGLE_TOP
            );

            startActivity(intent);
            finish();
        });

        // 뉴스 메뉴
        setClick(R.id.nav_news, () -> {

            Intent intent = new Intent(
                    TitleActivity.this,
                    NewsActivity.class
            );

            intent.addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
                            | Intent.FLAG_ACTIVITY_SINGLE_TOP
            );

            startActivity(intent);
        });

        findViewById(R.id.nav_title)
                .setOnClickListener(v ->
                        recyclerTitles.scrollToPosition(0)
                );
    }

    private void  openPage(String activityName){
        try {

            Class<?> target = Class.forName(
                    getPackageName()
                            + "."
                            + activityName
            );

            Intent intent = new Intent(
                    this,
                    target
            );

            startActivity(intent);

        } catch (Exception e) {

            Toast.makeText(

                    this,

                    "페이지 연결을 확인해 주세요.",

                    Toast.LENGTH_SHORT

            ).show();
        }
    }

    private  String readText(DataSnapshot snapshot,
                             String key,
                             String defaultValue){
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
    private  String safeText(String value){
        return  value == null
                ? "" : value.trim();
    }
    // 오늘 날짜
    private  String getToday(){
        SimpleDateFormat format=
                new SimpleDateFormat(
                        "yyyy-MM-dd",
                        Locale.US
                );
        return  format.format(new Date());
    }

    // 날짜 검증
    private Date parseDate(String value) {
        if (value == null
                || !value.matches("\\d{4}-\\d{2}-\\d{2}")) {

            return null;
        }
        try {
            SimpleDateFormat format =
                    new SimpleDateFormat(
                            "yyyy-MM-dd",
                            Locale.US
                    );
            format.setLenient(false);
            format.setTimeZone(
                    TimeZone.getTimeZone("UTC")
            );
            return  format.parse(value);
        }catch (Exception e){
            return null;
        }
    }

    // 챔피언 보유 기간 계산
    private  long calculateDays(
            String startDate,
            String endDate
    ){
        Date start = parseDate(startDate);
        Date end = parseDate(endDate);
        if(start == null || end == null){
            return  -1;
        }
        long difference=
                end.getTime() - start.getTime();
        if (difference<0){
            return -1;
        }
        return difference / 86400000L;
    }

    // 버튼 클릭 이벤트
    private void setClick(int id, Runnable action) {

        View view = findViewById(id);

        if (view != null) {

            view.setOnClickListener(v -> action.run());
        }
    }
}


