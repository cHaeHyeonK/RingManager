package com.example.ringmanager.User;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.ringmanager.R;
import com.example.ringmanager.User.LoginActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ProfileActivity extends AppCompatActivity {

    private TextView txtNickname;
    private TextView txtEmail;
    private TextView txtRole;
    private TextView txtCreatedAt;

    private FirebaseAuth auth;

    private DatabaseReference userRef;
    private ValueEventListener userListener;

    private static final String DB_URL =
            "https://ringmanager-default-rtdb.asia-southeast1.firebasedatabase.app";

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        auth = FirebaseAuth.getInstance();

        txtNickname = findViewById(R.id.txtNickname);
        txtEmail = findViewById(R.id.txtEmail);
        txtRole = findViewById(R.id.txtRole);
        txtCreatedAt = findViewById(R.id.txtCreatedAt);

        findViewById(R.id.btnBack)
                .setOnClickListener(v -> finish());

        findViewById(R.id.btnLogout)
                .setOnClickListener(v -> logout());

        loadUserProfile();
    }

    private void loadUserProfile() {

        FirebaseUser currentUser =
                auth.getCurrentUser();

        if (currentUser == null) {

            openLogin();
            return;
        }

        // 현재 로그인한 사용자의 UID
        String uid = currentUser.getUid();

        txtEmail.setText(currentUser.getEmail());

        userRef = FirebaseDatabase
                .getInstance(DB_URL)
                .getReference("users")
                .child(uid);

        userListener = new ValueEventListener() {

            @Override
            public void onDataChange(DataSnapshot snapshot) {

                User user = snapshot.getValue(User.class);

                if (user != null) {

                    txtNickname.setText(user.nickname);

                    txtEmail.setText(user.email);

                    if ("admin".equals(user.role)) {

                        txtRole.setText("관리자");

                    } else {

                        txtRole.setText("일반 사용자");
                    }

                    SimpleDateFormat sdf =
                            new SimpleDateFormat(
                                    "yyyy.MM.dd",
                                    Locale.KOREA
                            );

                    txtCreatedAt.setText(
                            user.createdAt > 0
                                    ? sdf.format(new Date(user.createdAt))
                                    : "가입일 정보 없음"
                    );

                } else {

                    txtNickname.setText("프로필 정보 없음");

                    Toast.makeText(
                            ProfileActivity.this,
                            "사용자 정보가 등록되지 않았습니다.",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {

                Toast.makeText(
                        ProfileActivity.this,
                        error.getMessage(),
                        Toast.LENGTH_SHORT
                ).show();
            }
        };

        userRef.addValueEventListener(userListener);
    }

    private void logout() {

        removeUserListener();

        auth.signOut();

        Toast.makeText(this,
                "로그아웃 되었습니다.",
                Toast.LENGTH_SHORT).show();

        openLogin();
    }

    private void openLogin() {

        Intent intent = new Intent(
                ProfileActivity.this,
                LoginActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }

    private void removeUserListener() {

        if (userRef != null && userListener != null) {

            userRef.removeEventListener(userListener);
            userListener = null;
        }
    }

    @Override
    protected void onDestroy() {

        removeUserListener();

        super.onDestroy();
    }
}