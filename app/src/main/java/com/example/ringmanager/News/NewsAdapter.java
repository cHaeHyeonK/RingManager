package com.example.ringmanager.News;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.ringmanager.R;

import java.util.List;
import java.util.Locale;

public class NewsAdapter {
    private final Context context;

    private final LinearLayout container;

    // 생성자
    public NewsAdapter(
            Context context,
            LinearLayout container) {

        this.context = context;
        this.container = container;
    }

    // ========================================
    // 1. 뉴스 목록 및 검색 기능
    // ========================================

    public int showNews(
            List<NewsArticle> articles,
            String keyword) {

        // 기존 뉴스 카드 제거
        container.removeAllViews();

        int count = 0;

        String search =
                keyword.toLowerCase(Locale.ROOT);

        for (NewsArticle article : articles) {

            String text = (
                    article.getTitle() + " "
                            + article.getAuthor() + " "
                            + article.getDescription() + " "
                            + article.getTags()
            ).toLowerCase(Locale.ROOT);

            // 검색어가 포함된 뉴스 출력
            if (text.contains(search)) {

                addCard(article);

                count++;
            }
        }

        return count;
    }

    // ========================================
    // 2. 뉴스 카드 생성
    // ========================================

    private void addCard(NewsArticle article) {

        View view = LayoutInflater.from(context)
                .inflate(
                        R.layout.item_news,
                        container,
                        false
                );

        // XML 연결
        TextView title =
                view.findViewById(
                        R.id.txt_news_title
                );

        TextView author =
                view.findViewById(
                        R.id.txt_news_author
                );

        TextView content =
                view.findViewById(
                        R.id.txt_news_content
                );

        LinearLayout tagContainer =
                view.findViewById(
                        R.id.tag_container
                );

        // 뉴스 제목
        title.setText(article.getTitle());

        // 작성자 및 언론사
        author.setText(
                article.isStory
                        ? article.getAuthor()
                        : article.getSource()
                          + " · "
                          + article.getAuthor()
        );

        // 뉴스 내용
        content.setText(
                article.getDescription()
        );

        // ========================================
        // 3. 보라색 태그 생성
        // ========================================

        for (String tag : article.getTags().split(",")) {

            TextView tagView = new TextView(context);

            // 태그 이름
            tagView.setText(tag.trim());

            // 글자 크기
            tagView.setTextSize(11);

            // 글자 색상
            tagView.setTextColor(
                    Color.parseColor("#D4C8F5")
            );

            // 보라색 배경
            tagView.setBackgroundResource(
                    R.drawable.bg_news_tag
            );

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            // 태그 사이 간격
            params.setMarginEnd(dp(5));

            tagView.setLayoutParams(params);

            // 태그 추가
            tagContainer.addView(tagView);
        }

        // ========================================
        // 4. 뉴스 카드 클릭
        // ========================================

        view.setOnClickListener(v -> {

            Intent intent = new Intent(
                    context,
                    NewsDetailActivity.class
            );

            // 뉴스 제목
            intent.putExtra(
                    "title",
                    article.getTitle()
            );

            // 작성자
            intent.putExtra(
                    "author",
                    article.getAuthor()
            );

            // 뉴스 요약
            intent.putExtra(
                    "content",
                    article.getDescription()
            );

            // 태그
            intent.putExtra(
                    "tags",
                    article.getTags()
            );

            // 언론사
            intent.putExtra(
                    "source",
                    article.getSource()
            );

            // 원본 기사 주소
            intent.putExtra(
                    "url",
                    article.url
            );

            // 뉴스 이미지 주소
            intent.putExtra(
                    "imageUrl",
                    article.urlToImage
            );

            // 뉴스 작성 날짜
            intent.putExtra(
                    "publishedAt",
                    article.publishedAt
            );

            // API 본문 일부
            intent.putExtra(
                    "fullContent",
                    article.content
            );

            // 스토리라인 여부
            intent.putExtra(
                    "isStory",
                    article.isStory
            );

            // 스토리라인 고유 ID
            intent.putExtra(
                    "storyId",
                    article.storyId
            );

            // 상세 페이지 이동
            context.startActivity(intent);
        });

        // 뉴스 카드 화면에 추가
        container.addView(view);
    }

    // ========================================
    // 5. dp 크기 변환
    // ========================================

    private int dp(int value) {

        return Math.round(
                value * context.getResources()
                        .getDisplayMetrics().density
        );
    }
}
