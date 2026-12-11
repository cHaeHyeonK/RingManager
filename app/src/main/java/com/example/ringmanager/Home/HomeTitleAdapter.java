package com.example.ringmanager.Home;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.ringmanager.R;

import java.util.ArrayList;
import java.util.List;

public class HomeTitleAdapter extends
        RecyclerView.Adapter<HomeTitleAdapter.TitleViewHolder> {

    private final List<TitleItem> titleList = new ArrayList<>();

    // 챔피언십 데이터
    public static class TitleItem {

        public String titleName;
        public String champion;
        public String wonDate;
        public String imageUrl;

        public TitleItem(String titleName,
                         String champion,
                         String wonDate,
                         String imageUrl) {

            this.titleName = titleName;
            this.champion = champion;
            this.wonDate = wonDate;
            this.imageUrl = imageUrl;
        }
    }

    // Firebase에서 가져온 데이터 적용
    public void setItems(List<TitleItem> items) {
        titleList.clear();
        if (items != null) {
            titleList.addAll(items);
        }

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TitleViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {
        View view = LayoutInflater
                .from(parent.getContext())
                .inflate(
                        R.layout.item_home_title,
                        parent,
                        false
                );

        return new TitleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull TitleViewHolder holder,
            int position) {

        TitleItem title = titleList.get(position);

        // 챔피언십 이름
        holder.txtTitleName.setText(title.titleName);

        // 현재 챔피언
        holder.txtChampion.setText(title.champion);

        // 획득 날짜
        if (title.wonDate == null
                || title.wonDate.trim().isEmpty()) {

            holder.txtWonDate.setText("획득일 정보 없음");

        } else {

            holder.txtWonDate.setText(
                    title.wonDate + " 획득"
            );
        }

        // 이전 이미지 초기화
        Glide.with(holder.itemView)
                .clear(holder.imgTitle);

        holder.imgTitle.setImageDrawable(null);

        // 챔피언십 벨트 이미지
        if (title.imageUrl != null
                && !title.imageUrl.trim().isEmpty()) {

            Glide.with(holder.itemView)
                    .load(title.imageUrl)
                    .fitCenter()
                    .into(holder.imgTitle);
        }
    }

    @Override
    public int getItemCount() {
        return titleList.size();
    }

    static class TitleViewHolder
            extends RecyclerView.ViewHolder {

        ImageView imgTitle;

        TextView txtTitleName;
        TextView txtChampion;
        TextView txtWonDate;

        public TitleViewHolder(
                @NonNull View itemView) {

            super(itemView);

            imgTitle = itemView.findViewById(
                    R.id.img_home_title
            );

            txtTitleName = itemView.findViewById(
                    R.id.txt_home_title_name
            );

            txtChampion = itemView.findViewById(
                    R.id.txt_home_champion
            );

            txtWonDate = itemView.findViewById(
                    R.id.txt_home_won_date
            );
        }
    }
}