package com.example.ringmanager.Home;

import android.provider.ContactsContract;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.ringmanager.News.NewsAdapter;
import com.example.ringmanager.R;

import java.util.ArrayList;
import java.util.List;

public class HomeNewsAdapter extends RecyclerView.Adapter<HomeNewsAdapter.NewsViewHolder> {
    private final List<NewsItem> newsList = new ArrayList<>();

    public static class NewsItem {
        public String title;
        public String source;
        public String date;
        public String imageUrl;

        public NewsItem(String title, String source, String date, String imageUrl) {
            this.title = title;
            this.source = source;
            this.date = date;
            this.imageUrl = imageUrl;
        }
    }

    public void setItems(List<NewsItem> items) {
        newsList.clear();
        if (items != null) {
            newsList.addAll(items);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public HomeNewsAdapter.NewsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_home_news, parent, false);
        return new NewsViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HomeNewsAdapter.NewsViewHolder holder, int position) {
        NewsItem news = newsList.get(position);
        holder.txtTitle.setText(news.title);
        holder.txtSource.setText(news.source+"."+news.date);
        Glide.with(holder.itemView).load(news.imageUrl).placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery).centerCrop().into(holder.imgNews);
    }

    @Override
    public int getItemCount() {
        return newsList.size();
    }

    static class NewsViewHolder extends RecyclerView.ViewHolder{
        ImageView imgNews;
        TextView txtTitle;
        TextView txtSource;

        public NewsViewHolder(@NonNull View itemView) {
            super(itemView);
            imgNews = itemView.findViewById(R.id.img_home_news);
            txtTitle = itemView.findViewById(R.id.txt_home_news_title);
            txtSource = itemView.findViewById(R.id.txt_home_news_source);
        }
    }

}

