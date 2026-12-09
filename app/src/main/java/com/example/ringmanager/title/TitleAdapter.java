package com.example.ringmanager.title;

import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.example.ringmanager.R;

import java.util.ArrayList;
import java.util.List;

public class TitleAdapter extends RecyclerView.Adapter<TitleAdapter.TitleViewHolder> {


    private final List<Championship> titleList =
            new ArrayList<>();

    private final OnTitleClickListener listener;

    public interface OnTitleClickListener {

        void onTitleClick(Championship championship);
    }

    public TitleAdapter(OnTitleClickListener listener) {

        this.listener = listener;
    }

    public void setTitles(List<Championship> titles) {

        titleList.clear();
        titleList.addAll(titles);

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
                        R.layout.item_title,
                        parent,
                        false
                );

        return new TitleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull TitleViewHolder holder,
            int position) {

        Championship championship =
                titleList.get(position);

        holder.txtBrand.setText(
                championship.getBrand()
        );

        holder.txtTitleName.setText(
                championship.getTitleName()
        );

        holder.txtChampionName.setText(
                championship.getChampionName()
        );

        String wonDate = championship.getWonDate();

        holder.txtWonDate.setText(
                wonDate.isEmpty()
                        ? "획득일 : 기록 없음"
                        : "획득일 : " + wonDate
        );

        long days = championship.getReignDays();

        holder.txtReignDays.setText(
                days < 0
                        ? "보유 기간 : 확인 불가"
                        : "보유 기간 : " + days + "일"
        );

        // 기존 이미지 초기화
        Glide.with(holder.imgBelt)
                .clear(holder.imgBelt);

        holder.imgBelt.setImageDrawable(null);

        holder.txtPlaceholder.setVisibility(View.VISIBLE);

        String imageUrl = championship.getImageUrl();

        // 벨트 이미지 불러오기
        if (imageUrl != null && !imageUrl.isEmpty()) {

            Glide.with(holder.imgBelt)
                    .load(imageUrl)
                    .fitCenter()
                    .listener(new RequestListener<Drawable>() {

                        @Override
                        public boolean onLoadFailed(
                                GlideException e,
                                Object model,
                                Target<Drawable> target,
                                boolean isFirstResource) {

                            holder.txtPlaceholder.setVisibility(
                                    View.VISIBLE
                            );

                            return false;
                        }

                        @Override
                        public boolean onResourceReady(
                                Drawable resource,
                                Object model,
                                Target<Drawable> target,
                                DataSource dataSource,
                                boolean isFirstResource) {

                            holder.txtPlaceholder.setVisibility(
                                    View.GONE
                            );

                            return false;
                        }
                    })
                    .into(holder.imgBelt);
        }

        holder.btnHistory.setOnClickListener(v -> {

            if (listener != null) {

                listener.onTitleClick(championship);
            }
        });

        holder.itemView.setOnClickListener(v -> {

            if (listener != null) {

                listener.onTitleClick(championship);
            }
        });
    }

    @Override
    public int getItemCount() {

        return titleList.size();
    }

    public static class TitleViewHolder
            extends RecyclerView.ViewHolder {

        ImageView imgBelt;

        TextView txtPlaceholder;
        TextView txtBrand;
        TextView txtTitleName;
        TextView txtChampionName;
        TextView txtWonDate;
        TextView txtReignDays;
        TextView btnHistory;

        public TitleViewHolder(@NonNull View itemView) {

            super(itemView);

            imgBelt = itemView.findViewById(
                    R.id.img_title_belt
            );

            txtPlaceholder = itemView.findViewById(
                    R.id.txt_belt_placeholder
            );

            txtBrand = itemView.findViewById(
                    R.id.txt_title_brand
            );

            txtTitleName = itemView.findViewById(
                    R.id.txt_title_name
            );

            txtChampionName = itemView.findViewById(
                    R.id.txt_champion_name
            );

            txtWonDate = itemView.findViewById(
                    R.id.txt_won_date
            );

            txtReignDays = itemView.findViewById(
                    R.id.txt_reign_days
            );

            btnHistory = itemView.findViewById(
                    R.id.btn_title_history
            );
        }
    }
}
