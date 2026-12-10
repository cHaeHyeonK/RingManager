
package com.example.ringmanager.News;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ringmanager.R;

import java.util.ArrayList;
import java.util.List;

public class NewsAdapter extends
        RecyclerView.Adapter<NewsAdapter.NewsViewHolder> {

    private final List<NewsArticle> items =
            new ArrayList<>();

    private final OnItemClickListener listener;

    // 뉴스 클릭 인터페이스
    public interface OnItemClickListener {

        void onItemClick(NewsArticle item);
    }

    // 생성자
    public NewsAdapter(OnItemClickListener listener) {

        this.listener = listener;
    }

    // 뉴스 목록 변경
    public void setItems(List<NewsArticle> list) {

        items.clear();

        if (list != null) {

            items.addAll(list);
        }

        notifyDataSetChanged();
    }

    // XML 연결
    @NonNull
    @Override
    public NewsViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater
                .from(parent.getContext())
                .inflate(
                        R.layout.item_news,
                        parent,
                        false
                );

        return new NewsViewHolder(view);
    }

    // 뉴스 데이터 출력
    @Override
    public void onBindViewHolder(
            @NonNull NewsViewHolder holder,
            int position) {

        NewsArticle item = items.get(position);

        holder.txtTitle.setText(
                item.getTitle()
        );

        holder.txtAuthor.setText(
                item.getSource()
        );

        holder.txtContent.setText(
                item.getDescription()
        );

        // 태그 초기화
        holder.tagContainer.removeAllViews();

        String tags = item.getTags();

        for (String tag : tags.split(",")) {

            if (tag.trim().isEmpty()) {

                continue;
            }

            TextView tagView = new TextView(
                    holder.itemView.getContext()
            );

            tagView.setText(tag.trim());

            tagView.setTextSize(11);

            tagView.setTextColor(Color.WHITE);

            tagView.setBackgroundResource(
                    R.drawable.bg_news_tag
            );

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );

            params.setMarginEnd(12);

            tagView.setLayoutParams(params);

            holder.tagContainer.addView(tagView);
        }

        // 뉴스 상세 화면 클릭
        holder.itemView.setOnClickListener(v -> {

            if (listener != null) {

                listener.onItemClick(item);
            }
        });
    }

    // 뉴스 개수
    @Override
    public int getItemCount() {

        return items.size();
    }

    // ViewHolder
    public static class NewsViewHolder
            extends RecyclerView.ViewHolder {

        TextView txtTitle;
        TextView txtAuthor;
        TextView txtContent;

        LinearLayout tagContainer;

        public NewsViewHolder(
                @NonNull View itemView) {

            super(itemView);

            txtTitle = itemView.findViewById(
                    R.id.txt_news_title
            );

            txtAuthor = itemView.findViewById(
                    R.id.txt_news_author
            );

            txtContent = itemView.findViewById(
                    R.id.txt_news_content
            );

            tagContainer = itemView.findViewById(
                    R.id.tag_container
            );
        }
    }
}
