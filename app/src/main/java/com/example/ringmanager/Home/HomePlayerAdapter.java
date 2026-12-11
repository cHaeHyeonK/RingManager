package com.example.ringmanager.Home;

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

public class HomePlayerAdapter extends RecyclerView.Adapter<HomePlayerAdapter.PlayerViewHolder> {
    private final List<PlayerItem> playerList=new ArrayList<>();
    public static class PlayerItem{
        public String name;
        public String brand;
        public String imageUrl;

        public PlayerItem(String name, String brand, String imageUrl){
            this.name=name;
            this.brand=brand;
            this.imageUrl=imageUrl;
        }
    }

    public void setItems(List<PlayerItem> items) {
        playerList.clear();
        if (items != null) {
            playerList.addAll(items);
        }
        notifyDataSetChanged();
    }
    @NonNull
    @Override
    public HomePlayerAdapter.PlayerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return null;
    }

    @Override
    public void onBindViewHolder(@NonNull HomePlayerAdapter.PlayerViewHolder holder, int position) {
        PlayerItem player=playerList.get(position);
        holder.txtName.setText(player.name);
        holder.txtBrand.setText(player.brand);

        Glide.with(holder.itemView).load(player.imageUrl).placeholder(R.drawable.ic_profile).error(R.drawable.ic_profile)
                .fitCenter().into(holder.imgPlayer);

    }

    @Override
    public int getItemCount() {
        return playerList.size();
    }
    static class PlayerViewHolder extends RecyclerView.ViewHolder{
        ImageView imgPlayer;
        TextView txtName;
        TextView txtBrand;


        public PlayerViewHolder(@NonNull View itemView) {
            super(itemView);
            imgPlayer = itemView.findViewById(R.id.img_home_player);
            txtName= itemView.findViewById(R.id.txt_home_player_name);
            txtBrand=itemView.findViewById(R.id.txt_home_player_brand);

        }
    }


}
