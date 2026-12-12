package com.example.ringmanager.News;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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

    private final OnNewsClickListener listener;

    // 뉴스 클릭 인터페이스
    public interface OnNewsClickListener {

        void onNewsClick(NewsArticle item);
    }

    // 생성자
    public NewsAdapter(OnNewsClickListener listener) {

        this.listener = listener;
    }

    // 뉴스 목록 업데이트
    public void setItems(List<NewsArticle> list) {

        items.clear();

        if (list != null) {
            items.addAll(list);
        }

        notifyDataSetChanged();
    }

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

    @Override
    public void onBindViewHolder(
            @NonNull NewsViewHolder holder,
            int position) {

        NewsArticle item = items.get(position);

        holder.txtTitle.setText(
                item.getTitle()
        );

        holder.txtSource.setText(
                item.getSource()
        );

        holder.txtContent.setText(
                item.getDescription().isEmpty()
                        ? "자세한 내용은 원본 기사를 확인하세요."
                        : item.getDescription()
        );

        holder.txtTag.setText(
                item.getTags()
        );

        // 뉴스 카드 전체 클릭
        holder.itemView.setOnClickListener(v -> {

            if (listener != null) {
                listener.onNewsClick(item);
            }
        });

        // 자세히 보기 버튼 클릭
        holder.btnDetail.setOnClickListener(v -> {

            if (listener != null) {
                listener.onNewsClick(item);
            }
        });
    }

    @Override
    public int getItemCount() {

        return items.size();
    }

    public static class NewsViewHolder
            extends RecyclerView.ViewHolder {

        TextView txtTitle;
        TextView txtSource;
        TextView txtContent;
        TextView txtTag;
        TextView btnDetail;

        public NewsViewHolder(
                @NonNull View itemView) {

            super(itemView);

            txtTitle = itemView.findViewById(
                    R.id.txt_news_title
            );

            txtSource = itemView.findViewById(
                    R.id.txt_news_author
            );

            txtContent = itemView.findViewById(
                    R.id.txt_news_content
            );

            txtTag = itemView.findViewById(
                    R.id.txt_news_tag
            );

            btnDetail = itemView.findViewById(
                    R.id.btn_news_detail
            );
        }
    }
}