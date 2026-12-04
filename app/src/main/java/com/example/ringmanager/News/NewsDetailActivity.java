package com.example.ringmanager.News;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;

import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

import com.example.ringmanager.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.DocumentSnapshot;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;


public class NewsDetailActivity extends AppCompatActivity {
    // ========================================
    // 1. 화면 UI 변수
    // ========================================

    private TextView txtTitle;
    private TextView txtAuthor;
    private TextView txtDate;
    private TextView txtContent;
    private TextView txtCommentCount;

    private ImageView newsImage;

    private EditText editComment;

    private View btnAddComment;
    private View btnOriginalNews;

    private LinearLayout tagContainer;
    private LinearLayout commentContainer;

    // ========================================
    // 2. 뉴스 데이터
    // ========================================

    private String title;
    private String author;
    private String content;
    private String tags;
    private String source;
    private String url;
    private String imageUrl;
    private String publishedAt;
    private String fullContent;
    private String storyId;

    private boolean isStory;

    private String newsId;

    // ========================================
    // 3. Firebase 변수
    // ========================================

    private FirebaseAuth auth;

    private FirebaseFirestore db;

    private CollectionReference commentsRef;

    private ListenerRegistration listener;

    private boolean screenActive = false;
    private boolean submitting = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_news_detail);

        // XML 연결
        initViews();

        // NewsAdapter에서 전달한 데이터
        receiveNewsData();

        // 상세 페이지 출력
        showDetail();

        // 태그 출력
        showTags();

        // Firebase 연결
        auth = FirebaseAuth.getInstance();

        db = FirebaseFirestore.getInstance();

        // 게시글 고유 ID 생성
        String key;

        if (isStory) {

            key = "story:" + (
                    storyId.isEmpty()
                            ? title
                            : storyId
            );

        } else {

            key = "news:" + (
                    url.isEmpty()
                            ? title
                            : url
            );
        }

        newsId = createNewsId(key);

        // 댓글 저장 위치
        commentsRef = db.collection("news_comments")
                .document(newsId)
                .collection("comments");

        btnAddComment.setEnabled(false);

        // 뒤로 가기
        findViewById(R.id.btn_back)
                .setOnClickListener(v -> finish());

        // 뉴스 공유
        findViewById(R.id.btn_share)
                .setOnClickListener(v -> shareNews());

        // 원본 기사 보기
        btnOriginalNews.setOnClickListener(
                v -> openOriginalNews()
        );

        // 댓글 등록
        btnAddComment.setOnClickListener(
                v -> addComment()
        );
    }

    // ========================================
    // 4. XML 화면 연결
    // ========================================

    private void initViews() {

        txtTitle =
                findViewById(R.id.txt_detail_title);

        txtAuthor =
                findViewById(R.id.txt_detail_author);

        txtDate =
                findViewById(R.id.txt_detail_date);

        txtContent =
                findViewById(R.id.txt_detail_content);

        newsImage =
                findViewById(R.id.img_news);

        tagContainer =
                findViewById(R.id.detail_tag_container);

        commentContainer =
                findViewById(R.id.comment_container);

        txtCommentCount =
                findViewById(R.id.txt_comment_count);

        editComment =
                findViewById(R.id.edit_comment);

        btnAddComment =
                findViewById(R.id.btn_add_comment);

        btnOriginalNews =
                findViewById(R.id.btn_original_news);
    }

    // ========================================
    // 5. NewsAdapter 데이터 받기
    // ========================================

    private void receiveNewsData() {

        title = getExtra("title");

        author = getExtra("author");

        content = getExtra("content");

        tags = getExtra("tags");

        source = getExtra("source");

        url = getExtra("url");

        imageUrl = getExtra("imageUrl");

        publishedAt = getExtra("publishedAt");

        fullContent = getExtra("fullContent");

        storyId = getExtra("storyId");

        isStory = getIntent()
                .getBooleanExtra("isStory", false);
    }

    // null 데이터 방지
    private String getExtra(String key) {

        String value =
                getIntent().getStringExtra(key);

        return value == null ? "" : value;
    }

    // ========================================
    // 6. 뉴스 상세 내용 출력
    // ========================================

    private void showDetail() {

        // 제목
        txtTitle.setText(title);

        // 작성자 및 언론사
        if (isStory || source.isEmpty()) {

            txtAuthor.setText(author);

        } else {

            txtAuthor.setText(
                    source + " · " + author
            );
        }

        // 작성 날짜
        if (publishedAt.isEmpty()) {

            txtDate.setVisibility(View.GONE);

        } else {

            txtDate.setText(
                    publishedAt.replace("T", " ")
                            .replace("Z", " UTC")
            );

            txtDate.setVisibility(View.VISIBLE);
        }

        // 상세 본문
        String detailContent = content;

        if (!fullContent.isEmpty()
                && !fullContent.equals(content)) {

            detailContent += "\n\n" + fullContent;
        }

        if (detailContent.trim().isEmpty()) {

            detailContent =
                    "기사 내용이 제공되지 않았습니다.";
        }

        txtContent.setText(detailContent);

        // 뉴스 이미지 출력
        if (!isStory && isWebUrl(imageUrl)) {

            newsImage.setVisibility(View.VISIBLE);

            Glide.with(this)

                    .load(imageUrl)

                    .placeholder(
                            android.R.drawable.ic_menu_gallery
                    )

                    .error(
                            android.R.drawable.ic_menu_gallery
                    )

                    .centerCrop()

                    .into(newsImage);

        } else {

            newsImage.setVisibility(View.GONE);
        }

        // 스토리라인은 원본 기사 버튼 숨기기
        if (isStory || !isWebUrl(url)) {

            btnOriginalNews.setVisibility(View.GONE);

        } else {

            btnOriginalNews.setVisibility(View.VISIBLE);
        }
    }

    // ========================================
    // 7. 보라색 태그 출력
    // ========================================

    private void showTags() {

        tagContainer.removeAllViews();

        if (tags.isEmpty()) {

            return;
        }

        for (String tag : tags.split(",")) {

            if (tag.trim().isEmpty()) {
                continue;
            }

            TextView tagView = new TextView(this);

            tagView.setText(tag.trim());

            tagView.setTextSize(12);

            tagView.setTextColor(
                    Color.parseColor("#D4C8F5")
            );

            tagView.setBackgroundResource(
                    R.drawable.bg_news_tag
            );

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.WRAP_CONTENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            params.setMarginEnd(dp(6));

            tagView.setLayoutParams(params);

            tagContainer.addView(tagView);
        }
    }

    // ========================================
    // 8. Firebase 익명 로그인
    // ========================================

    private void loginUser() {

        FirebaseUser user =
                auth.getCurrentUser();

        // 이미 로그인되어 있는 경우
        if (user != null) {

            if (screenActive) {

                btnAddComment.setEnabled(!submitting);

                loadComments();
            }

            return;
        }

        // 익명 로그인
        auth.signInAnonymously()

                .addOnSuccessListener(result -> {

                    if (!screenActive || isDestroyed()) {
                        return;
                    }

                    btnAddComment.setEnabled(true);

                    loadComments();
                })

                .addOnFailureListener(e -> {

                    if (!screenActive || isDestroyed()) {
                        return;
                    }

                    showMessage(
                            "Firebase 로그인 실패 : "
                                    + e.getMessage()
                    );
                });
    }

    // ========================================
    // 9. 실시간 댓글 조회
    // ========================================

    private void loadComments() {

        // 기존 리스너 제거
        if (listener != null) {

            listener.remove();
        }

        listener = commentsRef

                .orderBy(
                        "createdAt",
                        Query.Direction.ASCENDING
                )

                .addSnapshotListener((snapshot, error) -> {

                    if (!screenActive || isDestroyed()) {
                        return;
                    }

                    if (error != null) {

                        showMessage(
                                "댓글 조회 실패 : "
                                        + error.getMessage()
                        );

                        return;
                    }

                    if (snapshot == null) {

                        return;
                    }

                    // 기존 댓글 제거
                    commentContainer.removeAllViews();

                    // 댓글 개수 출력
                    txtCommentCount.setText(
                            "댓글 " + snapshot.size() + "개"
                    );

                    // 댓글이 없는 경우
                    if (snapshot.isEmpty()) {

                        TextView emptyView =
                                new TextView(this);

                        emptyView.setText(
                                "첫 번째 댓글을 작성해 보세요."
                        );

                        emptyView.setTextColor(
                                Color.parseColor("#BFC5E7")
                        );

                        emptyView.setPadding(
                                dp(12),
                                dp(15),
                                dp(12),
                                dp(15)
                        );

                        commentContainer.addView(emptyView);

                        return;
                    }

                    // 댓글 목록 출력
                    for (DocumentSnapshot document :
                            snapshot.getDocuments()) {

                        Comment comment =
                                document.toObject(
                                        Comment.class
                                );

                        if (comment != null) {

                            addCommentView(
                                    document.getId(),
                                    comment
                            );
                        }
                    }
                });
    }

    // ========================================
    // 10. 댓글 카드 출력
    // ========================================

    private void addCommentView(
            String commentId,
            Comment comment) {

        View view = getLayoutInflater()

                .inflate(
                        R.layout.item_comment,
                        commentContainer,
                        false
                );

        TextView commentAuthor =
                view.findViewById(
                        R.id.txt_comment_author
                );

        TextView commentContent =
                view.findViewById(
                        R.id.txt_comment_content
                );

        TextView commentDate =
                view.findViewById(
                        R.id.txt_comment_date
                );

        View btnDelete =
                view.findViewById(
                        R.id.btn_delete_comment
                );

        // 작성자 출력
        commentAuthor.setText(
                comment.getAuthor()
        );

        // 댓글 내용 출력
        commentContent.setText(
                comment.getContent()
        );

        // 작성 날짜 출력
        if (comment.getCreatedAt() != null) {

            java.text.SimpleDateFormat format =
                    new java.text.SimpleDateFormat(
                            "yyyy.MM.dd HH:mm",
                            java.util.Locale.KOREA
                    );

            commentDate.setText(
                    format.format(
                            comment.getCreatedAt().toDate()
                    )
            );

        } else {

            commentDate.setText("등록 중...");
        }

        FirebaseUser user =
                auth.getCurrentUser();

        // 본인 댓글만 삭제 버튼 표시
        if (user != null
                && user.getUid().equals(
                comment.getUserId()
        )) {

            btnDelete.setVisibility(View.VISIBLE);

            btnDelete.setOnClickListener(v ->
                    deleteComment(commentId)
            );

        } else {

            btnDelete.setVisibility(View.GONE);
        }

        commentContainer.addView(view);
    }

    // ========================================
    // 11. 댓글 등록
    // ========================================

    private void addComment() {

        if (submitting) {
            return;
        }

        String text = editComment

                .getText()

                .toString()

                .trim();

        if (text.isEmpty()) {

            showMessage("댓글을 입력하세요.");

            return;
        }

        if (text.length() > 500) {

            showMessage(
                    "댓글은 500자까지 작성할 수 있습니다."
            );

            return;
        }

        FirebaseUser user =
                auth.getCurrentUser();

        if (user == null) {

            showMessage(
                    "로그인 후 댓글을 작성할 수 있습니다."
            );

            loginUser();

            return;
        }

        String userId = user.getUid();

        // 익명 사용자 닉네임 생성
        String nickname = "RingFan_"
                + userId.substring(
                0,
                Math.min(5, userId.length())
        );

        // 댓글 객체 생성
        Comment comment = new Comment(

                userId,

                nickname,

                text
        );

        // 중복 등록 방지
        submitting = true;

        btnAddComment.setEnabled(false);

        // Firestore에 댓글 저장
        commentsRef.add(comment)

                .addOnSuccessListener(document -> {

                    submitting = false;

                    if (isDestroyed()) {
                        return;
                    }

                    btnAddComment.setEnabled(
                            screenActive
                    );

                    if (editComment.getText()
                            .toString().trim().equals(text)) {

                        editComment.setText("");
                    }

                    showMessage(
                            "댓글이 등록되었습니다."
                    );
                })

                .addOnFailureListener(e -> {

                    submitting = false;

                    if (isDestroyed()) {
                        return;
                    }

                    btnAddComment.setEnabled(
                            screenActive
                    );

                    showMessage(
                            "댓글 등록 실패 : "
                                    + e.getMessage()
                    );
                });
    }

    // ========================================
    // 12. 댓글 삭제
    // ========================================

    private void deleteComment(String commentId) {

        new androidx.appcompat.app.AlertDialog.Builder(this)

                .setTitle("댓글 삭제")

                .setMessage(
                        "작성한 댓글을 삭제하시겠습니까?"
                )

                .setNegativeButton("취소", null)

                .setPositiveButton("삭제", (dialog, which) -> {

                    commentsRef.document(commentId)

                            .delete()

                            .addOnSuccessListener(unused -> {

                                showMessage(
                                        "댓글이 삭제되었습니다."
                                );
                            })

                            .addOnFailureListener(e -> {

                                showMessage(
                                        "댓글 삭제 실패 : "
                                                + e.getMessage()
                                );
                            });
                })

                .show();
    }

    // ========================================
    // 13. 원본 뉴스 기사 보기
    // ========================================

    private void openOriginalNews() {

        if (!isWebUrl(url)) {

            showMessage(
                    "원본 기사 주소가 없습니다."
            );

            return;
        }

        try {

            Intent intent = new Intent(

                    Intent.ACTION_VIEW,

                    Uri.parse(url)
            );

            startActivity(intent);

        } catch (Exception e) {

            showMessage(
                    "기사를 열 수 없습니다."
            );
        }
    }

    private boolean isWebUrl(String value) {

        if (value == null || value.isEmpty()) {

            return false;
        }

        Uri uri = Uri.parse(value);

        String scheme = uri.getScheme();

        return uri.getHost() != null
                && ("https".equalsIgnoreCase(scheme)
                || "http".equalsIgnoreCase(scheme));
    }

    // ========================================
    // 14. 뉴스 공유
    // ========================================

    private void shareNews() {

        String shareText =
                title + "\n\n" + content;

        if (isWebUrl(url)) {

            shareText += "\n\n" + url;
        }

        Intent intent =
                new Intent(Intent.ACTION_SEND);

        intent.setType("text/plain");

        intent.putExtra(
                Intent.EXTRA_TEXT,
                shareText
        );

        startActivity(
                Intent.createChooser(
                        intent,
                        "뉴스 공유"
                )
        );
    }

    // ========================================
    // 15. 게시글 고유 ID 생성
    // ========================================

    private String createNewsId(String value) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    value.getBytes(
                            StandardCharsets.UTF_8
                    )
            );

            StringBuilder result =
                    new StringBuilder();

            for (byte b : hash) {

                result.append(
                        String.format(
                                java.util.Locale.ROOT,
                                "%02x",
                                b & 0xff
                        )
                );
            }

            return result.toString();

        } catch (Exception e) {

            throw new IllegalStateException(
                    "게시글 ID 생성 실패",
                    e
            );
        }
    }

    // ========================================
    // 16. dp 크기 변환
    // ========================================

    private int dp(int value) {

        return Math.round(
                value * getResources()
                        .getDisplayMetrics().density
        );
    }

    // ========================================
    // 17. Toast 메시지
    // ========================================

    private void showMessage(String message) {

        if (!isDestroyed()) {

            Toast.makeText(

                    this,

                    message,

                    Toast.LENGTH_SHORT

            ).show();
        }
    }

    // ========================================
    // 18. 화면 시작
    // ========================================

    @Override
    protected void onStart() {

        super.onStart();

        screenActive = true;

        loginUser();
    }

    // ========================================
    // 19. 화면 종료 시 리스너 해제
    // ========================================

    @Override
    protected void onStop() {

        screenActive = false;

        if (listener != null) {

            listener.remove();

            listener = null;
        }

        super.onStop();
    }
}