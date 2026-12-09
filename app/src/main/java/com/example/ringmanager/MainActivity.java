package com.example.ringmanager;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.ringmanager.title.TitleActivity;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private DatabaseReference database;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        // Firebase 연결
        database = FirebaseDatabase.getInstance().getReference();
        // 프로필 버튼
        setupProfile();
        // 하단 메뉴
        setupNavigation();
        // 전체 보기 버튼
        setupMoreButtons();

    }

    @Override
    protected void onStart() {
        super.onStart();
        // Firebase 홈 데이터 불러오기
        loadHomeData();
    }

    // =========================
    // 프로필 버튼
    // =========================

    private void setupProfile(){
        bindClick("btn_profile", () ->
                openPage("Profile.ProfileActivity",
                        "ProfileActivity"));
    }
    // =========================
    // 하단 네비게이션
    // =========================

    private  void setupNavigation(){
        //선수
        bindClick("nav_player", () -> openPage( "Player.PlayerActivity",
                "PlayerActivity"));

        // 이벤트
        bindClick("nav_event", () ->
                openPage(
                        "Event.EventActivity",
                        "EventActivity"));

        // 홈
        bindClick("nav_home", () ->
                loadHomeData()
        );

        // 타이틀
        bindClick("nav_title", () -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    TitleActivity.class);
            startActivity(intent);
        });

        // 뉴스
        bindClick("nav_news", () ->
                openPage(
                        "News.NewsActivity",
                        "NewsActivity"));
    }

    // =========================
    // 전체 보기 버튼
    // =========================


    private void setupMoreButtons(){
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
                        "PlayerActivity"));

        // 타이틀 전체 보기
        bindClick("btn_all_titles", () -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    TitleActivity.class);

            startActivity(intent);
        });

        // 이벤트 전체 보기
        bindClick("btn_all_events", () ->
                openPage(
                        "Event.EventActivity",
                        "EventActivity"
                ));
    }

    // =========================
    // Firebase 데이터 불러오기
    // =========================
    private void loadHomeData(){
        Tasks.whenAllSuccess(
                database.child("players").get(),
                database.child("titles").get(),
                database.child("champions").get()
        ).addOnSuccessListener(this, results -> {
            DataSnapshot players=(DataSnapshot) results.get(0);
            DataSnapshot titles=(DataSnapshot) results.get(1);
            DataSnapshot champions=(DataSnapshot) results.get(2);
            showPlayers(players);
            showTitles(players,titles,champions);
        }).addOnFailureListener(this, e ->{
            Toast.makeText(MainActivity.this, "Firebase 조회 실패 : " + e.getMessage(), Toast.LENGTH_LONG)
                    .show();
        });
    }
    // =========================
    // 선수 정보 출력
    // =========================
    private  void showPlayers(DataSnapshot players){
        for(int i=1; i<= 3; i++){
            setText("txt_player_name_" + i, "");
            setText("txt_player_brand_" + i, "");
        }
        int index = 1;
        for(DataSnapshot player: players.getChildren()){
            if(index > 3){
                break;
            }
            String name = readText(player,"ringName","이름없음");
            String brand = readText(player,"brand","WWE");
            setText("txt_player_name_" + index, name);
            setText("txt_player_brand_" + index, brand);
            index++;
        }
    }

    // =========================
    // 타이틀 정보 출력
    // =========================
    private void showTitles(DataSnapshot players,DataSnapshot titles, DataSnapshot champions){
        for(int i =1; i<=2; i++){
            setText("txt_title_name_" + i, "");
            setText("txt_champion_name_" + i, "");
        }
        int index =1;

        String today = new SimpleDateFormat(
                "yyyy-MM-dd",
                Locale.US
        ).format(new Date());
        for(DataSnapshot title:titles.getChildren()){
            if(index >2){
                break;
            }
            String titleId = title.getKey();
            if(titleId == null){
                continue;
            }
            String titleName = readText(title, "title", "타이틀 정보 없음");
            String championName = "챔피언 기록 없음";
            String  latestWonDate = "";

            // 현재 챔피언 찾기
            for(DataSnapshot champion : champions.getChildren()){
                String recordTitleId = readText(champion, "titleId", "");
                if (!titleId.equals(recordTitleId)){continue;}
                String wonDate = readText(champion,"wonDate", "");
                String lostDate = readText(champion,"lostDate", "");
                boolean isCurrent = !wonDate.isEmpty() && wonDate.compareTo(today) <=0
                        &&(lostDate.isEmpty()||lostDate.compareTo(today)>0);
                if(isCurrent && wonDate.compareTo(latestWonDate)>0){
                    String playerId = readText(champion,"playerId", "");
                    if(playerId.isEmpty()){continue;}
                    championName = readText(players.child(playerId),"ringname","선수정보없음");
                    latestWonDate = wonDate;
                }
            }
            setText("txt_title_name_" + index, titleName);
            setText("txt_champion_name_" + index, championName);
            index++;
        }
    }
    // =========================
    // Firebase 문자열 가져오기
    // =========================

    private String readText(DataSnapshot snapshot, String key, String defaultValue){
        Object value = snapshot.child(key).getValue();

        if (value == null) {
            return defaultValue;
        }
        String result = String.valueOf(value).trim();
        return result.isEmpty() ? defaultValue : result;
    }
    // =========================
    // XML ID 안전하게 찾기
    // =========================
    @SuppressLint("RestrictedApi")
    private View findView(String idName){
        int id = getResources().getIdentifier(idName,"id",getPackageName());
        if(id==0){ return null;}
        return  findViewById(id);
    }
    // =========================
    // TextView 데이터 출력
    // =========================
    private void setText(String idName, String value){
        View view = findView(idName);
        if (view instanceof TextView){
            ((TextView) view).setText(value);
        }
    }
    // =========================
    // 클릭 이벤트 연결
    // =========================
    private  void bindClick(
            String idName,
            Runnable action){
        View view = findView(idName);
        if(view != null){
            view.setOnClickListener(v -> action.run());
        }
    }

    // =========================
    // 다른 Activity 이동
    // =========================
    private void openPage(String... activityNames){
        for (String activityName : activityNames){
            try {
                Class<?> target = Class.forName("com.example.ringmanager"+ activityName);
                Intent intent = new Intent(MainActivity.this,target);
                startActivity(intent);
                return;
            }catch (ClassNotFoundException | android.content.ActivityNotFoundException e){
                // 다음 Activity 경로 확인
            }
        }
        Toast.makeText(MainActivity.this, "페이지 또는 Manifest 등록을 확인하세요.", Toast.LENGTH_LONG)
                .show();
    }

}