package com.example.ringmanager.util;

import android.app.Activity;
import android.content.Intent;
import android.view.View;
import android.util.Log;

import com.example.ringmanager.R;
import com.example.ringmanager.User.LoginActivity;
import com.example.ringmanager.User.ProfileActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public final class ProfileNavigator {

    private ProfileNavigator() {
    }

    // 프로필 버튼 연결
    public static void bind(Activity activity) {

        View profileButton =
                activity.findViewById(R.id.btn_profile);

        if (profileButton == null) {

            Log.w(
                    "ProfileNavigator",
                    "btn_profile을 찾을 수 없습니다: "
                            + activity.getClass().getSimpleName()
            );

            return;
        }

        profileButton.setClickable(true);
        profileButton.setFocusable(true);

        profileButton.setOnClickListener(v ->
                openProfile(activity)
        );
    }

    // 로그인 상태 확인 및 화면 이동
    public static void openProfile(Activity activity) {

        FirebaseUser currentUser =
                FirebaseAuth.getInstance().getCurrentUser();

        Class<?> target;

        if (currentUser == null) {

            // 로그인하지 않은 사용자
            target = LoginActivity.class;

        } else {

            // 로그인한 사용자
            target = ProfileActivity.class;
        }

        // 이미 해당 화면이면 이동하지 않음
        if (activity.getClass().equals(target)) {
            return;
        }

        Intent intent = new Intent(activity, target);

        // Activity 중복 생성 방지
        intent.addFlags(
                Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP
        );

        activity.startActivity(intent);
    }
}
