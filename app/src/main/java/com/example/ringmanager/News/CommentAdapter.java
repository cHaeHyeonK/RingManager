
package com.example.ringmanager.News;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ringmanager.R;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CommentAdapter extends
        RecyclerView.Adapter<CommentAdapter.CommentViewHolder> {

    private final List<Comment> comments = new ArrayList<>();

    private final List<String> commentIds = new ArrayList<>();

    private String currentUid = "";

    private boolean isAdmin = false;

    private final OnDeleteListener listener;

    public interface OnDeleteListener {

        void onDelete(String commentId, Comment comment);
    }

    public CommentAdapter(OnDeleteListener listener) {

        this.listener = listener;
    }

    public void setUser(String uid, boolean admin) {

        currentUid = uid == null ? "" : uid;

        isAdmin = admin;

        notifyDataSetChanged();
    }

    public void addComment(
            String commentId,
            Comment comment,
            String previousChildName) {

        int existing = commentIds.indexOf(commentId);

        if (existing >= 0) {

            comments.set(existing, comment);

            notifyItemChanged(existing);

            return;
        }

        int position = previousChildName == null
                ? 0
                : commentIds.indexOf(previousChildName) + 1;

        if (previousChildName != null && position == 0) {
            position = comments.size();
        }

        commentIds.add(position, commentId);

        comments.add(position, comment);

        notifyItemInserted(position);
    }

    public void updateComment(
            String commentId,
            Comment comment) {

        int position = commentIds.indexOf(commentId);

        if (position >= 0) {

            comments.set(position, comment);

            notifyItemChanged(position);
        }
    }

    public void removeComment(String commentId) {

        int position = commentIds.indexOf(commentId);

        if (position >= 0) {

            commentIds.remove(position);

            comments.remove(position);

            notifyItemRemoved(position);
        }
    }

    public void clear() {

        int size = comments.size();

        comments.clear();

        commentIds.clear();

        notifyItemRangeRemoved(0, size);
    }

    @NonNull
    @Override
    public CommentViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater
                .from(parent.getContext())
                .inflate(
                        R.layout.item_comment,
                        parent,
                        false
                );

        return new CommentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull CommentViewHolder holder,
            int position) {

        Comment comment = comments.get(position);

        String commentId = commentIds.get(position);

        holder.txtAuthor.setText(comment.nickname);

        holder.txtContent.setText(comment.content);

        holder.txtDate.setText(
                formatDate(comment.createdAt)
        );

        boolean canDelete =
                !currentUid.isEmpty()
                        && (currentUid.equals(comment.uid)
                        || isAdmin);

        holder.btnDelete.setVisibility(
                canDelete ? View.VISIBLE : View.GONE
        );

        holder.btnDelete.setOnClickListener(v -> {

            if (listener != null && canDelete) {

                listener.onDelete(commentId, comment);
            }
        });
    }

    @Override
    public int getItemCount() {

        return comments.size();
    }

    private String formatDate(long time) {

        if (time <= 0) {
            return "등록 중";
        }

        SimpleDateFormat format = new SimpleDateFormat(
                "yyyy-MM-dd HH:mm",
                Locale.KOREA
        );

        return format.format(new Date(time));
    }

    public static class CommentViewHolder
            extends RecyclerView.ViewHolder {

        TextView txtAuthor;
        TextView txtDate;
        TextView txtContent;
        TextView btnDelete;

        public CommentViewHolder(
                @NonNull View itemView) {

            super(itemView);

            txtAuthor = itemView.findViewById(
                    R.id.comment_author
            );

            txtDate = itemView.findViewById(
                    R.id.comment_date
            );

            txtContent = itemView.findViewById(
                    R.id.comment_content
            );

            btnDelete = itemView.findViewById(
                    R.id.btn_delete_comment
            );
        }
    }
}
