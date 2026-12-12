package com.example.ringmanager.Player;

import android.app.Dialog;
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

import java.util.ArrayList;

public class PlayerAdapter extends RecyclerView.Adapter<PlayerAdapter.ViewHolder> {
    //ViewHolder : 뷰를 저장해서 findViewById 호출 줄임
    //Apapter : 뷰홀더와 리사이클러뷰를 연결
    //onCreateViewHolder : 뷰홀더 생성
    //onBindViewHolder : position에 맞는 데이터 집어넣기
    //getItemCount : data 개수 반환

    ArrayList<PlayerListItem> playerList = new ArrayList<>();

    public PlayerAdapter(ArrayList<PlayerListItem> playerList) {
        this.playerList = playerList;
    }


    @NonNull
    @Override
    public PlayerAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_player, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlayerAdapter.ViewHolder holder, int position) {
        holder.onBind(playerList.get(position));

        Dialog dialog = new Dialog(holder.itemView.getContext());
        dialog.setContentView(R.layout.item_player_detail);

        ImageView playerImage = dialog.findViewById(R.id.playerImage);
        TextView playerName = dialog.findViewById(R.id.playerName);
        TextView playerBrand = dialog.findViewById(R.id.playerBrand);
        TextView playerGender = dialog.findViewById(R.id.playerGender);
        TextView playerHeight = dialog.findViewById(R.id.playerHeight);
        TextView playerWeight = dialog.findViewById(R.id.playerWeight);
        TextView playerNationality = dialog.findViewById(R.id.playerNationality);
        TextView playerDebutDate = dialog.findViewById(R.id.playerDebutDate);

        PlayerListItem item = playerList.get(holder.getAbsoluteAdapterPosition());

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                playerImage.setImageResource(R.drawable.ic_launcher_foreground);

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

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            playerImage = itemView.findViewById(R.id.playerImage);
            playerName = itemView.findViewById(R.id.playerName);
            playerBrand = itemView.findViewById(R.id.playerBrand);
            playerGender = itemView.findViewById(R.id.playerGender);
        }

        public void onBind(PlayerListItem item) {
            playerImage.setImageResource(R.drawable.ic_launcher_foreground);

            if(item.getRingName() == null)
                Log.d("FIREBASE", "playerName is null");

            playerName.setText(item.getRingName());
            playerBrand.setText(item.getBrand());
            playerGender.setText(item.getGender());
        }
    }
}
