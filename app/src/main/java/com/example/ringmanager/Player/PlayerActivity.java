package com.example.ringmanager.Player;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ringmanager.Event.EventMainActivity;
import com.example.ringmanager.MainActivity;
import com.example.ringmanager.News.NewsActivity;
import com.example.ringmanager.R;
import com.example.ringmanager.title.TitleActivity;
import com.example.ringmanager.util.ProfileNavigator;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class PlayerActivity extends AppCompatActivity {

    private RecyclerView playerRecyclerView;
    private PlayerAdapter playerAdapter;
    private ArrayList<PlayerListItem> playerList;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_player);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setupNavigation();

        playerRecyclerView = findViewById(R.id.player_rv);
        //격자 모양 배치
        playerRecyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        playerList = new ArrayList<>();

        FirebaseDatabase.getInstance().getReference("players").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                //값 받아오기
                for(DataSnapshot data : snapshot.getChildren()) {

                    try {
                        PlayerListItem item = data.getValue(PlayerListItem.class);

                        if(item != null) {
                            item.setId(data.getKey());
                            playerList.add(item);
                        }

                    } catch (Exception e) {
                        Log.e("FIREBASE", "문제 발생한 선수 ID: " + data.getKey());
                        Log.e("FIREBASE", "문제 데이터: " + data.getValue());
                        e.printStackTrace();
                    }

                }

                playerAdapter = new PlayerAdapter(playerList, getBaseContext());
                playerRecyclerView.setAdapter(playerAdapter);


            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("FIREBASE", error.getMessage());
            }
        });
    }

    // 하단 네비게이션
    private void setupNavigation() {

        // 선수 메뉴 (현재 화면)
        setClick(R.id.nav_player, () -> {});

        // 이벤트 메뉴
        setClick(R.id.nav_event, () ->
                openPage(EventMainActivity.class));

        // 홈 메뉴
        setClick(R.id.nav_home, () ->
                openPage(MainActivity.class));

        // 타이틀 메뉴
        setClick(R.id.nav_title, () ->
                openPage(TitleActivity.class));

        // 뉴스 메뉴
        setClick(R.id.nav_news, () ->
                openPage(NewsActivity.class));

        // 프로필 메뉴
        ProfileNavigator.bind(this);
    }

    // 화면 이동 공통 메서드
    private void openPage(Class<?> target) {

        Intent intent = new Intent(
                PlayerActivity.this,
                target
        );

        intent.addFlags(
                Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP
        );

        startActivity(intent);
    }

    // 버튼 클릭 이벤트
    private void setClick(int id, Runnable action) {

        View view = findViewById(id);

        if (view != null) {

            view.setOnClickListener(v -> action.run());
        }
    }




}