
package com.example.ringmanager.User;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.example.ringmanager.R;
import com.example.ringmanager.util.FirebaseManager;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail;
    private EditText etPassword;

    private Button btnLogin;
    private Button btnRegister;
    private Button btnLogout;

    private TextView tvStatus;

    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_login);

        auth = FirebaseManager.getAuth();

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);

        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);
        btnLogout = findViewById(R.id.btnLogout);

        tvStatus = findViewById(R.id.tvStatus);

        btnLogin.setOnClickListener(v -> loginUser());

        btnRegister.setOnClickListener(v -> {

            startActivity(new Intent(
                    LoginActivity.this,
                    RegisterActivity.class
            ));
        });

        btnLogout.setOnClickListener(v -> {

            auth.signOut();

            showMessage("로그아웃되었습니다.");

            updateScreen();
        });

        findViewById(R.id.tvResetPassword)
                .setOnClickListener(v -> resetPassword());

        findViewById(R.id.btnLoginBack)
                .setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {

        super.onResume();

        updateScreen();
    }

    private void loginUser() {

        String email = etEmail.getText()
                .toString().trim();

        String password = etPassword.getText()
                .toString();

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {

            etEmail.setError("이메일을 확인하세요.");

            return;
        }

        if (password.isEmpty()) {

            etPassword.setError("비밀번호를 입력하세요.");

            return;
        }

        btnLogin.setEnabled(false);

        auth.signInWithEmailAndPassword(email, password)

                .addOnSuccessListener(result -> {

                    btnLogin.setEnabled(true);

                    showMessage("로그인되었습니다.");
                    updateScreen();
                    openProfile();


                })

                .addOnFailureListener(e -> {

                    btnLogin.setEnabled(true);

                    showMessage("로그인 실패: " + e.getMessage());
                });
    }

    private void updateScreen() {

        FirebaseUser user = auth.getCurrentUser();

        boolean loggedIn = user != null && !user.isAnonymous();

        btnLogin.setVisibility(
                loggedIn ? View.GONE : View.VISIBLE
        );

        btnLogout.setVisibility(
                loggedIn ? View.VISIBLE : View.GONE
        );

        etEmail.setEnabled(!loggedIn);
        etPassword.setEnabled(!loggedIn);

        btnRegister.setVisibility(
                loggedIn ? View.GONE : View.VISIBLE
        );

        findViewById(R.id.tvResetPassword)
                .setVisibility(
                        loggedIn ? View.GONE : View.VISIBLE
                );

        if (!loggedIn) {

            tvStatus.setText("로그인이 필요합니다.");

            return;
        }

        tvStatus.setText(user.getEmail());

        FirebaseManager.getUsers()
                .child(user.getUid())
                .get()

                .addOnSuccessListener(snapshot -> {

                    FirebaseUser current = auth.getCurrentUser();

                    if (current == null
                            || !current.getUid().equals(user.getUid())) {

                        return;
                    }

                    User profile = snapshot.getValue(User.class);

                    if (profile != null) {

                        tvStatus.setText(
                                profile.nickname + "님 환영합니다.\n"
                                        + "권한: " + profile.role
                        );

                    } else {

                        tvStatus.setText("사용자 정보 등록이 필요합니다.");

                        btnRegister.setText("사용자 정보 등록");

                        btnRegister.setVisibility(View.VISIBLE);
                    }
                })

                .addOnFailureListener(e -> {

                    showMessage("사용자 정보 조회 실패");
                });
    }

    private void resetPassword() {

        String email = etEmail.getText()
                .toString().trim();

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {

            etEmail.setError("이메일을 먼저 입력하세요.");

            return;
        }

        auth.sendPasswordResetEmail(email)

                .addOnSuccessListener(unused ->
                        showMessage("비밀번호 재설정 메일을 요청했습니다.")
                )

                .addOnFailureListener(e ->
                        showMessage("메일 전송 실패: " + e.getMessage())
                );
    }
    private void openProfile() {

        Intent intent = new Intent(
                LoginActivity.this,
                ProfileActivity.class
        );

        startActivity(intent);
        finish();
    }

    private void showMessage(String message) {

        Toast.makeText(
                this,
                message,
                Toast.LENGTH_LONG
        ).show();
    }
}
