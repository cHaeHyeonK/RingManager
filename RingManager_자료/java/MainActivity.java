package com.example.ringmanager;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import org.jspecify.annotations.Nullable;

public class MainActivity extends AppCompatActivity {

    private TextView navHome;
    private TextView navRoster;
    private TextView navNews;
    private TextView navTitle;
    private TextView navMatch;

    private ImageView imageLogo;
    private ImageView imageProfile;

    private String currentPage = "home";

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars());

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom

                    );
                    return insets;
                });
        initView();

        initListener();

        if (savedInstanceState == null) {
            openPage("home");
        } else {
            currentPage = savedInstanceState.getString("currentPage", "home");

            updateMenuColor(currentPage);
        }


    }

    private void initView() {
        navHome = findViewById(R.id.navHome);
        navRoster = findViewById(R.id.navRoster);
        navNews = findViewById(R.id.navNews);
        navTitle = findViewById(R.id.navTitle);
        navMatch = findViewById(R.id.navMatch);

        imageLogo = findViewById(R.id.imgLogo);
        imageProfile = findViewById(R.id.imgProfile);


    }

    private void initListener() {

            navHome.setOnClickListener(v ->
                    openPage("home")
            );

            navRoster.setOnClickListener(v ->
                    openPage("roster")
            );
            navNews.setOnClickListener(v ->
                    openPage("news")
            );
            navTitle.setOnClickListener(v ->
                    openPage("title")
            );

            navMatch.setOnClickListener(v ->
                openPage("match"));

            imageProfile.setOnClickListener(v ->
                    openPage("profile")
            );
            imageLogo.setOnClickListener(v ->
                    openPage("home")
            );

    }
    public  void openPage(String page){
        Fragment fragment;

        switch (page){
            case "roster":
                fragment = new RosterFragment();
                break;

            case "news":
                fragment = new NewsFragment();
                break;
            case "title":
                fragment =new TitleFragment();
                break;

            case "match":
                fragment= new MatchFragment();
                break;

            case "profile":
                fragment = new ProfileFragment();

            case "home":
            default:
                page = "home";
                fragment = new HomeFragment();

        }

        currentPage =page;

        loadFragment(fragment);

        updateMenuColor(page);
    }
    //Fragment 화면 전환
    private void loadFragment(Fragment fragment){
        getSupportFragmentManager().
                beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }


    //하단 메뉴 색상 변경
    private  void updateMenuColor(String page){
        int normalColor = Color.parseColor("#9CA3AF");
        int selectedColor = Color.parseColor("#E31B23");

        navHome.setTextColor(normalColor);
        navRoster.setTextColor(normalColor);
        navNews.setTextColor(normalColor);
        navTitle.setTextColor(normalColor);
        navMatch.setTextColor(normalColor);

        switch (page){
            case "home":
                navHome.setTextColor(selectedColor);
                break;

            case "roster":
                navRoster.setTextColor(selectedColor);
                break;

            case "news":
                navNews.setTextColor(selectedColor);
                break;
            case "title":
                navTitle.setTextColor(selectedColor);
                break;

            case "match":
                navMatch.setTextColor(selectedColor);
                break;

        }

    }

    protected void onSaveInstanceState(Bundle outState) {

        outState.putString("currentPage", currentPage);

        super.onSaveInstanceState(outState);
    }

}