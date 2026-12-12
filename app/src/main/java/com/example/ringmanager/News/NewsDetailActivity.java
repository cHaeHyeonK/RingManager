
package com.example.ringmanager.News;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import com.example.ringmanager.R;
import com.example.ringmanager.User.LoginActivity;
import com.example.ringmanager.User.User;
import com.example.ringmanager.util.FirebaseManager;
import com.example.ringmanager.util.NewsIdUtil;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.Query;
import com.google.firebase.database.ServerValue;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

public class NewsDetailActivity extends AppCompatActivity {

    // 뉴스 데이터
    private String title;
    private String author;
    private String source;
    private String content;
    private String url;
    private String imageUrl;
    private String publishedAt;
    private String tags;
    private String newsId;

    // 댓글 화면
    private EditText editComment;

    private TextView btnComment;
    private TextView txtCommentCount;
    private TextView txtCommentStatus;

    private RecyclerView recyclerComments;

    private CommentAdapter commentAdapter;

    // Firebase
    private FirebaseAuth auth;

    private DatabaseReference commentsRef;
    private DatabaseReference profileRef;

    private Query commentsQuery;

    private ChildEventListener commentListener;

    private ValueEventListener profileListener;

    private FirebaseAuth.AuthStateListener authListener;

    private User currentProfile;

    private String profileUid = "";

