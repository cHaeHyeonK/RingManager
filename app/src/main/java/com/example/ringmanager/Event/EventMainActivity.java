package com.example.ringmanager.Event;


import android.content.Intent;

import com.example.ringmanager.MainActivity;
import com.example.ringmanager.Player.PlayerActivity;
import com.example.ringmanager.title.TitleActivity;
import com.example.ringmanager.News.NewsActivity;
import com.example.ringmanager.util.ProfileNavigator;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ringmanager.R;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;

public class EventMainActivity extends AppCompatActivity {

    private RecyclerView eventRecyclerView;
    private EventAdapter eventAdapter;

    private ArrayList<EventListItem> eventList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_event_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setupNavigation(); // 추가


        eventRecyclerView = findViewById(R.id.event_rv);
        eventRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        //db 값 받아오기
        FirebaseDatabase.getInstance().getReference("events").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                eventList = new ArrayList<>();

                for(DataSnapshot data : snapshot.getChildren()) {
                    EventListItem item = data.getValue(EventListItem.class);
                    if(item != null) {
                        item.setId(data.getKey());
                        eventList.add(item);
                    }
                }

                //값 세팅 끝나면 adapter 설정
                eventAdapter = new EventAdapter(eventList, getBaseContext());
                eventRecyclerView.setAdapter(eventAdapter);
            }

            //오류 날 경우
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e("FIREBASE", error.getMessage());
            }
        });

    }
    // 하단 네비게이션
    private void setupNavigation() {

        // 선수 메뉴
        setClick(R.id.nav_player, () ->
                openPage(PlayerActivity.class));

        // 이벤트 메뉴 (현재 화면)
        setClick(R.id.nav_event, () -> {});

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
                EventMainActivity.this,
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