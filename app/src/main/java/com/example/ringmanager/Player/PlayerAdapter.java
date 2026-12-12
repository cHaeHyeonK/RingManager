package com.example.ringmanager.Player;

import android.app.Dialog;
import android.content.Context;
import android.content.res.AssetManager;
import android.media.Image;
import android.text.Layout;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ringmanager.Event.EventListItem;
import com.example.ringmanager.R;

import java.io.InputStream;
import java.util.ArrayList;

public class PlayerAdapter extends RecyclerView.Adapter<PlayerAdapter.ViewHolder> {
    //ViewHolder : 뷰를 저장해서 findViewById 호출 줄임
    //Apapter : 뷰홀더와 리사이클러뷰를 연결
    //onCreateViewHolder : 뷰홀더 생성
    //onBindViewHolder : position에 맞는 데이터 집어넣기
    //getItemCount : data 개수 반환

    ArrayList<PlayerListItem> playerList = new ArrayList<>();
    Context context;


    public PlayerAdapter(ArrayList<PlayerListItem> playerList) {
        this.playerList = playerList;
    }

    public PlayerAdapter(ArrayList<PlayerListItem> playerList, Context context) {
        this.playerList = playerList;
        this.context = context;
    }



    @NonNull
    @Override
    public PlayerAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view1 = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_player, parent, false);
        return new ViewHolder(view1, context);
    }

    @Override
    public void onBindViewHolder(@NonNull PlayerAdapter.ViewHolder holder, int position) {
        holder.onBind(playerList.get(position));

        Dialog dialog = new Dialog(holder.itemView.getContext());
        dialog.setContentView(R.layout.item_player_detail);

        PlayerListItem item = playerList.get(holder.getAbsoluteAdapterPosition());

        int resId = context.getResources().getIdentifier(item.getId(), "drawable", context.getOpPackageName());

        ImageView playerImage = dialog.findViewById(R.id.playerImage);
        TextView playerName = dialog.findViewById(R.id.playerName);
        TextView playerBrand = dialog.findViewById(R.id.playerBrand);
        TextView playerGender = dialog.findViewById(R.id.playerGender);
        TextView playerHeight = dialog.findViewById(R.id.playerHeight);
        TextView playerWeight = dialog.findViewById(R.id.playerWeight);
        TextView playerNationality = dialog.findViewById(R.id.playerNationality);
        TextView playerDebutDate = dialog.findViewById(R.id.playerDebutDate);

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                playerImage.setImageResource(resId);

                playerName.setText(item.getRingName());
                playerBrand.setText(item.getBrand());
                playerGender.setText(item.getGender());
                playerHeight.setText(String.valueOf(item.getHeight()));
                playerWeight.setText(String.valueOf(item.getWeight()));
                playerNationality.setText(item.getNationality());
                playerDebutDate.setText(item.getDebutDate());

                dialog.show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return playerList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        ImageView playerImage;
        TextView playerName, playerBrand, playerGender;

        Context context;

        public ViewHolder(@NonNull View itemView, Context context) {
            super(itemView);

            playerImage = itemView.findViewById(R.id.playerImage);
            playerName = itemView.findViewById(R.id.playerName);
            playerBrand = itemView.findViewById(R.id.playerBrand);
            playerGender = itemView.findViewById(R.id.playerGender);

            this.context = context;
        }

        public void onBind(PlayerListItem item) {


            int resId = context.getResources().getIdentifier(item.getId(), "drawable", context.getOpPackageName());

            playerImage.setImageResource(resId);

            if(item.getRingName() == null)
                Log.d("FIREBASE", "playerName is null");

            playerName.setText(item.getRingName());
            playerBrand.setText(item.getBrand());
            playerGender.setText(item.getGender());
        }


    }
}