    private boolean isAdmin = false;
    private boolean isPosting = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_news_detail);

        auth = FirebaseManager.getAuth();

        receiveNewsData();

        initViews();

        displayNews();

        setupButtons();

        setupCommentRecyclerView();

        if (!newsId.isEmpty()) {

            commentsRef =
                    FirebaseManager.getComments(newsId);

            commentsQuery = commentsRef.orderByKey();
        }

        authListener = firebaseAuth -> loadCurrentUser();
    }

    // 1. 뉴스 데이터 받기
    private void receiveNewsData() {

        title = getExtra("title");
        author = getExtra("author");
        source = getExtra("source");
        content = getExtra("content");
        url = getExtra("url");
        imageUrl = getExtra("imageUrl");
        publishedAt = getExtra("publishedAt");
        tags = getExtra("tags");

        newsId = NewsIdUtil.createNewsId(url);
    }

    private String getExtra(String key) {

        String value = getIntent().getStringExtra(key);

        return value == null ? "" : value;
    }

    // 2. XML 연결
    private void initViews() {

        editComment = findViewById(R.id.edit_comment);

        btnComment = findViewById(R.id.btn_comment);

        txtCommentCount =
                findViewById(R.id.txt_comment_count);

        txtCommentStatus =
                findViewById(R.id.txt_comment_status);

        recyclerComments =
                findViewById(R.id.recyclerComments);
    }

    // 3. 뉴스 상세 정보 출력
    private void displayNews() {

        TextView txtTitle =
                findViewById(R.id.detail_title);

        TextView txtAuthor =
                findViewById(R.id.detail_author);

        TextView txtSource =
                findViewById(R.id.detail_source);

        TextView txtDate =
                findViewById(R.id.detail_date);

        TextView txtTags =
                findViewById(R.id.detail_tags);

        TextView txtContent =
                findViewById(R.id.detail_content);

        ImageView newsImage =
                findViewById(R.id.detail_image);

        txtTitle.setText(title);

        txtAuthor.setText(
                author.isEmpty()
                        ? "작성자 정보 없음"
                        : author
        );

        txtSource.setText(
                source.isEmpty()
                        ? "출처 정보 없음"
                        : source
        );

        txtDate.setText(
                publishedAt.isEmpty()
                        ? "작성 날짜 정보 없음"
                        : publishedAt
        );

        txtTags.setText(tags);

        txtContent.setText(
                content.isEmpty()
                        ? "기사 요약이 제공되지 않았습니다.\n"
                        + "원본 기사를 확인하세요."
                        : content
        );

        if (imageUrl.isEmpty()) {

            newsImage.setVisibility(View.GONE);

        } else {

            newsImage.setVisibility(View.VISIBLE);

            Glide.with(this)
                    .load(imageUrl)
                    .centerCrop()
                    .error(android.R.drawable.ic_menu_gallery)
                    .into(newsImage);
        }
    }

    // 4. 버튼 이벤트
    private void setupButtons() {

        findViewById(R.id.btn_back)
                .setOnClickListener(v -> finish());

        findViewById(R.id.btn_original)
                .setOnClickListener(v -> openOriginal());

        findViewById(R.id.btn_share)
                .setOnClickListener(v -> shareNews());

        btnComment.setOnClickListener(
                v -> postComment()
        );
    }

    // 5. 댓글 RecyclerView
    private void setupCommentRecyclerView() {

        recyclerComments.setLayoutManager(
                new LinearLayoutManager(this)
        );

        recyclerComments.setNestedScrollingEnabled(false);

        commentAdapter = new CommentAdapter(
                this::showDeleteDialog
        );

        recyclerComments.setAdapter(commentAdapter);
    }

    // 6. 로그인 및 사용자 권한 확인
    private void loadCurrentUser() {

        removeProfileListener();

        currentProfile = null;

        profileUid = "";

        isAdmin = false;

        FirebaseUser user = auth.getCurrentUser();

        if (user == null || user.isAnonymous()) {

            commentAdapter.setUser("", false);

            editComment.setEnabled(false);

            btnComment.setText("로그인 후 댓글 작성");

            btnComment.setEnabled(commentsRef != null);

            return;
        }

        profileUid = user.getUid();

        commentAdapter.setUser(profileUid, false);

        editComment.setEnabled(false);

        btnComment.setEnabled(false);

        btnComment.setText("사용자 확인 중");

        final String requestedUid = profileUid;

        profileRef = FirebaseManager.getUsers()
                .child(requestedUid);

        profileListener = new ValueEventListener() {

            @Override
            public void onDataChange(
                    @NonNull DataSnapshot snapshot) {

                FirebaseUser current = auth.getCurrentUser();

                if (current == null
                        || !requestedUid.equals(current.getUid())) {

                    return;
                }

                currentProfile = snapshot.getValue(User.class);

                if (currentProfile == null
                        || currentProfile.nickname == null
                        || currentProfile.nickname.trim().isEmpty()) {

                    isAdmin = false;

                    commentAdapter.setUser(requestedUid, false);

                    btnComment.setText("사용자 정보 등록 필요");

                    btnComment.setEnabled(true);

                    editComment.setEnabled(false);

                    return;
                }

                isAdmin = "admin".equals(currentProfile.role);

                commentAdapter.setUser(
                        requestedUid,
                        isAdmin
                );

                editComment.setEnabled(commentsRef != null);

                btnComment.setEnabled(
                        commentsRef != null && !isPosting
                );

                btnComment.setText("댓글 등록");
            }

            @Override
            public void onCancelled(
                    @NonNull DatabaseError error) {

                currentProfile = null;

                isAdmin = false;

                commentAdapter.setUser(requestedUid, false);

                editComment.setEnabled(false);

                btnComment.setEnabled(true);

                btnComment.setText("사용자 정보 확인");

                showMessage("사용자 정보 조회 실패: "
                        + error.getMessage());
            }
        };

        profileRef.addValueEventListener(profileListener);
    }

    // 7. 댓글 실시간 조회
    private void listenComments() {

        if (commentsQuery == null) {

            txtCommentStatus.setText(
                    "유효한 기사 URL이 없어 댓글을 사용할 수 없습니다."
            );

            btnComment.setEnabled(false);

            return;
        }

        if (commentListener != null) {
            return;
        }

        commentAdapter.clear();

        updateCommentCount();

        commentListener = new ChildEventListener() {

            @Override
            public void onChildAdded(
                    @NonNull DataSnapshot snapshot,
                    @Nullable String previousChildName) {

                Comment comment =
                        snapshot.getValue(Comment.class);

                String commentId = snapshot.getKey();

                if (comment != null && commentId != null) {

                    commentAdapter.addComment(
                            commentId,
                            comment,
                            previousChildName
                    );

                    updateCommentCount();
                }
            }

            @Override
            public void onChildChanged(
                    @NonNull DataSnapshot snapshot,
                    @Nullable String previousChildName) {

                Comment comment =
                        snapshot.getValue(Comment.class);

                if (comment != null && snapshot.getKey() != null) {

                    commentAdapter.updateComment(
                            snapshot.getKey(),
                            comment
                    );
                }
            }

            @Override
            public void onChildRemoved(
                    @NonNull DataSnapshot snapshot) {

                if (snapshot.getKey() != null) {

                    commentAdapter.removeComment(
                            snapshot.getKey()
                    );

                    updateCommentCount();
                }
            }

            @Override
            public void onChildMoved(
                    @NonNull DataSnapshot snapshot,
                    @Nullable String previousChildName) {

                // orderByKey()에서는 댓글 키가 변경되지 않습니다.
            }

            @Override
            public void onCancelled(
                    @NonNull DatabaseError error) {

                txtCommentStatus.setText(
                        "댓글 조회 실패: " + error.getMessage()
                );
            }
        };

        commentsQuery.addChildEventListener(commentListener);
    }

    // 8. 댓글 등록
    private void postComment() {

        if (commentsRef == null || isPosting) {
            return;
        }

        FirebaseUser user = auth.getCurrentUser();

        if (user == null
                || user.isAnonymous()
                || currentProfile == null
                || !user.getUid().equals(profileUid)) {

            startActivity(new Intent(
                    this,
                    LoginActivity.class
            ));

            return;
        }

        String message = editComment.getText()
                .toString().trim();

        if (message.isEmpty()) {

            showMessage("댓글을 입력하세요.");

            return;
        }

        if (message.length() > 500) {

            showMessage("댓글은 500자까지 가능합니다.");

            return;
        }

        Map<String, Object> data = new HashMap<>();

        data.put("uid", user.getUid());

        data.put("nickname", currentProfile.nickname);

        data.put("content", message);

        data.put("createdAt", ServerValue.TIMESTAMP);

        isPosting = true;

        btnComment.setEnabled(false);

        // push()를 이용해 고유 댓글 ID 자동 생성
        commentsRef.push()
                .setValue(data)

                .addOnSuccessListener(unused -> {

                    isPosting = false;

                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    if (editComment.getText().toString()
                            .trim().equals(message)) {

                        editComment.setText("");
                    }

                    loadCurrentUser();

                    showMessage("댓글이 등록되었습니다.");
                })

                .addOnFailureListener(e -> {

                    isPosting = false;

                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    loadCurrentUser();

                    showMessage(
                            "댓글 등록 실패: " + e.getMessage()
                    );
                });
    }

    // 9. 댓글 삭제 확인
    private void showDeleteDialog(
            String commentId,
            Comment comment) {

        new AlertDialog.Builder(this)

                .setTitle("댓글 삭제")

                .setMessage("이 댓글을 삭제하시겠습니까?")

                .setNegativeButton("취소", null)

                .setPositiveButton("삭제", (dialog, which) ->

                        deleteComment(commentId, comment)
                )

                .show();
    }

    // 10. 본인 또는 관리자 댓글 삭제
    private void deleteComment(
            String commentId,
            Comment comment) {

        FirebaseUser user = auth.getCurrentUser();

        if (user == null
                || user.isAnonymous()
                || commentsRef == null) {

            showMessage("로그인이 필요합니다.");

            return;
        }

        boolean admin = isAdmin
                && user.getUid().equals(profileUid);

        boolean canDelete =
                user.getUid().equals(comment.uid) || admin;

        if (!canDelete) {

            showMessage("댓글 삭제 권한이 없습니다.");

            return;
        }

        commentsRef.child(commentId)
                .removeValue()

                .addOnSuccessListener(unused ->

                        showMessage("댓글이 삭제되었습니다.")
                )

                .addOnFailureListener(e ->

                        showMessage("댓글 삭제 실패: "
                                + e.getMessage())
                );
    }

    // 11. 댓글 개수
    private void updateCommentCount() {

        int count = commentAdapter.getItemCount();

        txtCommentCount.setText(
                "댓글 " + count + "개"
        );

        txtCommentStatus.setText(
                count == 0
                        ? "첫 번째 댓글을 작성해 보세요."
                        : ""
        );
    }

    // 12. 원본 기사 보기
    private void openOriginal() {

        Uri uri = Uri.parse(url);

        String scheme = uri.getScheme();

        if (!"https".equalsIgnoreCase(scheme)
                && !"http".equalsIgnoreCase(scheme)) {

            showMessage("유효한 기사 주소가 없습니다.");

            return;
        }

        try {

            startActivity(
                    new Intent(Intent.ACTION_VIEW, uri)
            );

        } catch (Exception e) {

            showMessage("원본 기사를 열 수 없습니다.");
        }
    }

    // 13. 기사 공유
    private void shareNews() {

        Intent intent = new Intent(Intent.ACTION_SEND);

        intent.setType("text/plain");

        intent.putExtra(
                Intent.EXTRA_TEXT,
                title + "\n\n" + url
        );

        startActivity(
                Intent.createChooser(intent, "뉴스 공유")
        );
    }

    private void showMessage(String message) {

        Toast.makeText(
                this,
                message,
                Toast.LENGTH_SHORT
        ).show();
    }

    private void removeProfileListener() {

        if (profileRef != null && profileListener != null) {

            profileRef.removeEventListener(profileListener);
        }

        profileRef = null;

        profileListener = null;
    }

    @Override
    protected void onStart() {

        super.onStart();

        auth.addAuthStateListener(authListener);

        listenComments();
    }

    @Override
    protected void onStop() {

        auth.removeAuthStateListener(authListener);

        removeProfileListener();

        if (commentsQuery != null && commentListener != null) {

            commentsQuery.removeEventListener(commentListener);

            commentListener = null;
        }

        super.onStop();
    }
}
