package com.example.ringmanager.Player;

import android.os.Bundle;
import android.util.Log;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ringmanager.R;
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




}