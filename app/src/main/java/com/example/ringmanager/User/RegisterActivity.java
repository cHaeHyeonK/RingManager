package com.example.ringmanager.User;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.ringmanager.R;
import com.example.ringmanager.User.LoginActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private EditText etNickname;
    private EditText etEmail;
    private EditText etPassword;
    private EditText etPasswordConfirm;

    private FirebaseAuth auth;
    private FirebaseDatabase database;

    private static final String DB_URL =
            "https://ringmanager-default-rtdb.asia-southeast1.firebasedatabase.app";

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        auth = FirebaseAuth.getInstance();

        database = FirebaseDatabase.getInstance(DB_URL);

        etNickname = findViewById(R.id.etNickname);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etPasswordConfirm =
                findViewById(R.id.etPasswordConfirm);

        findViewById(R.id.btnRegister)
                .setOnClickListener(v -> registerUser());

        findViewById(R.id.btnGoLogin)
                .setOnClickListener(v -> finish());
    }

    private void registerUser() {

        String nickname =
                etNickname.getText().toString().trim();

        String email =
                etEmail.getText().toString().trim();

        String password =
                etPassword.getText().toString();

        String confirm =
                etPasswordConfirm.getText().toString();

        if (nickname.isEmpty() || email.isEmpty()
                || password.isEmpty()) {

            showMessage("모든 정보를 입력하세요.");
            return;
        }

        if (password.length() < 6) {

            showMessage("비밀번호는 6자 이상 입력하세요.");
            return;
        }

        if (!password.equals(confirm)) {

            showMessage("비밀번호가 일치하지 않습니다.");
            return;
        }

        findViewById(R.id.btnRegister).setEnabled(false);

        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {

                    if (task.isSuccessful()
                            && auth.getCurrentUser() != null) {

                        String uid =
                                auth.getCurrentUser().getUid();

                        Map<String, Object> user =
                                new HashMap<>();

                        user.put("nickname", nickname);
                        user.put("email", email);
                        user.put("role", "user");
                        user.put("createdAt",
                                ServerValue.TIMESTAMP);

                        database.getReference("users")
                                .child(uid)
                                .setValue(user)
                                .addOnSuccessListener(unused -> {

                                    showMessage("회원가입 완료");

                                    auth.signOut();

                                    Intent intent = new Intent(
                                            RegisterActivity.this,
                                            LoginActivity.class
                                    );

                                    intent.setFlags(
                                            Intent.FLAG_ACTIVITY_NEW_TASK
                                                    | Intent.FLAG_ACTIVITY_CLEAR_TASK
                                    );

                                    startActivity(intent);
                                    finish();

                                })
                                .addOnFailureListener(e -> {

                                    findViewById(R.id.btnRegister)
                                            .setEnabled(true);

                                    auth.signOut();

                                    showMessage(
                                            "계정은 생성됐지만 프로필 저장 실패: "
                                                    + e.getMessage()
                                    );
                                });

                    } else {

                        findViewById(R.id.btnRegister)
                                .setEnabled(true);

                        showMessage("회원가입 실패: "
                                + (task.getException() != null
                                ? task.getException().getMessage()
                                : "알 수 없는 오류"));
                    }
                });
    }

    private void showMessage(String message) {

        Toast.makeText(this, message,
                Toast.LENGTH_SHORT).show();
    }
}