package com.example.ringmanager.News;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.ringmanager.R;

import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class CommentAdapter {
    // ========================================
    // 1. 변수 선언
    // ========================================

    private final Context context;

    private final LinearLayout container;

    private final String newsId;

    private final FirebaseFirestore db;

    private final FirebaseAuth auth;

    // ========================================
    // 2. 생성자
    // ========================================

    public CommentAdapter(Context context,
                          LinearLayout container,
                          String newsId) {

        this.context = context;

        this.container = container;

        this.newsId = newsId;

        db = FirebaseFirestore.getInstance();

        auth = FirebaseAuth.getInstance();
    }

    // ========================================
    // 3. 전체 댓글 목록 출력
    // ========================================

    public void showComments(List<Comment> comments) {

        // 기존 댓글 화면 제거
        container.removeAllViews();

        if (comments == null || comments.isEmpty()) {
            return;
        }

        // 댓글 하나씩 출력
        for (Comment comment : comments) {

            if (comment != null) {

                addComment(comment);
            }
        }
    }

    // ========================================
    // 4. 개별 댓글 출력
    // ========================================

    private void addComment(Comment comment) {

        // item_comment.xml 연결
        View view = LayoutInflater.from(context)
                .inflate(
                        R.layout.item_comment,
                        container,
                        false
                );

        // 댓글 작성자
        TextView txtAuthor =
                view.findViewById(
                        R.id.comment_author
                );

        // 댓글 작성 시간
        TextView txtDate =
                view.findViewById(
                        R.id.comment_date
                );

        // 댓글 내용
        TextView txtContent =
                view.findViewById(
                        R.id.comment_content
                );

        // 댓글 삭제 버튼
        TextView btnDelete =
                view.findViewById(
                        R.id.btn_delete_comment
                );

        // ====================================
        // 댓글 데이터 출력
        // ====================================

        String author = comment.getAuthor();

        if (author == null || author.trim().isEmpty()) {

            author = "익명 사용자";
        }

        txtAuthor.setText(author);

        txtContent.setText(
                comment.getContent() == null
                        ? ""
                        : comment.getContent()
        );

        txtDate.setText(
                formatDate(comment.getCreatedAt())
        );

        // ====================================
        // 5. 현재 로그인 사용자 확인
        // ====================================

        FirebaseUser currentUser =
                auth.getCurrentUser();

        boolean isOwner =
                currentUser != null
                        && currentUser.getUid()
                        .equals(comment.getUserId());

        // 본인 댓글만 삭제 버튼 표시
        if (isOwner) {

            btnDelete.setVisibility(View.VISIBLE);

            btnDelete.setOnClickListener(v -> {

                showDeleteDialog(comment);
            });

        } else {

            btnDelete.setVisibility(View.GONE);
        }

        // 댓글 목록에 추가
        container.addView(view);
    }

    // ========================================
    // 6. 댓글 작성 시간 변환
    // ========================================

    private String formatDate(Timestamp timestamp) {

        if (timestamp == null) {

            return "방금 전";
        }

        SimpleDateFormat sdf =
                new SimpleDateFormat(
                        "yyyy-MM-dd HH:mm",
                        Locale.KOREA
                );

        return sdf.format(timestamp.toDate());
    }

    // ========================================
    // 7. 댓글 삭제 확인창
    // ========================================

    private void showDeleteDialog(Comment comment) {

        new AlertDialog.Builder(context)

                .setTitle("댓글 삭제")

                .setMessage(
                        "이 댓글을 삭제하시겠습니까?"
                )

                .setNegativeButton(
                        "취소",
                        (dialog, which) -> dialog.dismiss()
                )

                .setPositiveButton(
                        "삭제",
                        (dialog, which) -> {

                            deleteComment(comment);
                        }
                )

                .show();
    }

    // ========================================
    // 8. Firebase 댓글 삭제
    // ========================================

    private void deleteComment(Comment comment) {

        FirebaseUser currentUser =
                auth.getCurrentUser();

        // 로그인 확인
        if (currentUser == null) {

            showMessage("로그인이 필요합니다.");

            return;
        }

        // 본인 댓글인지 다시 확인
        if (!currentUser.getUid()
                .equals(comment.getUserId())) {

            showMessage(
                    "본인이 작성한 댓글만 삭제할 수 있습니다."
            );

            return;
        }

        // 뉴스 ID 확인
        if (newsId == null || newsId.trim().isEmpty()) {

            showMessage("뉴스 정보를 찾을 수 없습니다.");

            return;
        }

        // 댓글 ID 확인
        if (comment.getId() == null
                || comment.getId().trim().isEmpty()) {

            showMessage("댓글 정보를 찾을 수 없습니다.");

            return;
        }

        // Firebase Firestore 댓글 삭제
        db.collection("news_comments")

                .document(newsId)

                .collection("comments")

                .document(comment.getId())

                .delete()

                .addOnSuccessListener(unused -> {

                    showMessage(
                            "댓글이 삭제되었습니다."
                    );
                })

                .addOnFailureListener(e -> {

                    showMessage(
                            "댓글 삭제 실패: "
                                    + e.getMessage()
                    );
                });
    }

    // ========================================
    // 9. Toast 메시지
    // ========================================

    private void showMessage(String message) {

        Toast.makeText(
                context,
                message,
                Toast.LENGTH_SHORT
        ).show();
    }

}
